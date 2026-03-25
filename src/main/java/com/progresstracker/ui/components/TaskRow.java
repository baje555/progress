package com.progresstracker.ui.components;

import com.progresstracker.model.Task;
import com.progresstracker.model.TaskCategory;
import com.progresstracker.model.TaskPriority;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;

public class TaskRow extends HBox {
    private final Task task;
    private final CheckBox checkbox;
    private final Label titleLabel;
    private final Label priorityBadge;
    private final Label categoryBadge;
    private final Runnable onTaskChanged;
    private final Runnable onTaskEdit;
    private final Runnable onTaskDelete;

    public TaskRow(Task task, Runnable onTaskChanged, Runnable onTaskEdit, Runnable onTaskDelete) {
        this.task = task;
        this.onTaskChanged = onTaskChanged;
        this.onTaskEdit = onTaskEdit;
        this.onTaskDelete = onTaskDelete;
        
        setPadding(new Insets(8));
        setSpacing(10);
        setStyle("-fx-border-color: #45475a; -fx-border-width: 0 0 1 0;");

        // Checkbox
        checkbox = new CheckBox();
        checkbox.setSelected(task.isCompleted());
        checkbox.setOnAction(e -> {
            task.setCompleted(checkbox.isSelected());
            updateTaskRowStyle();
            if (onTaskChanged != null) {
                onTaskChanged.run();
            }
        });

        // Title
        titleLabel = new Label(task.getTitle());
        titleLabel.setStyle("-fx-font-size: 13; -fx-text-fill: #cdd6f4; -fx-cursor: hand;");
        if (task.isCompleted()) {
            titleLabel.setStyle(titleLabel.getStyle() + "; -fx-text-decoration: line-through;");
        }

        // Double-click title to edit inline
        titleLabel.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                javafx.scene.control.TextField tf = new javafx.scene.control.TextField(task.getTitle());
                tf.setStyle("-fx-font-size: 13; -fx-text-fill: #cdd6f4; -fx-control-inner-background: #45475a; -fx-border-color: #89b4fa; -fx-border-width: 1;");
                HBox.setHgrow(tf, Priority.ALWAYS);
                int idx = getChildren().indexOf(titleLabel);
                getChildren().set(idx, tf);
                tf.requestFocus();
                tf.selectAll();
                Runnable commit = () -> {
                    String newTitle = tf.getText().trim();
                    if (!newTitle.isEmpty()) {
                        task.setTitle(newTitle);
                        titleLabel.setText(newTitle);
                    }
                    getChildren().set(getChildren().indexOf(tf), titleLabel);
                    if (onTaskChanged != null) onTaskChanged.run();
                };
                tf.setOnAction(ev -> commit.run());
                tf.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
                    if (!isFocused) commit.run();
                });
            }
        });

        // Priority badge
        priorityBadge = new Label(task.getPriority().toString());
        priorityBadge.setStyle("-fx-padding: 2 6; -fx-border-radius: 3; -fx-background-color: " + task.getPriority().getColor() + "; -fx-text-fill: white; -fx-font-size: 10;");

        // Category badge
        categoryBadge = new Label(task.getCategory().toString());
        categoryBadge.setStyle("-fx-padding: 2 6; -fx-border-radius: 3; -fx-background-color: #6c7086; -fx-text-fill: white; -fx-font-size: 10;");

        // Edit button
        Button editBtn = new Button("✏");
        editBtn.setStyle("-fx-font-size: 10; -fx-padding: 0 5; -fx-background-color: transparent; -fx-text-fill: #89b4fa;");
        editBtn.setOnAction(e -> onTaskEdit.run());

        // Delete button
        Button deleteBtn = new Button("🗑");
        deleteBtn.setStyle("-fx-font-size: 10; -fx-padding: 0 5; -fx-background-color: transparent; -fx-text-fill: #f38ba8;");
        deleteBtn.setOnAction(e -> onTaskDelete.run());

        // Layout
        HBox.setHgrow(titleLabel, Priority.ALWAYS);
        getChildren().addAll(checkbox, titleLabel, priorityBadge, categoryBadge, editBtn, deleteBtn);

        updateTaskRowStyle();
    }

    private void updateTaskRowStyle() {
        if (task.isCompleted()) {
            setStyle("-fx-opacity: 0.6; -fx-border-color: #45475a; -fx-border-width: 0 0 1 0;");
            titleLabel.setStyle(titleLabel.getStyle() + "; -fx-text-decoration: line-through;");
        } else {
            setStyle("-fx-opacity: 1.0; -fx-border-color: #45475a; -fx-border-width: 0 0 1 0;");
            titleLabel.setStyle("-fx-font-size: 13; -fx-text-fill: #cdd6f4;");
        }
    }

    public Task getTask() {
        return task;
    }

    public CheckBox getCheckbox() {
        return checkbox;
    }
}
