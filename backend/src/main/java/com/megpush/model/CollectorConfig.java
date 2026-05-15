package com.megpush.model;

public class    CollectorConfig {
    private String name;
    private String cron;
    private boolean enabled;
    private int limit;
    private String lastPushTime;
    private String lastPushStatus;

    public CollectorConfig() {}

    public CollectorConfig(String name, String cron, boolean enabled, int limit) {
        this.name = name;
        this.cron = cron;
        this.enabled = enabled;
        this.limit = limit;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCron() { return cron; }
    public void setCron(String cron) { this.cron = cron; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public int getLimit() { return limit; }
    public void setLimit(int limit) { this.limit = limit; }
    public String getLastPushTime() { return lastPushTime; }
    public void setLastPushTime(String lastPushTime) { this.lastPushTime = lastPushTime; }
    public String getLastPushStatus() { return lastPushStatus; }
    public void setLastPushStatus(String lastPushStatus) { this.lastPushStatus = lastPushStatus; }
}
