package com.progresstracker.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AppData {
    @JsonProperty("roadmaps")
    private List<Roadmap> roadmaps;

    @JsonProperty("lastOpenedRoadmapId")
    private String lastOpenedRoadmapId;

    @JsonProperty("lastSaved")
    private LocalDateTime lastSaved;

    @JsonProperty("settings")
    private AppSettings settings;

    @JsonProperty("notes")
    private List<Note> notes;

    public AppData() {
        this.roadmaps = new ArrayList<>();
        this.notes = new ArrayList<>();
        this.settings = new AppSettings();
        this.lastSaved = LocalDateTime.now();
    }

    public List<Roadmap> getRoadmaps() {
        return roadmaps;
    }

    public void setRoadmaps(List<Roadmap> roadmaps) {
        this.roadmaps = roadmaps;
    }

    public String getLastOpenedRoadmapId() {
        return lastOpenedRoadmapId;
    }

    public void setLastOpenedRoadmapId(String lastOpenedRoadmapId) {
        this.lastOpenedRoadmapId = lastOpenedRoadmapId;
    }

    public LocalDateTime getLastSaved() {
        return lastSaved;
    }

    public void setLastSaved(LocalDateTime lastSaved) {
        this.lastSaved = lastSaved;
    }

    public AppSettings getSettings() {
        return settings;
    }

    public void setSettings(AppSettings settings) {
        this.settings = settings;
    }

    public List<Note> getNotes() {
        return notes;
    }

    public void setNotes(List<Note> notes) {
        this.notes = notes;
    }

    public void addRoadmap(Roadmap roadmap) {
        this.roadmaps.add(roadmap);
        this.lastSaved = LocalDateTime.now();
    }

    public void removeRoadmap(String roadmapId) {
        this.roadmaps.removeIf(r -> r.getId().equals(roadmapId));
        this.lastSaved = LocalDateTime.now();
    }

    public Roadmap getRoadmapById(String id) {
        return this.roadmaps.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public int getTotalTaskCount() {
        return this.roadmaps.stream()
                .filter(r -> !r.isArchived())
                .mapToInt(Roadmap::getTotalTaskCount)
                .sum();
    }

    public int getCompletedTaskCount() {
        return this.roadmaps.stream()
                .filter(r -> !r.isArchived())
                .mapToInt(Roadmap::getCompletedTaskCount)
                .sum();
    }

    public double getOverallProgressPercentage() {
        int total = getTotalTaskCount();
        if (total == 0) {
            return 0;
        }
        return (double) getCompletedTaskCount() / total * 100;
    }
}
