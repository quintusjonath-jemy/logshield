package org.logshield.server;

import org.logshield.engine.LogProcessor;
import org.logshield.metrics.MetricsCollector;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TcpLogReceiver {
    private final int port;
    private final LogProcessor processor;
    private final MetricsCollector metrics;
    private ServerSocket serverSocket;
    private ExecutorService executor;
    private volatile boolean running = false;

    public TcpLogReceiver(int port, LogProcessor processor, MetricsCollector metrics) {
        this.port = port;
        this.processor = processor;
        this.metrics = metrics;
    }

    /**
     * Starts the TCP Server in a separate Virtual Thread, accepting incoming log streams asynchronously.
     */
    public void start() {
        running = true;
        executor = Executors.newVirtualThreadPerTaskExecutor(); // High-performance virtual threads
        
        Thread.ofVirtual().name("tcp-receiver-loop").start(() -> {
            try {
                serverSocket = new ServerSocket(port);
                System.out.println("[TCP Server] Ingesting logs on port " + port + " (Virtual Threads active)");
                while (running) {
                    Socket socket = serverSocket.accept();
                    metrics.incrementConnections();
                    executor.submit(() -> handleClient(socket));
                }
            } catch (Exception e) {
                if (running) {
                    System.err.println("[TCP Server] Loop error: " + e.getMessage());
                }
            }
        });
    }

    private void handleClient(Socket socket) {
        try (
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)
        ) {
            String line;
            while ((line = reader.readLine()) != null) {
                String redacted = processor.processLine(line);
                System.out.println("[TCP INGEST] " + redacted);
                writer.println(redacted); // Echo back the redacted log to the client
            }
        } catch (Exception e) {
            // Normal connection drop or socket closure
        } finally {
            metrics.decrementConnections();
            try {
                socket.close();
            } catch (Exception ignored) {}
        }
    }

    /**
     * Stops the TCP Server and shuts down the Virtual Thread Executor.
     */
    public void stop() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (Exception ignored) {}
        if (executor != null) {
            executor.close();
        }
        System.out.println("[TCP Server] Stopped.");
    }
}
