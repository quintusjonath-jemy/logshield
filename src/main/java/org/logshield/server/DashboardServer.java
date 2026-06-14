package org.logshield.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.logshield.engine.LogProcessor;
import org.logshield.metrics.MetricsCollector;
import org.logshield.ui.DashboardHtml;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class DashboardServer {
    private final int port;
    private final MetricsCollector metrics;
    private final LogProcessor processor;
    private HttpServer server;

    public DashboardServer(int port, MetricsCollector metrics, LogProcessor processor) {
        this.port = port;
        this.metrics = metrics;
        this.processor = processor;
    }

    /**
     * Starts the dashboard server. Runs requests inside Virtual Threads.
     */
    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new DashboardHandler());
        server.createContext("/stream-metrics", new SseHandler());
        server.createContext("/test-redact", new TestRedactHandler());
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();
        System.out.println("[Dashboard Server] Control Center running at: http://localhost:" + port);
    }

    private static class DashboardHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            byte[] bytes = DashboardHtml.HTML.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
            exchange.close();
        }
    }

    private class TestRedactHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            String body;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                body = sb.toString();
            }

            String[] lines = body.split("\n");
            StringBuilder responseBuilder = new StringBuilder();
            for (String line : lines) {
                String redacted = processor.processLine(line);
                responseBuilder.append(redacted).append("\n");
            }

            byte[] responseBytes = responseBuilder.toString().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            exchange.sendResponseHeaders(200, responseBytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBytes);
            }
            exchange.close();
        }
    }

    private class SseHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Content-Type", "text/event-stream");
            exchange.getResponseHeaders().set("Cache-Control", "no-cache");
            exchange.getResponseHeaders().set("Connection", "keep-alive");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, 0); // 0 indicates chunked transfer encoding

            OutputStream os = exchange.getResponseBody();
            PrintWriter pw = new PrintWriter(os, true, StandardCharsets.UTF_8);

            // Register SSE consumer to pipe metrics down the connection
            Consumer<String> metricsListener = (json) -> {
                pw.write("data: " + json + "\n\n");
                if (pw.checkError()) {
                    throw new RuntimeException("Client disconnected");
                }
            };

            metrics.registerListener(metricsListener);

            // Maintain connection active using virtual thread blocking sleep
            try {
                while (true) {
                    Thread.sleep(1000);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                metrics.unregisterListener(metricsListener);
                exchange.close();
            }
        }
    }

    /**
     * Stops the dashboard server.
     */
    public void stop() {
        if (server != null) {
            server.stop(0);
        }
        System.out.println("[Dashboard Server] Stopped.");
    }
}
