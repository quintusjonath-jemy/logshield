# 🛡️ LogShield: High-Performance PII Redaction & Stream Compliance Engine

LogShield is a lightweight, low-latency log stream sanitization proxy written in **Java 26**. It intercepts log feeds, redacts sensitive Personally Identifiable Information (PII) like emails, credit cards, and IP addresses on-the-fly, and filters out randomized credentials using Shannon Entropy algorithms. 

Equipped with an embedded real-time web dashboard powered by **Server-Sent Events (SSE)**, LogShield compiles into a zero-dependency standalone application utilizing Java's modern **Virtual Threads** for extreme resource scaling.

---

## ✨ Features

*   **⚡ Virtual Thread Architecture (Project Loom)**: Handles thousands of concurrent socket connections and HTTP ingestion streams with minimal memory overhead, replacing traditional thread-per-connection scaling bottlenecks.
*   **🧠 Shannon Entropy Secrets Scanner**: Automatically identifies and redacts high-entropy randomized strings (such as database passwords, API keys, and private tokens) to prevent leaks that regular expressions miss.
*   **🔄 Live Rule Hot-Reloading**: Uses the native Java **`WatchService` API** to monitor modifications to `config.json`, instantly reloading redaction definitions in-memory with zero downtime.
*   **📊 Real-Time Control Center**: Exposes a responsive, glassmorphic dark-mode web console showing live metrics, throughput trends (logs/sec, bandwidth KB/s), avg processing latency (µs), and connection analytics.
*   **🛡️ Multi-Action Redaction**: Supports replacing matches with fixed placeholders (**MASK** action) or secure tracking values (**HASH** action using SHA-256 digests) to support downstream debugging correlation.

---

## 🏗️ Architecture

```text
Log Ingestors                                    Core Engine                       Sinks
 ┌─────────┐
 │   TCP   │ ──► [Port 8082] ─┐
 └─────────┘                  │    ┌─────────────────┐    ┌─────────────┐    ┌──────────────┐
 ┌─────────┐                  ├──► │  LogProcessor   │ ──►│  Redactor   │ ──►│ Standard Out │
 │  HTTP   │ ──► [Port 8081] ─┘    └────────┬────────┘    └──────┬──────┘    └──────────────┘
 └─────────┘                                │                    │
                                            ▼                    ▼
                                   ┌─────────────────┐    ┌─────────────┐
                                   │MetricsCollector │◄───│ConfigWatcher│ ◄── [config.json]
                                   └────────┬────────┘    └─────────────┘
                                            │
                                            ▼ SSE [Port 8080]
                                   ┌─────────────────┐
                                   │ Web Dashboard   │
                                   └─────────────────┘
```

---

## 🚀 Getting Started

### Prerequisites
*   **Java**: JDK 21 or higher (Tested on Java 26)
*   **Build Tool**: Gradle 8.x or 9.x (Wrapper included)

### 1. Clone & Build
```bash
git clone https://github.com/quintusjonath-jemy/logshield.git
cd logshield
gradle build
```

### 2. Run the Server
For development mode:
```bash
gradle run
```

For production deployment:
```bash
# Build standalone distribution
gradle installDist

# Run the startup script
./build/install/logshield/bin/logshield
```

Once running, access the dashboard by visiting: **[http://localhost:8080](http://localhost:8080)**

---

## 🧪 Testing Ingestion

### 1. Ingest logs via HTTP POST (`Port 8081`)
Send unstructured log logs containing emails, tokens, or cards to `/logs`:
```bash
curl -X POST -d "User user.name@domain.com authorized with session: gP3zW9qT5xY7mK2vH8jN4fC1sQ0wD6eB" http://localhost:8081/logs
```
**Output Response:**
```text
User [REDACTED_EMAIL] authorized with session: [REDACTED_SECRET:6560dd40]
```

### 2. Stream logs via TCP Socket (`Port 8082`)
Simulate direct syslog streaming or agent forwarding using Python socket piping:
```bash
python3 -c "import socket; s=socket.socket(); s.connect(('localhost', 8082)); s.sendall(b'Database failure on 192.168.1.1, connection timeout.\\n'); print(s.recv(1024).decode())"
```
**Output Response:**
```text
Database failure on [HASHED_IPV4_ADDRESS:c5eb5a4c], connection timeout.
```

---

## ⚙️ Configuration Schema (`config.json`)

Configure ports, Shannon Entropy thresholds, and PII match actions dynamically:

```json
{
  "httpPort": 8081,
  "tcpPort": 8082,
  "dashboardPort": 8080,
  "entropyThreshold": 4.5,
  "rules": [
    {
      "name": "EMAIL",
      "regex": "(?i)[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}",
      "mask": "[REDACTED_EMAIL]",
      "action": "MASK"
    },
    {
      "name": "IPV4_ADDRESS",
      "regex": "\\\b(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\\b",
      "mask": "[REDACTED_IP]",
      "action": "HASH"
    }
  ]
}
```

Modifying this file while LogShield is active will output log statements verifying successful, dynamic in-memory hot-reloads without server restarts.

---

## 🛠️ Tech Stack & Key Java Concepts Used

*   **Virtual Threads**: High-performance lightweight concurrency executing parallel socket listeners and HTTP connections.
*   **Java WatchService API**: System file events listener allowing runtime configuration hot-swapping.
*   **Java NIO & Buffers**: Stream reading and memory management for low-latency line-by-line processing.
*   **Thread-Safe Concurrency**: Atomic registers (`AtomicLong`, `AtomicInteger`) and thread-safe collections (`ConcurrentHashMap`) protecting metrics collectors across thousands of concurrent logging streams.
