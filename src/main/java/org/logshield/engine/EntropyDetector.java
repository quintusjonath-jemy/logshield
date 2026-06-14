package org.logshield.engine;

import java.util.HashMap;
import java.util.Map;

public class EntropyDetector {

    /**
     * Calculates the Shannon Entropy of a string.
     * High entropy indicates high randomness (characteristic of keys/passwords).
     */
    public static double calculateEntropy(String s) {
        if (s == null || s.isEmpty()) {
            return 0.0;
        }
        
        Map<Character, Integer> frequencies = new HashMap<>();
        for (char c : s.toCharArray()) {
            frequencies.put(c, frequencies.getOrDefault(c, 0) + 1);
        }
        
        double entropy = 0.0;
        int len = s.length();
        for (int count : frequencies.values()) {
            double p = (double) count / len;
            entropy -= p * (Math.log(p) / Math.log(2));
        }
        return entropy;
    }

    /**
     * Heuristic-based method to determine if a specific token/word is a high-entropy secret.
     */
    public static boolean isHighEntropySecret(String word, double threshold) {
        if (word == null || word.length() < 12 || word.length() > 80) {
            return false;
        }

        boolean hasDigit = false;
        boolean hasLetter = false;
        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasSpecial = false;

        for (char c : word.toCharArray()) {
            if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (Character.isLetter(c)) {
                hasLetter = true;
                if (Character.isUpperCase(c)) {
                    hasUppercase = true;
                } else if (Character.isLowerCase(c)) {
                    hasLowercase = true;
                }
            } else {
                hasSpecial = true;
            }
        }

        // A randomized token/secret should contain a mix of characters (at least two classes)
        int characterClasses = 0;
        if (hasDigit) characterClasses++;
        if (hasUppercase) characterClasses++;
        if (hasLowercase) characterClasses++;
        if (hasSpecial) characterClasses++;

        if (characterClasses < 2) {
            return false;
        }

        // Exclude common URIs, directories, HTML tags, or formatting structures
        if (word.startsWith("http://") || word.startsWith("https://") 
                || word.contains("/") || word.contains("\\") 
                || word.contains("<") || word.contains(">") 
                || word.startsWith("-----")) {
            return false;
        }

        double entropy = calculateEntropy(word);
        return entropy >= threshold;
    }
}
