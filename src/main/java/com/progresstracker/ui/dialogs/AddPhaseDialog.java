package com.progresstracker.ui.dialogs;

import com.progresstracker.model.Phase;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import java.util.Optional;

public class AddPhaseDialog {
    public static Optional<Phase> show(Phase existingPhase) {
        Dialog<Phase> dialog = new Dialog<>();
        dialog.setTitle(existingPhase == null ? "Add Phase" : "Edit Phase");
        dialog.setHeaderText(existingPhase == null ? "Add a new phase to your roadmap" : "Edit phase details");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        titleField.setPromptText("Phase title");
        titleField.setPrefWidth(300);

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description (optional)");
        descriptionArea.setPrefRowCount(2);
        descriptionArea.setWrapText(true);

        TextField timeEstimateField = new TextField();
        timeEstimateField.setPromptText("e.g., Months 1-2");

        TextArea tipsArea = new TextArea();
        tipsArea.setPromptText("Tips and warnings (optional)");
        tipsArea.setPrefRowCount(2);
        tipsArea.setWrapText(true);

        ColorPicker colorPicker = new ColorPicker();
        colorPicker.setValue(Color.web("#3B8BD4"));

        if (existingPhase != null) {
            titleField.setText(existingPhase.getTitle());
            descriptionArea.setText(existingPhase.getDescription() != null ? existingPhase.getDescription() : "");
            timeEstimateField.setText(existingPhase.getTimeEstimate() != null ? existingPhase.getTimeEstimate() : "");
            if (!existingPhase.getTips().isEmpty()) {
                tipsArea.setText(String.join("\n", existingPhase.getTips()));
            }
            colorPicker.setValue(Color.web(existingPhase.getColorHex()));
        }

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(descriptionArea, 1, 1);
        grid.add(new Label("Time Estimate:"), 0, 2);
        grid.add(timeEstimateField, 1, 2);
        grid.add(new Label("Tips:"), 0, 3);
        grid.add(tipsArea, 1, 3);
        grid.add(new Label("Color:"), 0, 4);
        grid.add(colorPicker, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                if (titleField.getText().trim().isEmpty()) {
                    showError("Title is required");
                    return null;
                }
                Phase phase = existingPhase != null ? existingPhase : new Phase();
                phase.setTitle(titleField.getText());
                phase.setDescription(descriptionArea.getText());
                phase.setTimeEstimate(timeEstimateField.getText());
                phase.setColorHex(String.format("#%02X%02X%02X",
                        (int) (colorPicker.getValue().getRed() * 255),
                        (int) (colorPicker.getValue().getGreen() * 255),
                        (int) (colorPicker.getValue().getBlue() * 255)));
                
                String tipsText = tipsArea.getText().trim();
                phase.getTips().clear();
                if (!tipsText.isEmpty()) {
                    phase.getTips().add(tipsText);
                }
                
                return phase;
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
