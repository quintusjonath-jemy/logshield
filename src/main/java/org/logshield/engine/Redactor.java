package org.logshield.engine;

import org.logshield.config.AppConfig;
import org.logshield.config.RedactionRule;
import org.logshield.metrics.MetricsCollector;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Redactor {
    private volatile AppConfig config;
    private final MetricsCollector metrics;
    private volatile List<CompiledRule> compiledRules;

    private static class CompiledRule {
        final RedactionRule rule;
        final Pattern pattern;

        CompiledRule(RedactionRule rule) {
            this.rule = rule;
            this.pattern = Pattern.compile(rule.getRegex());
        }
    }

    public Redactor(AppConfig config, MetricsCollector metrics) {
        this.config = config;
        this.metrics = metrics;
        this.compiledRules = compileRules(config);
    }

    /**
     * Swaps the current rules with newly loaded configuration on-the-fly.
     */
    public void updateConfig(AppConfig newConfig) {
        this.config = newConfig;
        this.compiledRules = compileRules(newConfig);
        System.out.println("[Redactor] Rules and thresholds updated successfully.");
    }

    private List<CompiledRule> compileRules(AppConfig appConfig) {
        List<CompiledRule> list = new ArrayList<>();
        if (appConfig.getRules() != null) {
            for (RedactionRule rule : appConfig.getRules()) {
                list.add(new CompiledRule(rule));
            }
        }
        return list;
    }

    /**
     * Scans a single log line, applying regex rules and entropy detection to redact sensitive data.
     */
    public String redact(String line) {
        if (line == null || line.isEmpty()) {
            return line;
        }

        String result = line;

        // 1. Apply Preconfigured Regex Rules
        for (CompiledRule compiled : compiledRules) {
            Matcher matcher = compiled.pattern.matcher(result);
            StringBuilder sb = new StringBuilder();
            boolean found = false;
            while (matcher.find()) {
                found = true;
                String matchedText = matcher.group();
                String replacement = getReplacement(compiled.rule, matchedText);
                matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
                metrics.recordRedaction(compiled.rule.getName());
            }
            if (found) {
                matcher.appendTail(sb);
                result = sb.toString();
            }
        }

        // 2. Scan remaining words for high-entropy secrets (e.g. passwords, API keys)
        // Split by standard delimiters to extract raw tokens
        String[] tokens = result.split("[\\s\"'\\[\\]()=,{}]+");
        for (String token : tokens) {
            String cleanToken = cleanToken(token);
            if (EntropyDetector.isHighEntropySecret(cleanToken, config.getEntropyThreshold())) {
                String replacement = "[REDACTED_SECRET:" + sha256Short(cleanToken) + "]";
                // Replace token in the string
                result = result.replace(cleanToken, replacement);
                metrics.recordRedaction("HIGH_ENTROPY_SECRET");
            }
        }

        return result;
    }

    private String getReplacement(RedactionRule rule, String matchedText) {
        if ("HASH".equalsIgnoreCase(rule.getAction())) {
            return "[HASHED_" + rule.getName() + ":" + sha256Short(matchedText) + "]";
        }
        return rule.getMask();
    }

    private String cleanToken(String token) {
        if (token == null || token.isEmpty()) {
            return token;
        }
        int start = 0;
        int end = token.length();
        while (start < end && isPunctuation(token.charAt(start))) {
            start++;
        }
        while (end > start && isPunctuation(token.charAt(end - 1))) {
            end--;
        }
        return start < end ? token.substring(start, end) : "";
    }

    private boolean isPunctuation(char c) {
        return c == '.' || c == ',' || c == ';' || c == ':' || c == '!' || c == '?' || c == '\'' || c == '"';
    }

    private String sha256Short(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (int i = 0; i < 4; i++) { // Get first 4 bytes (8 hex characters)
                String hex = Integer.toHexString(0xff & hash[i]);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException ex) {
            return "unknown";
        }
    }
}
