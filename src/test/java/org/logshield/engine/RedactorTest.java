package org.logshield.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.logshield.config.AppConfig;
import org.logshield.config.RedactionRule;
import org.logshield.metrics.MetricsCollector;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RedactorTest {
    private Redactor redactor;
    private MetricsCollector metrics;

    @BeforeEach
    public void setUp() {
        AppConfig config = new AppConfig();
        config.setEntropyThreshold(4.5);
        
        RedactionRule emailRule = new RedactionRule("EMAIL", "(?i)[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}", "[REDACTED_EMAIL]", "MASK");
        RedactionRule ipRule = new RedactionRule("IP", "\\b(?:[0-9]{1,3}\\.){3}[0-9]{1,3}\\b", "[REDACTED_IP]", "HASH");
        config.setRules(List.of(emailRule, ipRule));

        metrics = new MetricsCollector();
        redactor = new Redactor(config, metrics);
    }

    @Test
    public void testRegexMasking() {
        String log = "User contact is john.doe@example.com in system.";
        String expected = "User contact is [REDACTED_EMAIL] in system.";
        assertEquals(expected, redactor.redact(log));
        assertEquals(1, metrics.getRedactionCount("EMAIL"));
    }

    @Test
    public void testRegexHashing() {
        String log = "Connection from 192.168.1.10";
        String result = redactor.redact(log);
        assertTrue(result.contains("[HASHED_IP:"));
        assertFalse(result.contains("192.168.1.10"));
        assertEquals(1, metrics.getRedactionCount("IP"));
    }

    @Test
    public void testHighEntropyRedaction() {
        // High entropy random string (length >= 12, mixed characters)
        String log = "Credentials used: dH8sK2nW9vQ5mY7xP4jZ1fC8w";
        String result = redactor.redact(log);
        assertTrue(result.contains("[REDACTED_SECRET:"));
        assertFalse(result.contains("dH8sK2nW9vQ5mY7xP4jZ1fC8w"));
        assertEquals(1, metrics.getRedactionCount("HIGH_ENTROPY_SECRET"));
    }
}
