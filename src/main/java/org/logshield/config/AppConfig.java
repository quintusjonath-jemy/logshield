package org.logshield.config;

import java.util.List;

public class AppConfig {
    private int httpPort;
    private int tcpPort;
    private int dashboardPort;
    private double entropyThreshold;
    private List<RedactionRule> rules;

    public AppConfig() {}

    public int getHttpPort() {
        return httpPort;
    }

    public void setHttpPort(int httpPort) {
        this.httpPort = httpPort;
    }

    public int getTcpPort() {
        return tcpPort;
    }

    public void setTcpPort(int tcpPort) {
        this.tcpPort = tcpPort;
    }

    public int getDashboardPort() {
        return dashboardPort;
    }

    public void setDashboardPort(int dashboardPort) {
        this.dashboardPort = dashboardPort;
    }

    public double getEntropyThreshold() {
        return entropyThreshold;
    }

    public void setEntropyThreshold(double entropyThreshold) {
        this.entropyThreshold = entropyThreshold;
    }

    public List<RedactionRule> getRules() {
        return rules;
    }

    public void setRules(List<RedactionRule> rules) {
        this.rules = rules;
    }
}
