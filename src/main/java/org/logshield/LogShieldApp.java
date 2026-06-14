package org.logshield;

import org.logshield.config.AppConfig;
import org.logshield.config.ConfigLoader;
import org.logshield.engine.LogProcessor;
import org.logshield.engine.Redactor;
import org.logshield.metrics.MetricsCollector;
import org.logshield.server.DashboardServer;
import org.logshield.server.HttpLogReceiver;
import org.logshield.server.TcpLogReceiver;

import org.logshield.config.ConfigWatcher;
import java.io.IOException;

public class LogShieldApp {
    private static TcpLogReceiver tcpReceiver;
    private static HttpLogReceiver httpReceiver;
    private static DashboardServer dashboardServer;
    private static MetricsCollector metrics;
    private static ConfigWatcher configWatcher;

    public static void main(String[] args) {
        printBanner();

        String configPath = "config.json";
        AppConfig config;
        try {
            System.out.println("[Init] Loading configurations from: " + configPath);
            config = ConfigLoader.load(configPath);
        } catch (IOException e) {
            System.err.println("[Init] Failed to load config.json: " + e.getMessage());
            System.err.println("[Init] Exiting system.");
            System.exit(1);
            return;
        }

        // Initialize Metrics Registry
        metrics = new MetricsCollector();

        // Initialize Redaction Engines
        Redactor redactor = new Redactor(config, metrics);
        LogProcessor processor = new LogProcessor(redactor, metrics);

        // Initialize Config Watcher for live rule reloading
        configWatcher = new ConfigWatcher(configPath, redactor);

        // Initialize Network Ingestors
        tcpReceiver = new TcpLogReceiver(config.getTcpPort(), processor, metrics);
        httpReceiver = new HttpLogReceiver(config.getHttpPort(), processor, metrics);
        dashboardServer = new DashboardServer(config.getDashboardPort(), metrics, processor);

        // Add Graceful Shutdown Handler
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n[Shutdown] Stopping LogShield services...");
            if (configWatcher != null) {
                configWatcher.stop();
            }
            if (tcpReceiver != null) {
                tcpReceiver.stop();
            }
            if (httpReceiver != null) {
                httpReceiver.stop();
            }
            if (dashboardServer != null) {
                dashboardServer.stop();
            }
            if (metrics != null) {
                metrics.shutdown();
            }
            System.out.println("[Shutdown] Complete. LogShield terminated.");
        }));

        // Fire up Services
        try {
            configWatcher.start();
            tcpReceiver.start();
            httpReceiver.start();
            dashboardServer.start();
            System.out.println("[LogShield] System active and ready for ingestion.");
        } catch (Exception e) {
            System.err.println("[LogShield] Fatal startup error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void printBanner() {
        System.out.println("""
             __                  __  __    _         _     _
            / /   ___   __ _    / _\\/ /_  (_)  ___  | | __| |
           / /   / _ \\ / _` |   \\ \\/ '_ \\ | | / _ \\ | |/ _` |
          / /___| (_) | (_| |   _\\ \\ | | || ||  __/ | | (_| |
          \\____/ \\___/ \\__, |   \\__/_| |_||_| \\___| |_|\\__,_|
                       |___/
          -- PII Redaction & Stream Compliance Control Engine --
        """);
    }
}
