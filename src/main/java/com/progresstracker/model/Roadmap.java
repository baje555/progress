package com.progresstracker.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Roadmap {
    @JsonProperty("id")
    private String id;

    @JsonProperty("title")
    private String title;

    @JsonProperty("description")
    private String description;

    @JsonProperty("category")
    private String category;

    @JsonProperty("iconEmoji")
    private String iconEmoji;

    @JsonProperty("phases")
    private List<Phase> phases;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;

    @JsonProperty("isArchived")
    private boolean isArchived;

    // Backward compatibility - ignore these fields if present in old data
    @JsonProperty(value = "totalTaskCount", access = JsonProperty.Access.WRITE_ONLY)
    private Integer totalTaskCount;
    
    @JsonProperty(value = "progressPercentage", access = JsonProperty.Access.WRITE_ONLY)
    private Double progressPercentage;
    
    @JsonProperty(value = "completedTaskCount", access = JsonProperty.Access.WRITE_ONLY)
    private Integer completedTaskCount;

    public Roadmap() {
        this.id = UUID.randomUUID().toString();
        this.phases = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.isArchived = false;
    }

    public Roadmap(String title) {
        this();
        this.title = title;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.updatedAt = LocalDateTime.now();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getIconEmoji() {
        return iconEmoji;
    }

    public void setIconEmoji(String iconEmoji) {
        this.iconEmoji = iconEmoji;
    }

    public List<Phase> getPhases() {
        return phases;
    }

    public void setPhases(List<Phase> phases) {
        this.phases = phases;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isArchived() {
        return isArchived;
    }

    public void setArchived(boolean archived) {
        isArchived = archived;
        this.updatedAt = LocalDateTime.now();
    }

    public void addPhase(Phase phase) {
        phase.setOrderIndex(this.phases.size());
        this.phases.add(phase);
        this.updatedAt = LocalDateTime.now();
    }

    public void removePhase(String phaseId) {
        this.phases.removeIf(p -> p.getId().equals(phaseId));
        this.updatedAt = LocalDateTime.now();
    }

    public int getTotalTaskCount() {
        return this.phases.stream().mapToInt(p -> p.getTasks().size()).sum();
    }

    public int getCompletedTaskCount() {
        return this.phases.stream().mapToInt(Phase::getCompletedTaskCount).sum();
    }

    public double getProgressPercentage() {
        int total = getTotalTaskCount();
        if (total == 0) {
            return 0;
        }
        return (double) getCompletedTaskCount() / total * 100;
    }
}
