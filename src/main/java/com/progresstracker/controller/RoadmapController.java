package com.progresstracker.controller;

import com.progresstracker.model.Phase;
import com.progresstracker.model.Roadmap;
import com.progresstracker.model.Task;
import com.progresstracker.service.DataService;
import com.progresstracker.service.ProgressService;
import com.progresstracker.ui.components.PhaseCard;
import com.progresstracker.ui.dialogs.AddPhaseDialog;
import com.progresstracker.ui.dialogs.AddTaskDialog;
import com.progresstracker.ui.dialogs.ConfirmDeleteDialog;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class RoadmapController {
    @FXML
    private VBox roadmapVBox;

    private DataService dataService;
    private ProgressService progressService;
    private Roadmap currentRoadmap;
    private Runnable onRoadmapDeleted;

    public void setServices(DataService dataService, ProgressService progressService) {
        this.dataService = dataService;
        this.progressService = progressService;
    }

    public void setOnRoadmapDeleted(Runnable callback) {
        this.onRoadmapDeleted = callback;
    }

    public void loadRoadmap(Roadmap roadmap) {
        this.currentRoadmap = roadmap;
        roadmapVBox.getChildren().clear();
        roadmapVBox.setPadding(new Insets(20));
        roadmapVBox.setSpacing(15);

        // Header
        HBox headerBox = createHeaderBox();
        roadmapVBox.getChildren().add(headerBox);

        // Phases
        ScrollPane scrollPane = new ScrollPane();
        VBox phasesContainer = new VBox();
        phasesContainer.setSpacing(10);
        phasesContainer.setPadding(new Insets(10));

        for (Phase phase : roadmap.getPhases()) {
            PhaseCard phaseCard = new PhaseCard(
                    phase,
                    this::onPhaseChanged,
                    () -> editPhase(phase),
                    () -> deletePhase(phase),
                    () -> addTaskToPhase(phase),
                    this::editTask,
                    this::deleteTask
            );
            phasesContainer.getChildren().add(phaseCard);
        }

        scrollPane.setContent(phasesContainer);
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        roadmapVBox.getChildren().add(scrollPane);
    }

    private HBox createHeaderBox() {
        HBox headerBox = new HBox();
        headerBox.setSpacing(15);
        headerBox.setPadding(new Insets(0, 0, 15, 0));
        headerBox.setStyle("-fx-border-color: #45475a; -fx-border-width: 0 0 1 0;");

        Label titleLabel = new Label(currentRoadmap.getIconEmoji() + " " + currentRoadmap.getTitle());
        titleLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #cdd6f4; -fx-cursor: hand;");

        // Double-click roadmap title to edit inline
        titleLabel.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                javafx.scene.control.TextField tf = new javafx.scene.control.TextField(currentRoadmap.getTitle());
                tf.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #cdd6f4; -fx-control-inner-background: #45475a; -fx-border-color: #89b4fa; -fx-border-width: 1;");
                int idx = headerBox.getChildren().indexOf(titleLabel);
                headerBox.getChildren().set(idx, tf);
                HBox.setHgrow(tf, Priority.ALWAYS);
                tf.requestFocus();
                tf.selectAll();
                Runnable commit = () -> {
                    String newTitle = tf.getText().trim();
                    if (!newTitle.isEmpty()) {
                        currentRoadmap.setTitle(newTitle);
                        titleLabel.setText(currentRoadmap.getIconEmoji() + " " + newTitle);
                        dataService.notifyDataChanged();
                    }
                    headerBox.getChildren().set(headerBox.getChildren().indexOf(tf), titleLabel);
                };
                tf.setOnAction(ev -> commit.run());
                tf.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
                    if (!isFocused) commit.run();
                });
            }
        });

        Label descriptionLabel = new Label(currentRoadmap.getDescription() != null ? currentRoadmap.getDescription() : "");
        descriptionLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #a6adc7; -fx-cursor: hand;");
        descriptionLabel.setWrapText(true);

        // Double-click description to edit inline
        descriptionLabel.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                javafx.scene.control.TextField tf = new javafx.scene.control.TextField(currentRoadmap.getDescription() != null ? currentRoadmap.getDescription() : "");
                tf.setStyle("-fx-font-size: 12; -fx-text-fill: #cdd6f4; -fx-control-inner-background: #45475a; -fx-border-color: #89b4fa; -fx-border-width: 1;");
                // description is not in headerBox — it's not shown there, skip for now
                // We only handle it if it were in the layout; currently it's not added to headerBox
            }
        });

        // Progress bar
        double progress = currentRoadmap.getProgressPercentage();
        Label progressLabel = new Label(String.format("%.0f%%", progress));
        progressLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #a6e3a1;");

        // Buttons
        Button addPhaseBtn = new Button("+ Add Phase");
        addPhaseBtn.setStyle("-fx-padding: 8; -fx-font-size: 12;");
        addPhaseBtn.setOnAction(e -> addPhase());

        Button editBtn = new Button("✏ Edit");
        editBtn.setStyle("-fx-padding: 8; -fx-font-size: 12;");
        editBtn.setOnAction(e -> editRoadmap());

        Button deleteBtn = new Button("🗑 Delete");
        deleteBtn.setStyle("-fx-padding: 8; -fx-font-size: 12; -fx-text-fill: #f38ba8;");
        deleteBtn.setOnAction(e -> deleteRoadmap());

        Button archiveBtn = new Button("Archive");
        archiveBtn.setStyle("-fx-padding: 8; -fx-font-size: 12;");
        archiveBtn.setOnAction(e -> archiveRoadmap());

        HBox.setHgrow(titleLabel, Priority.ALWAYS);
        headerBox.getChildren().addAll(titleLabel, progressLabel, addPhaseBtn, editBtn, deleteBtn, archiveBtn);

        return headerBox;
    }

    private void addPhase() {
        com.progresstracker.ui.dialogs.AddPhaseDialog.show(null).ifPresent(phase -> {
            currentRoadmap.addPhase(phase);
            dataService.notifyDataChanged();
            loadRoadmap(currentRoadmap);
        });
    }

    private void editPhase(Phase phase) {
        com.progresstracker.ui.dialogs.AddPhaseDialog.show(phase).ifPresent(editedPhase -> {
            dataService.notifyDataChanged();
            loadRoadmap(currentRoadmap);
        });
    }

    private void deletePhase(Phase phase) {
        if (ConfirmDeleteDialog.show(phase.getTitle(), "Phase")) {
            currentRoadmap.removePhase(phase.getId());
            dataService.notifyDataChanged();
            loadRoadmap(currentRoadmap);
        }
    }

    private void addTaskToPhase(Phase phase) {
        com.progresstracker.ui.dialogs.AddTaskDialog.show(null).ifPresent(task -> {
            phase.addTask(task);
            dataService.notifyDataChanged();
            loadRoadmap(currentRoadmap);
        });
    }

    private void editTask(Task task) {
        com.progresstracker.ui.dialogs.AddTaskDialog.show(task).ifPresent(editedTask -> {
            dataService.notifyDataChanged();
            loadRoadmap(currentRoadmap);
        });
    }

    private void deleteTask(Task task) {
        if (ConfirmDeleteDialog.show(task.getTitle(), "Task")) {
            for (Phase phase : currentRoadmap.getPhases()) {
                phase.removeTask(task.getId());
            }
            dataService.notifyDataChanged();
            loadRoadmap(currentRoadmap);
        }
    }

    private void editRoadmap() {
        com.progresstracker.ui.dialogs.AddRoadmapDialog.show(currentRoadmap).ifPresent(editedRoadmap -> {
            dataService.notifyDataChanged();
            loadRoadmap(currentRoadmap);
        });
    }

    private void deleteRoadmap() {
        if (ConfirmDeleteDialog.show(currentRoadmap.getTitle(), "Roadmap")) {
            dataService.getAppData().removeRoadmap(currentRoadmap.getId());
            dataService.notifyDataChanged();
            
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Roadmap Deleted");
            alert.setContentText("The roadmap has been successfully deleted.");
            alert.showAndWait();
            
            if (onRoadmapDeleted != null) {
                onRoadmapDeleted.run();
            }
        }
    }

    private void archiveRoadmap() {
        if (ConfirmDeleteDialog.show(currentRoadmap.getTitle(), "Roadmap")) {
            currentRoadmap.setArchived(true);
            dataService.notifyDataChanged();
        }
    }

    private void onPhaseChanged() {
        dataService.notifyDataChanged();
        loadRoadmap(currentRoadmap);
    }
}
