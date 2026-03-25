package com.progresstracker.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AppSettings {
    @JsonProperty("theme")
    private String theme;

    @JsonProperty("showCompleted")
    private boolean showCompleted;

    @JsonProperty("notificationsEnabled")
    private boolean notificationsEnabled;

    @JsonProperty("dataFilePath")
    private String dataFilePath;

    public AppSettings() {
        this.theme = "dark";
        this.showCompleted = true;
        this.notificationsEnabled = true;
        this.dataFilePath = System.getProperty("user.home") + "/.local/share/progress-tracker/data.json";
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public boolean isShowCompleted() {
        return showCompleted;
    }

    public void setShowCompleted(boolean showCompleted) {
        this.showCompleted = showCompleted;
    }

    public boolean isNotificationsEnabled() {
        return notificationsEnabled;
    }

    public void setNotificationsEnabled(boolean notificationsEnabled) {
        this.notificationsEnabled = notificationsEnabled;
    }

    public String getDataFilePath() {
        return dataFilePath;
    }

    public void setDataFilePath(String dataFilePath) {
        this.dataFilePath = dataFilePath;
    }
}
