package com.progresstracker.ui.components;

import com.progresstracker.model.Phase;
import com.progresstracker.model.Task;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

public class PhaseCard extends VBox {
    private final Phase phase;
    private final VBox taskContainer;
    private final Button collapseButton;
    private final Runnable onPhaseChanged;
    private final Runnable onPhaseEdit;
    private final Runnable onPhaseDelete;
    private final Runnable onAddTask;
    private final java.util.function.Consumer<Task> onTaskEdit;
    private final java.util.function.Consumer<Task> onTaskDelete;
    private boolean isExpanded;

    public PhaseCard(Phase phase, Runnable onPhaseChanged, Runnable onPhaseEdit, Runnable onPhaseDelete, 
                     Runnable onAddTask, java.util.function.Consumer<Task> onTaskEdit, java.util.function.Consumer<Task> onTaskDelete) {
        this.phase = phase;
        this.onPhaseChanged = onPhaseChanged;
        this.onPhaseEdit = onPhaseEdit;
        this.onPhaseDelete = onPhaseDelete;
        this.onAddTask = onAddTask;
        this.onTaskEdit = onTaskEdit;
        this.onTaskDelete = onTaskDelete;
        this.isExpanded = phase.isExpanded();

        setPadding(new Insets(12));
        setSpacing(8);
        setStyle("-fx-border-color: #45475a; -fx-border-width: 1; -fx-background-color: #313244; -fx-border-radius: 5;");

        // Header
        HBox header = new HBox();
        header.setSpacing(10);
        header.setPadding(new Insets(0, 0, 8, 0));

        // Color dot
        Circle colorDot = new Circle(6);
        colorDot.setFill(javafx.scene.paint.Color.web(phase.getColorHex()));

        // Title
        Label titleLabel = new Label(phase.getTitle());
        titleLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #cdd6f4; -fx-cursor: hand;");

        // Double-click title to edit inline
        titleLabel.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                javafx.scene.control.TextField tf = new javafx.scene.control.TextField(phase.getTitle());
                tf.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #cdd6f4; -fx-control-inner-background: #45475a; -fx-border-color: #89b4fa; -fx-border-width: 1;");
                tf.setPrefWidth(titleLabel.getWidth());
                int idx = header.getChildren().indexOf(titleLabel);
                header.getChildren().set(idx, tf);
                tf.requestFocus();
                tf.selectAll();
                Runnable commit = () -> {
                    String newTitle = tf.getText().trim();
                    if (!newTitle.isEmpty()) {
                        phase.setTitle(newTitle);
                        titleLabel.setText(newTitle);
                    }
                    header.getChildren().set(header.getChildren().indexOf(tf), titleLabel);
                    if (onPhaseChanged != null) onPhaseChanged.run();
                };
                tf.setOnAction(ev -> commit.run());
                tf.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
                    if (!isFocused) commit.run();
                });
            }
        });

        // Progress
        int completed = phase.getCompletedTaskCount();
        int total = phase.getTasks().size();
        Label progressLabel = new Label(completed + "/" + total + " tasks");
        progressLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #a6adc7;");

        // Time estimate
        if (phase.getTimeEstimate() != null && !phase.getTimeEstimate().isEmpty()) {
            Label timeLabel = new Label(phase.getTimeEstimate());
            timeLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #a6adc7;");
            HBox.setHgrow(timeLabel, Priority.ALWAYS);
            header.getChildren().addAll(colorDot, titleLabel, progressLabel, timeLabel);
        } else {
            HBox.setHgrow(progressLabel, Priority.ALWAYS);
            header.getChildren().addAll(colorDot, titleLabel, progressLabel);
        }

        // Edit button
        Button editBtn = new Button("✏");
        editBtn.setStyle("-fx-font-size: 10; -fx-padding: 0 5; -fx-background-color: transparent; -fx-text-fill: #89b4fa;");
        editBtn.setOnAction(e -> onPhaseEdit.run());

        // Delete button
        Button deleteBtn = new Button("🗑");
        deleteBtn.setStyle("-fx-font-size: 10; -fx-padding: 0 5; -fx-background-color: transparent; -fx-text-fill: #f38ba8;");
        deleteBtn.setOnAction(e -> onPhaseDelete.run());

        // Collapse button
        collapseButton = new Button(isExpanded ? "▼" : "▶");
        collapseButton.setStyle("-fx-font-size: 10; -fx-padding: 0 5;");
        collapseButton.setOnAction(e -> toggleExpanded());
        
        header.getChildren().addAll(editBtn, deleteBtn, collapseButton);

        // Progress bar
        ProgressBar progressBar = new ProgressBar(phase.getProgressPercentage());
        progressBar.setPrefHeight(6);

        // Task container
        taskContainer = new VBox();
        taskContainer.setSpacing(0);
        taskContainer.setStyle("-fx-background-color: transparent;");

        if (isExpanded) {
            populateTasks();
        }

        getChildren().addAll(header, progressBar, taskContainer);
    }

    private void populateTasks() {
        taskContainer.getChildren().clear();
        
        // Tips
        if (!phase.getTips().isEmpty()) {
            for (String tip : phase.getTips()) {
                Label tipLabel = new Label(tip);
                tipLabel.setWrapText(true);
                tipLabel.setStyle("-fx-padding: 8; -fx-background-color: #f9e2af; -fx-text-fill: #1e1e2e; -fx-font-size: 11; -fx-border-radius: 3;");
                taskContainer.getChildren().add(tipLabel);
            }
        }

        // Tasks
        for (Task task : phase.getTasks()) {
            TaskRow taskRow = new TaskRow(
                    task,
                    onPhaseChanged,
                    () -> onTaskEdit.accept(task),
                    () -> onTaskDelete.accept(task)
            );
            taskContainer.getChildren().add(taskRow);
        }

        // Add task button
        Button addTaskButton = new Button("+ Add Task");
        addTaskButton.setStyle("-fx-padding: 8; -fx-font-size: 12; -fx-text-fill: #89b4fa;");
        addTaskButton.setOnAction(e -> onAddTask.run());
        taskContainer.getChildren().add(addTaskButton);
    }

    private void toggleExpanded() {
        isExpanded = !isExpanded;
        phase.setExpanded(isExpanded);
        collapseButton.setText(isExpanded ? "▼" : "▶");

        if (isExpanded) {
            populateTasks();
            animateExpand();
        } else {
            animateCollapse();
        }
    }

    private void animateExpand() {
        Timeline timeline = new Timeline();
        timeline.getKeyFrames().add(new KeyFrame(Duration.millis(300),
                new KeyValue(taskContainer.prefHeightProperty(), 200, Interpolator.EASE_OUT)));
        timeline.play();
    }

    private void animateCollapse() {
        Timeline timeline = new Timeline();
        timeline.getKeyFrames().add(new KeyFrame(Duration.millis(300),
                new KeyValue(taskContainer.prefHeightProperty(), 0, Interpolator.EASE_IN)));
        timeline.setOnFinished(event -> taskContainer.getChildren().clear());
        timeline.play();
    }

    public Phase getPhase() {
        return phase;
    }
}

