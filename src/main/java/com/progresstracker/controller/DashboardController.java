package com.progresstracker.controller;

import com.progresstracker.model.Roadmap;
import com.progresstracker.model.Task;
import com.progresstracker.service.DataService;
import com.progresstracker.service.ProgressService;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class DashboardController {
    @FXML
    private VBox dashboardVBox;

    private DataService dataService;
    private ProgressService progressService;

    public void setServices(DataService dataService, ProgressService progressService) {
        this.dataService = dataService;
        this.progressService = progressService;
        loadDashboard();
    }

    private void loadDashboard() {
        dashboardVBox.getChildren().clear();
        dashboardVBox.setPadding(new Insets(20));
        dashboardVBox.setSpacing(20);

        // Metrics row
        GridPane metricsGrid = createMetricsGrid();
        dashboardVBox.getChildren().add(metricsGrid);

        // Roadmap overview chart
        VBox chartBox = createRoadmapChart();
        dashboardVBox.getChildren().add(chartBox);

        // Recent activity
        VBox activityBox = createRecentActivityBox();
        dashboardVBox.getChildren().add(activityBox);

        // Streak & stats
        VBox streakBox = createStreakStatsBox();
        dashboardVBox.getChildren().add(streakBox);
    }

    private GridPane createMetricsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        // Total Tasks
        VBox totalTasksCard = createMetricCard("Total Tasks", String.valueOf(progressService.getTotalTaskCount()));
        grid.add(totalTasksCard, 0, 0);

        // Completed
        VBox completedCard = createMetricCard("Completed", String.valueOf(progressService.getCompletedTaskCount()));
        grid.add(completedCard, 1, 0);

        // In Progress
        VBox inProgressCard = createMetricCard("In Progress", String.valueOf(progressService.getInProgressRoadmapCount()));
        grid.add(inProgressCard, 2, 0);

        // Overall Progress
        VBox progressCard = createMetricCard("Overall Progress", String.format("%.1f%%", progressService.getOverallProgressPercentage()));
        grid.add(progressCard, 3, 0);

        return grid;
    }

    private VBox createMetricCard(String title, String value) {
        VBox card = new VBox();
        card.setPadding(new Insets(15));
        card.setSpacing(10);
        card.setStyle("-fx-border-color: #45475a; -fx-border-width: 1; -fx-background-color: #313244; -fx-border-radius: 5;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #a6adc7;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 24; -fx-font-weight: bold; -fx-text-fill: #a6e3a1;");

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    private VBox createRoadmapChart() {
        VBox chartBox = new VBox();
        chartBox.setPadding(new Insets(15));
        chartBox.setStyle("-fx-border-color: #45475a; -fx-border-width: 1; -fx-background-color: #313244; -fx-border-radius: 5;");

        Label chartTitle = new Label("Roadmap Overview");
        chartTitle.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #cdd6f4;");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis(0, 100, 10);
        yAxis.setLabel("Progress %");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setStyle("-fx-background-color: transparent;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Roadmap roadmap : dataService.getAppData().getRoadmaps()) {
            if (!roadmap.isArchived()) {
                series.getData().add(new XYChart.Data<>(roadmap.getTitle(), roadmap.getProgressPercentage()));
            }
        }
        barChart.getData().add(series);

        chartBox.getChildren().addAll(chartTitle, barChart);
        return chartBox;
    }

    private VBox createRecentActivityBox() {
        VBox activityBox = new VBox();
        activityBox.setPadding(new Insets(15));
        activityBox.setSpacing(10);
        activityBox.setStyle("-fx-border-color: #45475a; -fx-border-width: 1; -fx-background-color: #313244; -fx-border-radius: 5;");

        Label activityTitle = new Label("Recent Activity");
        activityTitle.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #cdd6f4;");

        List<Task> recentTasks = progressService.getRecentlyCompletedTasks(10);
        for (Task task : recentTasks) {
            HBox activityItem = new HBox();
            activityItem.setSpacing(10);
            activityItem.setPadding(new Insets(5));

            Label taskLabel = new Label("✓ " + task.getTitle());
            taskLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #a6e3a1;");

            Label timeLabel = new Label(progressService.formatTimeAgo(task.getCompletedAt()));
            timeLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #a6adc7;");

            activityItem.getChildren().addAll(taskLabel, timeLabel);
            activityBox.getChildren().add(activityItem);
        }

        activityBox.getChildren().add(0, activityTitle);
        return activityBox;
    }

    private VBox createStreakStatsBox() {
        VBox streakBox = new VBox();
        streakBox.setPadding(new Insets(15));
        streakBox.setSpacing(10);
        streakBox.setStyle("-fx-border-color: #45475a; -fx-border-width: 1; -fx-background-color: #313244; -fx-border-radius: 5;");

        Label streakTitle = new Label("Streak & Stats");
        streakTitle.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #cdd6f4;");

        Label streakLabel = new Label("🔥 Current Streak: " + progressService.getCurrentStreak() + " days");
        streakLabel.setStyle("-fx-font-size: 13; -fx-text-fill: #f5a97f;");

        Label weekLabel = new Label("📊 This Week: " + progressService.getCompletedTasksThisWeek() + " tasks");
        weekLabel.setStyle("-fx-font-size: 13; -fx-text-fill: #a6e3a1;");

        Label hoursLabel = new Label("⏱ Total Hours: " + progressService.getTotalHoursLogged() + " hours");
        hoursLabel.setStyle("-fx-font-size: 13; -fx-text-fill: #89b4fa;");

        streakBox.getChildren().addAll(streakTitle, streakLabel, weekLabel, hoursLabel);
        return streakBox;
    }
}
