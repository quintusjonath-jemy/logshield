package org.logshield.metrics;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

public class MetricsCollector {
    private final AtomicLong totalLines = new AtomicLong(0);
    private final AtomicLong totalBytes = new AtomicLong(0);
    private final AtomicLong totalLatencyMicros = new AtomicLong(0);
    private final ConcurrentHashMap<String, AtomicLong> redactionCounts = new ConcurrentHashMap<>();
    private final AtomicInteger activeConnections = new AtomicInteger(0);

    // Dynamic metrics calculated per second
    private double linesPerSecond = 0.0;
    private double bytesPerSecond = 0.0;
    private double avgLatencyMicros = 0.0;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "metrics-scheduler");
        t.setDaemon(true);
        return t;
    });

    private final Set<Consumer<String>> listeners = ConcurrentHashMap.newKeySet();

    private long lastLines = 0;
    private long lastBytes = 0;

    public MetricsCollector() {
        // Start periodic throughput calculation and broadcast
        scheduler.scheduleAtFixedRate(this::calculateAndBroadcast, 1, 1, TimeUnit.SECONDS);
    }

    public void recordLog(int bytes, long latencyMicros) {
        totalLines.incrementAndGet();
        totalBytes.addAndGet(bytes);
        totalLatencyMicros.addAndGet(latencyMicros);
    }

    public void recordRedaction(String ruleName) {
        redactionCounts.computeIfAbsent(ruleName, k -> new AtomicLong(0)).incrementAndGet();
    }

    public void incrementConnections() {
        activeConnections.incrementAndGet();
    }

    public void decrementConnections() {
        activeConnections.decrementAndGet();
    }

    public void registerListener(Consumer<String> listener) {
        listeners.add(listener);
        // Send immediate update to newly registered client
        listener.accept(toJson());
    }

    public void unregisterListener(Consumer<String> listener) {
        listeners.remove(listener);
    }

    private void calculateAndBroadcast() {
        long currentLines = totalLines.get();
        long currentBytes = totalBytes.get();
        long currentLatency = totalLatencyMicros.get();

        linesPerSecond = currentLines - lastLines;
        bytesPerSecond = currentBytes - lastBytes;
        avgLatencyMicros = currentLines > 0 ? (double) currentLatency / currentLines : 0.0;

        lastLines = currentLines;
        lastBytes = currentBytes;

        String json = toJson();
        for (Consumer<String> listener : listeners) {
            try {
                listener.accept(json);
            } catch (Exception e) {
                listeners.remove(listener); // Remove disconnected listener
            }
        }
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"totalLines\":").append(totalLines.get()).append(",");
        sb.append("\"totalBytes\":").append(totalBytes.get()).append(",");
        sb.append("\"linesPerSecond\":").append(linesPerSecond).append(",");
        sb.append("\"bytesPerSecond\":").append(bytesPerSecond).append(",");
        sb.append("\"avgLatencyMicros\":").append(String.format(java.util.Locale.US, "%.2f", avgLatencyMicros)).append(",");
        sb.append("\"activeConnections\":").append(activeConnections.get()).append(",");
        sb.append("\"redactions\":{");
        
        boolean first = true;
        for (Map.Entry<String, AtomicLong> entry : redactionCounts.entrySet()) {
            if (!first) sb.append(",");
            sb.append("\"").append(entry.getKey()).append("\":").append(entry.getValue().get());
            first = false;
        }
        sb.append("}");
        sb.append("}");
        return sb.toString();
    }

    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(2, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    // Getters for unit tests & display
    public long getTotalLines() { return totalLines.get(); }
    public long getTotalBytes() { return totalBytes.get(); }
    public long getRedactionCount(String ruleName) {
        AtomicLong cnt = redactionCounts.get(ruleName);
        return cnt == null ? 0 : cnt.get();
    }
}
