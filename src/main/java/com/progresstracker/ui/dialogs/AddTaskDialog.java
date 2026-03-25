package com.progresstracker.ui.dialogs;

import com.progresstracker.model.Task;
import com.progresstracker.model.TaskCategory;
import com.progresstracker.model.TaskPriority;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Optional;

public class AddTaskDialog {
    public static Optional<Task> show(Task existingTask) {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle(existingTask == null ? "Add Task" : "Edit Task");
        dialog.setHeaderText(existingTask == null ? "Add a new task to this phase" : "Edit task details");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        titleField.setPromptText("Task title");
        titleField.setPrefWidth(300);

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description (optional)");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);

        ComboBox<TaskPriority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(TaskPriority.values());
        priorityCombo.setValue(TaskPriority.MEDIUM);

        ComboBox<TaskCategory> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll(TaskCategory.values());
        categoryCombo.setValue(TaskCategory.SKILL);

        DatePicker dueDatePicker = new DatePicker();
        dueDatePicker.setValue(LocalDate.now().plusDays(7));

        Spinner<Integer> estimatedHoursSpinner = new Spinner<>(0, 999, 0);
        estimatedHoursSpinner.setPrefWidth(100);

        TextField tagsField = new TextField();
        tagsField.setPromptText("Tags (comma-separated)");

        if (existingTask != null) {
            titleField.setText(existingTask.getTitle());
            descriptionArea.setText(existingTask.getDescription() != null ? existingTask.getDescription() : "");
            priorityCombo.setValue(existingTask.getPriority());
            categoryCombo.setValue(existingTask.getCategory());
            if (existingTask.getDueDate() != null) {
                dueDatePicker.setValue(existingTask.getDueDate().toLocalDate());
            }
            estimatedHoursSpinner.getValueFactory().setValue(existingTask.getEstimatedHours());
            if (!existingTask.getTags().isEmpty()) {
                tagsField.setText(String.join(", ", existingTask.getTags()));
            }
        }

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(descriptionArea, 1, 1);
        grid.add(new Label("Priority:"), 0, 2);
        grid.add(priorityCombo, 1, 2);
        grid.add(new Label("Category:"), 0, 3);
        grid.add(categoryCombo, 1, 3);
        grid.add(new Label("Due Date:"), 0, 4);
        grid.add(dueDatePicker, 1, 4);
        grid.add(new Label("Estimated Hours:"), 0, 5);
        grid.add(estimatedHoursSpinner, 1, 5);
        grid.add(new Label("Tags:"), 0, 6);
        grid.add(tagsField, 1, 6);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                if (titleField.getText().trim().isEmpty()) {
                    showError("Title is required");
                    return null;
                }
                Task task = existingTask != null ? existingTask : new Task();
                task.setTitle(titleField.getText());
                task.setDescription(descriptionArea.getText());
                task.setPriority(priorityCombo.getValue());
                task.setCategory(categoryCombo.getValue());
                task.setDueDate(LocalDateTime.of(dueDatePicker.getValue(), LocalTime.MIDNIGHT));
                task.setEstimatedHours(estimatedHoursSpinner.getValue());
                
                String tagsText = tagsField.getText().trim();
                task.getTags().clear();
                if (!tagsText.isEmpty()) {
                    task.getTags().addAll(Arrays.asList(tagsText.split("\\s*,\\s*")));
                }
                
                return task;
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("Invalid Input");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
