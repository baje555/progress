package com.progresstracker.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Phase {
    @JsonProperty("id")
    private String id;

    @JsonProperty("title")
    private String title;

    @JsonProperty("description")
    private String description;

    @JsonProperty("colorHex")
    private String colorHex;

    @JsonProperty("timeEstimate")
    private String timeEstimate;

    @JsonProperty("orderIndex")
    private int orderIndex;

    @JsonProperty("tasks")
    private List<Task> tasks;

    @JsonProperty("tips")
    private List<String> tips;

    @JsonProperty("isExpanded")
    private boolean isExpanded;

    // Backward compatibility - ignore these fields if present in old data
    @JsonProperty(value = "progressPercentage", access = JsonProperty.Access.WRITE_ONLY)
    private Double progressPercentage;
    
    @JsonProperty(value = "completedTaskCount", access = JsonProperty.Access.WRITE_ONLY)
    private Integer completedTaskCount;
    
    @JsonProperty(value = "expanded", access = JsonProperty.Access.WRITE_ONLY)
    private Boolean expanded;

    public Phase() {
        this.id = UUID.randomUUID().toString();
        this.tasks = new ArrayList<>();
        this.tips = new ArrayList<>();
        this.isExpanded = true;
        this.colorHex = "#3B8BD4";
    }

    public Phase(String title) {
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

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }

    public String getTimeEstimate() {
        return timeEstimate;
    }

    public void setTimeEstimate(String timeEstimate) {
        this.timeEstimate = timeEstimate;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    public List<String> getTips() {
        return tips;
    }

    public void setTips(List<String> tips) {
        this.tips = tips;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }

    public void addTask(Task task) {
        this.tasks.add(task);
    }

    public void removeTask(String taskId) {
        this.tasks.removeIf(t -> t.getId().equals(taskId));
    }

    public int getCompletedTaskCount() {
        return (int) this.tasks.stream().filter(Task::isCompleted).count();
    }

    public double getProgressPercentage() {
        if (this.tasks.isEmpty()) {
            return 0;
        }
        return (double) getCompletedTaskCount() / this.tasks.size() * 100;
    }
}
