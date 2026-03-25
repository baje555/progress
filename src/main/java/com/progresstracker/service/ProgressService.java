package com.progresstracker.service;

import com.progresstracker.model.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProgressService {
    private final AppData appData;

    public ProgressService(AppData appData) {
        this.appData = appData;
    }

    public int getTotalTaskCount() {
        return appData.getRoadmaps().stream()
                .filter(r -> !r.isArchived())
                .mapToInt(Roadmap::getTotalTaskCount)
                .sum();
    }

    public int getCompletedTaskCount() {
        return appData.getRoadmaps().stream()
                .filter(r -> !r.isArchived())
                .mapToInt(Roadmap::getCompletedTaskCount)
                .sum();
    }

    public int getInProgressRoadmapCount() {
        return (int) appData.getRoadmaps().stream()
                .filter(r -> !r.isArchived() && r.getProgressPercentage() > 0 && r.getProgressPercentage() < 100)
                .count();
    }

    public double getOverallProgressPercentage() {
        int total = getTotalTaskCount();
        if (total == 0) {
            return 0;
        }
        return (double) getCompletedTaskCount() / total * 100;
    }

    public List<Task> getRecentlyCompletedTasks(int limit) {
        List<Task> completed = new ArrayList<>();
        for (Roadmap roadmap : appData.getRoadmaps()) {
            if (roadmap.isArchived()) continue;
            for (Phase phase : roadmap.getPhases()) {
                for (Task task : phase.getTasks()) {
                    if (task.isCompleted() && task.getCompletedAt() != null) {
                        completed.add(task);
                    }
                }
            }
        }
        completed.sort((a, b) -> b.getCompletedAt().compareTo(a.getCompletedAt()));
        return completed.subList(0, Math.min(limit, completed.size()));
    }

    public int getCurrentStreak() {
        LocalDate today = LocalDate.now();
        int streak = 0;
        
        for (int i = 0; i < 365; i++) {
            LocalDate checkDate = today.minusDays(i);
            if (!hasCompletedTaskOnDate(checkDate)) {
                break;
            }
            streak++;
        }
        
        return streak;
    }

    private boolean hasCompletedTaskOnDate(LocalDate date) {
        for (Roadmap roadmap : appData.getRoadmaps()) {
            if (roadmap.isArchived()) continue;
            for (Phase phase : roadmap.getPhases()) {
                for (Task task : phase.getTasks()) {
                    if (task.isCompleted() && task.getCompletedAt() != null) {
                        LocalDate completedDate = task.getCompletedAt().toLocalDate();
                        if (completedDate.equals(date)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public int getCompletedTasksThisWeek() {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        
        int count = 0;
        for (Roadmap roadmap : appData.getRoadmaps()) {
            if (roadmap.isArchived()) continue;
            for (Phase phase : roadmap.getPhases()) {
                for (Task task : phase.getTasks()) {
                    if (task.isCompleted() && task.getCompletedAt() != null) {
                        LocalDate completedDate = task.getCompletedAt().toLocalDate();
                        if (!completedDate.isBefore(weekStart) && !completedDate.isAfter(today)) {
                            count++;
                        }
                    }
                }
            }
        }
        return count;
    }

    public int getTotalHoursLogged() {
        return appData.getRoadmaps().stream()
                .filter(r -> !r.isArchived())
                .flatMap(r -> r.getPhases().stream())
                .flatMap(p -> p.getTasks().stream())
                .mapToInt(Task::getActualHours)
                .sum();
    }

    public Map<LocalDate, Integer> getWeeklyHeatmap() {
        Map<LocalDate, Integer> heatmap = new HashMap<>();
        LocalDate today = LocalDate.now();
        
        for (int i = 0; i < 7; i++) {
            LocalDate date = today.minusDays(i);
            int count = 0;
            for (Roadmap roadmap : appData.getRoadmaps()) {
                if (roadmap.isArchived()) continue;
                for (Phase phase : roadmap.getPhases()) {
                    for (Task task : phase.getTasks()) {
                        if (task.isCompleted() && task.getCompletedAt() != null) {
                            LocalDate completedDate = task.getCompletedAt().toLocalDate();
                            if (completedDate.equals(date)) {
                                count++;
                            }
                        }
                    }
                }
            }
            heatmap.put(date, count);
        }
        
        return heatmap;
    }

    public List<Task> searchTasks(String query) {
        List<Task> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        
        for (Roadmap roadmap : appData.getRoadmaps()) {
            if (roadmap.isArchived()) continue;
            for (Phase phase : roadmap.getPhases()) {
                for (Task task : phase.getTasks()) {
                    if (task.getTitle().toLowerCase().contains(lowerQuery) ||
                        (task.getDescription() != null && task.getDescription().toLowerCase().contains(lowerQuery))) {
                        results.add(task);
                    }
                }
            }
        }
        
        return results;
    }

    public List<Task> filterTasks(Roadmap roadmap, String filterType) {
        List<Task> filtered = new ArrayList<>();
        
        for (Phase phase : roadmap.getPhases()) {
            for (Task task : phase.getTasks()) {
                switch (filterType) {
                    case "completed":
                        if (task.isCompleted()) filtered.add(task);
                        break;
                    case "incomplete":
                        if (!task.isCompleted()) filtered.add(task);
                        break;
                    case "critical":
                        if (task.getPriority() == TaskPriority.CRITICAL) filtered.add(task);
                        break;
                    case "high":
                        if (task.getPriority() == TaskPriority.HIGH) filtered.add(task);
                        break;
                    case "skill":
                        if (task.getCategory() == TaskCategory.SKILL) filtered.add(task);
                        break;
                    case "tool":
                        if (task.getCategory() == TaskCategory.TOOL) filtered.add(task);
                        break;
                    case "resource":
                        if (task.getCategory() == TaskCategory.RESOURCE) filtered.add(task);
                        break;
                    case "milestone":
                        if (task.getCategory() == TaskCategory.MILESTONE) filtered.add(task);
                        break;
                    default:
                        filtered.add(task);
                }
            }
        }
        
        return filtered;
    }

    public String formatTimeAgo(LocalDateTime dateTime) {
        LocalDateTime now = LocalDateTime.now();
        long seconds = java.time.temporal.ChronoUnit.SECONDS.between(dateTime, now);
        
        if (seconds < 60) {
            return "just now";
        } else if (seconds < 3600) {
            long minutes = seconds / 60;
            return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
        } else if (seconds < 86400) {
            long hours = seconds / 3600;
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        } else if (seconds < 604800) {
            long days = seconds / 86400;
            return days + " day" + (days > 1 ? "s" : "") + " ago";
        } else {
            long weeks = seconds / 604800;
            return weeks + " week" + (weeks > 1 ? "s" : "") + " ago";
        }
    }
}
