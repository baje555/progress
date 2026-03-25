package com.progresstracker.ui.dialogs;

import com.progresstracker.model.Roadmap;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.util.Optional;

public class AddRoadmapDialog {
    private static final String[] EMOJIS = {"🎯", "🔐", "📚", "💼", "🏆", "🚀", "🎓", "💡", "🔧", "📊", "🌟", "⚡", "🎨", "🧠", "🎬", "🏃", "🎪", "🎭", "🎸", "🎮"};
    private static final String[] CATEGORIES = {"Learning", "Career", "Project", "Personal", "Health", "Other"};

    public static Optional<Roadmap> show(Roadmap existingRoadmap) {
        Dialog<Roadmap> dialog = new Dialog<>();
        dialog.setTitle(existingRoadmap == null ? "Create New Roadmap" : "Edit Roadmap");
        dialog.setHeaderText(existingRoadmap == null ? "Create a new roadmap to track your progress" : "Edit roadmap details");

        // Create content
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        titleField.setPromptText("Roadmap title");
        titleField.setPrefWidth(300);

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description (optional)");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);

        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll(CATEGORIES);
        categoryCombo.setValue("Learning");

        ComboBox<String> emojiCombo = new ComboBox<>();
        emojiCombo.getItems().addAll(EMOJIS);
        emojiCombo.setValue("🎯");

        if (existingRoadmap != null) {
            titleField.setText(existingRoadmap.getTitle());
            descriptionArea.setText(existingRoadmap.getDescription() != null ? existingRoadmap.getDescription() : "");
            categoryCombo.setValue(existingRoadmap.getCategory() != null ? existingRoadmap.getCategory() : "Learning");
            emojiCombo.setValue(existingRoadmap.getIconEmoji() != null ? existingRoadmap.getIconEmoji() : "🎯");
        }

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(descriptionArea, 1, 1);
        grid.add(new Label("Category:"), 0, 2);
        grid.add(categoryCombo, 1, 2);
        grid.add(new Label("Icon:"), 0, 3);
        grid.add(emojiCombo, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                if (titleField.getText().trim().isEmpty()) {
                    showError("Title is required");
                    return null;
                }
                Roadmap roadmap = existingRoadmap != null ? existingRoadmap : new Roadmap(titleField.getText());
                if (existingRoadmap != null) {
                    roadmap.setTitle(titleField.getText());
                }
                roadmap.setDescription(descriptionArea.getText());
                roadmap.setCategory(categoryCombo.getValue());
                roadmap.setIconEmoji(emojiCombo.getValue());
                return roadmap;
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
