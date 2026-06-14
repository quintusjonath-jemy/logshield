package org.logshield.ui;

public class DashboardHtml {
    public static final String HTML = """
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>LogShield - Real-Time PII Redaction Control Center</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;600;800&family=Plus+Jakarta+Sans:wght@300;400;500;700&display=swap" rel="stylesheet">
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <style>
        :root {
            --bg-color: #0b0f19;
            --panel-bg: rgba(22, 30, 49, 0.65);
            --border-color: rgba(255, 255, 255, 0.08);
            --primary: #4f46e5;
            --primary-glow: rgba(79, 70, 229, 0.35);
            --accent-green: #10b981;
            --accent-green-glow: rgba(16, 185, 129, 0.2);
            --accent-red: #ef4444;
            --accent-purple: #8b5cf6;
            --text-main: #f3f4f6;
            --text-muted: #9ca3af;
        }

        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: 'Plus Jakarta Sans', sans-serif;
        }

        body {
            background-color: var(--bg-color);
            color: var(--text-main);
            min-height: 100vh;
            overflow-x: hidden;
            background-image: 
                radial-gradient(circle at 10% 20%, rgba(79, 70, 229, 0.15) 0%, transparent 40%),
                radial-gradient(circle at 90% 80%, rgba(139, 92, 246, 0.12) 0%, transparent 45%);
            background-attachment: fixed;
            padding-bottom: 40px;
        }

        /* Glassmorphism utility */
        .glass-panel {
            background: var(--panel-bg);
            backdrop-filter: blur(16px);
            -webkit-backdrop-filter: blur(16px);
            border: 1px solid var(--border-color);
            border-radius: 16px;
            box-shadow: 0 8px 32px 0 rgba(0, 0, 0, 0.3);
        }

        /* Navigation Header */
        header {
            max-width: 1400px;
            margin: 24px auto;
            padding: 16px 32px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .logo-container {
            display: flex;
            align-items: center;
            gap: 12px;
        }

        .logo-icon {
            width: 38px;
            height: 38px;
            background: linear-gradient(135deg, var(--primary), var(--accent-purple));
            border-radius: 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            box-shadow: 0 0 20px var(--primary-glow);
        }

        .logo-icon svg {
            width: 22px;
            height: 22px;
            fill: white;
        }

        .logo-text {
            font-family: 'Outfit', sans-serif;
            font-size: 24px;
            font-weight: 800;
            background: linear-gradient(to right, #ffffff, #a5b4fc);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            letter-spacing: 0.5px;
        }

        .status-badge {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 14px;
            font-weight: 600;
            background: rgba(16, 185, 129, 0.1);
            color: var(--accent-green);
            padding: 6px 16px;
            border-radius: 9999px;
            border: 1px solid rgba(16, 185, 129, 0.2);
            box-shadow: 0 0 15px var(--accent-green-glow);
        }

        .status-dot {
            width: 8px;
            height: 8px;
            background-color: var(--accent-green);
            border-radius: 50%;
            animation: pulse 2s infinite;
        }

        @keyframes pulse {
            0% { transform: scale(0.9); opacity: 0.6; }
            50% { transform: scale(1.2); opacity: 1; }
            100% { transform: scale(0.9); opacity: 0.6; }
        }

        /* Layout Grid */
        main {
            max-width: 1400px;
            margin: 0 auto;
            padding: 0 24px;
            display: grid;
            grid-template-columns: 2fr 1fr;
            gap: 24px;
        }

        .full-width {
            grid-column: span 2;
        }

        /* Metric Cards */
        .metrics-grid {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 16px;
            margin-bottom: 24px;
        }

        .metric-card {
            padding: 24px;
            position: relative;
            overflow: hidden;
            transition: transform 0.3s ease, box-shadow 0.3s ease;
        }

        .metric-card:hover {
            transform: translateY(-2px);
            border-color: rgba(255, 255, 255, 0.15);
            box-shadow: 0 12px 40px 0 rgba(0, 0, 0, 0.4);
        }

        .metric-label {
            font-size: 13px;
            text-transform: uppercase;
            letter-spacing: 1px;
            color: var(--text-muted);
            margin-bottom: 8px;
        }

        .metric-val {
            font-family: 'Outfit', sans-serif;
            font-size: 32px;
            font-weight: 700;
            color: #ffffff;
            margin-bottom: 4px;
        }

        .metric-sub {
            font-size: 12px;
            color: var(--accent-green);
            display: flex;
            align-items: center;
            gap: 4px;
        }

        /* Large Panels */
        .dashboard-panel {
            padding: 28px;
            margin-bottom: 24px;
        }

        .panel-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 24px;
        }

        .panel-title {
            font-family: 'Outfit', sans-serif;
            font-size: 18px;
            font-weight: 600;
            letter-spacing: 0.5px;
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .panel-title svg {
            width: 20px;
            height: 20px;
            fill: var(--primary);
        }

        /* Charts Section */
        .chart-container {
            height: 300px;
            position: relative;
        }

        /* Redactions Categories List */
        .redactions-list {
            display: flex;
            flex-direction: column;
            gap: 12px;
        }

        .redaction-item {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 14px 18px;
            background: rgba(255, 255, 255, 0.02);
            border: 1px solid rgba(255, 255, 255, 0.04);
            border-radius: 10px;
            transition: background 0.2s ease;
        }

        .redaction-item:hover {
            background: rgba(255, 255, 255, 0.04);
        }

        .redaction-info {
            display: flex;
            align-items: center;
            gap: 12px;
        }

        .redaction-tag {
            font-family: 'Outfit', sans-serif;
            font-weight: 600;
            font-size: 11px;
            padding: 4px 8px;
            border-radius: 6px;
            background: rgba(79, 70, 229, 0.15);
            color: #c7d2fe;
            border: 1px solid rgba(79, 70, 229, 0.2);
            letter-spacing: 0.5px;
        }

        .redaction-name {
            font-size: 14px;
            font-weight: 500;
        }

        .redaction-count {
            font-family: 'Outfit', sans-serif;
            font-size: 18px;
            font-weight: 700;
            color: var(--text-main);
        }

        /* Interactive Playground */
        .playground-container {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 20px;
            margin-top: 16px;
        }

        .playground-box {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }

        .playground-label {
            font-size: 13px;
            font-weight: 600;
            color: var(--text-muted);
        }

        textarea {
            width: 100%;
            height: 160px;
            background: rgba(10, 15, 26, 0.8);
            border: 1px solid var(--border-color);
            border-radius: 10px;
            padding: 14px;
            color: var(--text-main);
            font-family: 'Courier New', Courier, monospace;
            font-size: 13px;
            resize: none;
            outline: none;
            transition: border-color 0.2s ease, box-shadow 0.2s ease;
        }

        textarea:focus {
            border-color: var(--primary);
            box-shadow: 0 0 10px var(--primary-glow);
        }

        .redact-btn {
            background: linear-gradient(135deg, var(--primary), var(--accent-purple));
            color: white;
            border: none;
            border-radius: 8px;
            padding: 12px 24px;
            font-family: 'Outfit', sans-serif;
            font-weight: 600;
            font-size: 14px;
            cursor: pointer;
            transition: opacity 0.2s ease, transform 0.1s ease;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            align-self: flex-end;
            margin-top: 12px;
            box-shadow: 0 4px 15px var(--primary-glow);
        }

        .redact-btn:hover {
            opacity: 0.9;
        }

        .redact-btn:active {
            transform: scale(0.98);
        }

        @media(max-width: 1024px) {
            main {
                grid-template-columns: 1fr;
            }
            .full-width {
                grid-column: span 1;
            }
            .metrics-grid {
                grid-template-columns: repeat(2, 1fr);
            }
        }

        @media(max-width: 640px) {
            .metrics-grid {
                grid-template-columns: 1fr;
            }
            .playground-container {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>
<body>

    <header class="glass-panel">
        <div class="logo-container">
            <div class="logo-icon">
                <svg viewBox="0 0 24 24">
                    <path d="M12 1L3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4zm0 10.99h7c-.53 4.12-3.28 7.79-7 8.94V12H5V6.3l7-3.11v8.8z"/>
                </svg>
            </div>
            <div>
                <h1 class="logo-text">LOGSHIELD</h1>
            </div>
        </div>
        <div class="status-badge">
            <div class="status-dot"></div>
            <span>LOGSHIELD ENGINE ACTIVE</span>
        </div>
    </header>

    <main>
        <!-- Metrics Section -->
        <div class="full-width metrics-grid">
            <div class="glass-panel metric-card">
                <div class="metric-label">Processed Logs</div>
                <div class="metric-val" id="stat-total-lines">0</div>
                <div class="metric-sub" style="color: var(--text-muted)">Accumulated total</div>
            </div>
            <div class="glass-panel metric-card">
                <div class="metric-label">Throughput</div>
                <div class="metric-val" id="stat-throughput">0.0</div>
                <div class="metric-sub"><span id="stat-bytes-rate">0.0</span> KB/s</div>
            </div>
            <div class="glass-panel metric-card">
                <div class="metric-label">Avg Processing Time</div>
                <div class="metric-val" id="stat-latency">0.00</div>
                <div class="metric-sub" style="color: var(--text-muted)">microseconds</div>
            </div>
            <div class="glass-panel metric-card">
                <div class="metric-label">Active Sinks</div>
                <div class="metric-val" id="stat-connections">0</div>
                <div class="metric-sub" style="color: var(--accent-purple)">Concurrent streams</div>
            </div>
        </div>

        <!-- Real-Time Chart Panel -->
        <div class="glass-panel dashboard-panel">
            <div class="panel-header">
                <div class="panel-title">
                    <svg viewBox="0 0 24 24"><path d="M16 6l2.29 2.29-4.88 4.88-4-4L2 16.59 3.41 18l6-6 4 4 6.3-6.29L22 12V6z"/></svg>
                    Real-time Throughput (logs/sec)
                </div>
            </div>
            <div class="chart-container">
                <canvas id="throughputChart"></canvas>
            </div>
        </div>

        <!-- Redactions Counter Sidebar -->
        <div class="glass-panel dashboard-panel">
            <div class="panel-header">
                <div class="panel-title">
                    <svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z"/></svg>
                    Redaction Analytics
                </div>
            </div>
            <div class="redactions-list" id="redactions-breakdown">
                <div class="redaction-item">
                    <span class="redaction-name">No leaks detected yet</span>
                    <span class="redaction-count">0</span>
                </div>
            </div>
        </div>

        <!-- Interactive Playground -->
        <div class="full-width glass-panel dashboard-panel">
            <div class="panel-header">
                <div class="panel-title">
                    <svg viewBox="0 0 24 24"><path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-2 10H7v-2h10v2z"/></svg>
                    Compliance Sandbox Playground
                </div>
            </div>
            <div class="playground-container">
                <div class="playground-box">
                    <label class="playground-label" for="raw-input">Raw System Logs (Paste logs with sensitive information)</label>
                    <textarea id="raw-input" placeholder="Example: 2026-06-14 INFO [User-19] Email: admin@domain.com, CreditCard: 4111-2222-3333-4444. Password: SuperSecretKey123!"></textarea>
                </div>
                <div class="playground-box">
                    <label class="playground-label" for="sanitized-output">Sanitized Compliant Output</label>
                    <textarea id="sanitized-output" readonly placeholder="Redacted log stream will appear here..."></textarea>
                </div>
            </div>
            <button class="redact-btn" onclick="testRedaction()">
                <svg style="width:16px;height:16px;" fill="white" viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>
                Sanitize Now
            </button>
        </div>
    </main>

    <script>
        // Setup Throughput Line Chart
        const ctx = document.getElementById('throughputChart').getContext('2d');
        const labels = Array.from({length: 30}, (_, i) => '');
        const dataPoints = Array(30).fill(0);

        const throughputChart = new Chart(ctx, {
            type: 'line',
            data: {
                labels: labels,
                datasets: [{
                    label: 'Logs / Second',
                    data: dataPoints,
                    borderColor: '#4f46e5',
                    borderWidth: 2,
                    backgroundColor: 'rgba(79, 70, 229, 0.05)',
                    fill: true,
                    tension: 0.4,
                    pointRadius: 0
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false }
                },
                scales: {
                    x: { display: false },
                    y: {
                        grid: { color: 'rgba(255, 255, 255, 0.05)' },
                        ticks: { color: '#9ca3af', font: { family: 'Plus Jakarta Sans' } }
                    }
                }
            }
        });

        // Establish Server-Sent Events connection
        const eventSource = new EventSource('/stream-metrics');

        eventSource.onmessage = function(event) {
            const data = JSON.parse(event.data);
            
            // Update Stat Values
            document.getElementById('stat-total-lines').innerText = Number(data.totalLines).toLocaleString();
            document.getElementById('stat-throughput').innerText = Number(data.linesPerSecond).toFixed(1);
            document.getElementById('stat-bytes-rate').innerText = (Number(data.bytesPerSecond) / 1024).toFixed(2);
            document.getElementById('stat-latency').innerText = Number(data.avgLatencyMicros).toFixed(2);
            document.getElementById('stat-connections').innerText = data.activeConnections;

            // Update Chart
            dataPoints.shift();
            dataPoints.push(data.linesPerSecond);
            throughputChart.update('none');

            // Update Redactions list
            const breakdown = document.getElementById('redactions-breakdown');
            breakdown.innerHTML = '';
            
            const redactions = data.redactions;
            const keys = Object.keys(redactions);
            
            if (keys.length === 0) {
                breakdown.innerHTML = `
                    <div class="redaction-item">
                        <span class="redaction-name" style="color: var(--text-muted)">No PII leaks detected yet</span>
                        <span class="redaction-count">0</span>
                    </div>`;
            } else {
                // Sort by count descending
                keys.sort((a, b) => redactions[b] - redactions[a]);
                keys.forEach(key => {
                    const item = document.createElement('div');
                    item.className = 'redaction-item';
                    
                    const isSecret = key.includes("SECRET") || key.includes("KEY") || key.includes("TOKEN");
                    const tagStyle = isSecret ? 'background: rgba(139, 92, 246, 0.15); color: #ddd6fe; border-color: rgba(139, 92, 246, 0.2);' : '';
                    
                    item.innerHTML = `
                        <div class="redaction-info">
                            <span class="redaction-tag" style="${tagStyle}">${isSecret ? 'CONFIDENTIAL' : 'PII'}</span>
                            <span class="redaction-name">${key.replace(/_/g, ' ')}</span>
                        </div>
                        <span class="redaction-count">${redactions[key].toLocaleString()}</span>
                    `;
                    breakdown.appendChild(item);
                });
            }
        };

        eventSource.onerror = function() {
            console.error("SSE stream disconnected.");
        };

        // Sandbox Redactor request
        async function testRedaction() {
            const rawText = document.getElementById('raw-input').value;
            const outputTextarea = document.getElementById('sanitized-output');
            
            if (!rawText.trim()) return;

            try {
                const response = await fetch('/test-redact', {
                    method: 'POST',
                    headers: { 'Content-Type': 'text/plain' },
                    body: rawText
                });
                
                if (response.ok) {
                    const result = await response.text();
                    outputTextarea.value = result;
                } else {
                    outputTextarea.value = "Error: Server failed to redact logs.";
                }
            } catch (err) {
                outputTextarea.value = "Error connecting to server.";
            }
        }
    </script>
</body>
</html>
""";
}
