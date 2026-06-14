package org.logshield.config;

import org.logshield.engine.Redactor;

import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;

public class ConfigWatcher {
    private final String configPathStr;
    private final Redactor redactor;
    private Thread watchThread;
    private volatile boolean running = false;

    public ConfigWatcher(String configPathStr, Redactor redactor) {
        this.configPathStr = configPathStr;
        this.redactor = redactor;
    }

    /**
     * Starts the directory file watcher in a virtual thread to monitor changes to config.json.
     */
    public void start() {
        running = true;
        Path path = Paths.get(configPathStr).toAbsolutePath();
        Path parentDir = path.getParent();
        String fileName = path.getFileName().toString();

        watchThread = Thread.ofVirtual().name("config-watcher").start(() -> {
            try (WatchService watchService = FileSystems.getDefault().newWatchService()) {
                parentDir.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY);
                System.out.println("[ConfigWatcher] Watching for config changes in directory: " + parentDir);

                long lastReloadTime = 0; // Debounce double events
                
                while (running) {
                    WatchKey key = watchService.poll(1, TimeUnit.SECONDS);
                    if (key == null) {
                        continue;
                    }

                    for (WatchEvent<?> event : key.pollEvents()) {
                        WatchEvent.Kind<?> kind = event.kind();
                        if (kind == StandardWatchEventKinds.OVERFLOW) {
                            continue;
                        }

                        Path changedFile = (Path) event.context();
                        if (fileName.equals(changedFile.getFileName().toString())) {
                            long currentTime = System.currentTimeMillis();
                            if (currentTime - lastReloadTime > 1000) { // 1 second debounce
                                System.out.println("[ConfigWatcher] config.json modifications detected. Reloading rules...");
                                try {
                                    // Give file writer a moment to finish writing
                                    Thread.sleep(100);
                                    AppConfig newConfig = ConfigLoader.load(configPathStr);
                                    redactor.updateConfig(newConfig);
                                    lastReloadTime = currentTime;
                                } catch (Exception e) {
                                    System.err.println("[ConfigWatcher] Failed to dynamically reload rules: " + e.getMessage());
                                }
                            }
                        }
                    }

                    boolean valid = key.reset();
                    if (!valid) {
                        break;
                    }
                }
            } catch (IOException e) {
                System.err.println("[ConfigWatcher] Watcher initialization error: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    /**
     * Stops the watcher thread.
     */
    public void stop() {
        running = false;
        if (watchThread != null) {
            watchThread.interrupt();
        }
        System.out.println("[ConfigWatcher] Stopped.");
    }
}
