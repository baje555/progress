package com.progresstracker.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Task {
    @JsonProperty("id")
    private String id;

    @JsonProperty("title")
    private String title;

    @JsonProperty("description")
    private String description;

    @JsonProperty("isCompleted")
    private boolean isCompleted;

    @JsonProperty("priority")
    private TaskPriority priority;

    @JsonProperty("category")
    private TaskCategory category;

    @JsonProperty("clickAction")
    private String clickAction;

    @JsonProperty("dueDate")
    private LocalDateTime dueDate;

    @JsonProperty("completedAt")
    private LocalDateTime completedAt;

    @JsonProperty("tags")
    private List<String> tags;

    @JsonProperty("notes")
    private List<Note> notes;

    @JsonProperty("estimatedHours")
    private int estimatedHours;

    @JsonProperty("actualHours")
    private int actualHours;

    // Backward compatibility - ignore this field if present in old data
    @JsonProperty(value = "completed", access = JsonProperty.Access.WRITE_ONLY)
    private Boolean completed;

    public Task() {
        this.id = UUID.randomUUID().toString();
        this.tags = new ArrayList<>();
        this.notes = new ArrayList<>();
        this.priority = TaskPriority.MEDIUM;
        this.category = TaskCategory.SKILL;
        this.isCompleted = false;
        this.estimatedHours = 0;
        this.actualHours = 0;
    }

    public Task(String title) {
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
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
        if (completed && this.completedAt == null) {
            this.completedAt = LocalDateTime.now();
        } else if (!completed) {
            this.completedAt = null;
        }
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public TaskCategory getCategory() {
        return category;
    }

    public void setCategory(TaskCategory category) {
        this.category = category;
    }

    public String getClickAction() {
        return clickAction;
    }

    public void setClickAction(String clickAction) {
        this.clickAction = clickAction;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public List<Note> getNotes() {
        return notes;
    }

    public void setNotes(List<Note> notes) {
        this.notes = notes;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }

    public void setEstimatedHours(int estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    public int getActualHours() {
        return actualHours;
    }

    public void setActualHours(int actualHours) {
        this.actualHours = actualHours;
    }

    public void addNote(Note note) {
        this.notes.add(note);
    }

    public void removeNote(String noteId) {
        this.notes.removeIf(n -> n.getId().equals(noteId));
    }
}
