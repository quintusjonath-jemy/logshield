package org.logshield.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.logshield.engine.LogProcessor;
import org.logshield.metrics.MetricsCollector;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class HttpLogReceiver {
    private final int port;
    private final LogProcessor processor;
    private final MetricsCollector metrics;
    private HttpServer server;

    public HttpLogReceiver(int port, LogProcessor processor, MetricsCollector metrics) {
        this.port = port;
        this.processor = processor;
        this.metrics = metrics;
    }

    /**
     * Starts the HTTP Server to accept log ingestion payloads. Requests are served via Virtual Threads.
     */
    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/logs", new LogHandler());
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor()); // Process requests asynchronously via virtual threads
        server.start();
        System.out.println("[HTTP Server] Ingesting logs on port " + port + " (Virtual Threads active)");
    }

    private class LogHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            metrics.incrementConnections();
            try {
                if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(405, -1); // Method Not Allowed
                    return;
                }

                String requestBody;
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
                    requestBody = reader.lines().collect(Collectors.joining("\n"));
                }

                String[] lines = requestBody.split("\n");
                StringBuilder responseBuilder = new StringBuilder();
                for (String line : lines) {
                    if (!line.trim().isEmpty()) {
                        String redacted = processor.processLine(line);
                        responseBuilder.append(redacted).append("\n");
                    }
                }

                byte[] responseBytes = responseBuilder.toString().getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
                exchange.sendResponseHeaders(200, responseBytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(responseBytes);
                }
            } catch (Exception e) {
                exchange.sendResponseHeaders(500, -1);
            } finally {
                metrics.decrementConnections();
                exchange.close();
            }
        }
    }

    /**
     * Stops the HTTP server immediately.
     */
    public void stop() {
        if (server != null) {
            server.stop(0);
        }
        System.out.println("[HTTP Server] Stopped.");
    }
}
