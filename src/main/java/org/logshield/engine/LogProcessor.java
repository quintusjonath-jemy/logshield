package org.logshield.engine;

import org.logshield.metrics.MetricsCollector;

public class LogProcessor {
    private final Redactor redactor;
    private final MetricsCollector metrics;

    public LogProcessor(Redactor redactor, MetricsCollector metrics) {
        this.redactor = redactor;
        this.metrics = metrics;
    }

    /**
     * Processes a single log line, measures latency, records telemetry, and returns the redacted string.
     */
    public String processLine(String line) {
        if (line == null) {
            return null;
        }
        
        long startTime = System.nanoTime();
        
        String redactedLine = redactor.redact(line);
        
        long durationMicros = (System.nanoTime() - startTime) / 1000;
        int sizeInBytes = line.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
        
        metrics.recordLog(sizeInBytes, durationMicros);
        
        return redactedLine;
    }
}
