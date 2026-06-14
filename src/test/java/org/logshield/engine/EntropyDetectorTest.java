package org.logshield.engine;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EntropyDetectorTest {

    @Test
    public void testCalculateEntropy() {
        // Flat distribution (zero entropy)
        assertEquals(0.0, EntropyDetector.calculateEntropy("aaaaa"), 0.001);
        
        // High-variety string
        double entropy = EntropyDetector.calculateEntropy("abcdefghij");
        assertTrue(entropy > 3.0);
    }

    @Test
    public void testIsHighEntropySecret() {
        // Simple English strings should not flag
        assertFalse(EntropyDetector.isHighEntropySecret("hello", 4.0));
        assertFalse(EntropyDetector.isHighEntropySecret("regularpassword", 4.0)); // letter-only lower-case (no mixed classes)
        assertFalse(EntropyDetector.isHighEntropySecret("1234567890123456", 4.0)); // numeric-only (no mixed classes)

        // AWS Key ID is identifier, not high entropy secret (entropy is ~3.57)
        assertFalse(EntropyDetector.isHighEntropySecret("AKIAIOSFODNN7EXAMPLE", 4.0));

        // Random, high-entropy credential formats (length >= 12, mixed classes, high randomness)
        assertTrue(EntropyDetector.isHighEntropySecret("gP3zW9qT5xY7mK2vH8jN4fC1sQ0wD6eB", 4.0));
        assertTrue(EntropyDetector.isHighEntropySecret("wJalrXUtnFEMI-K7MDENG-bPxRfiCYzEXAMPLEKEY", 4.0));
    }
}
