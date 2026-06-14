package org.logshield.config;

public class RedactionRule {
    private String name;
    private String regex;
    private String mask;
    private String action; // "MASK" or "HASH"

    public RedactionRule() {}

    public RedactionRule(String name, String regex, String mask, String action) {
        this.name = name;
        this.regex = regex;
        this.mask = mask;
        this.action = action;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegex() {
        return regex;
    }

    public void setRegex(String regex) {
        this.regex = regex;
    }

    public String getMask() {
        return mask;
    }

    public void setMask(String mask) {
        this.mask = mask;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }
}
