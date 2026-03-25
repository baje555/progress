package com.progresstracker.ui.components;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.util.Duration;

public class ProgressBar extends VBox {
    private final Region fillRegion;
    private final Label percentLabel;
    private double currentProgress;

    public ProgressBar(double initialProgress) {
        this.currentProgress = initialProgress;

        setPadding(new Insets(0));
        setSpacing(4);

        // Progress bar background
        Region background = new Region();
        background.setStyle("-fx-background-color: #45475a; -fx-border-radius: 3;");
        background.setPrefHeight(8);

        // Progress bar fill
        fillRegion = new Region();
        fillRegion.setStyle("-fx-background-color: #a6e3a1; -fx-border-radius: 3;");
        fillRegion.setPrefHeight(8);
        fillRegion.setPrefWidth(initialProgress * 3); // Assuming 300px width

        // Container for fill
        HBox fillContainer = new HBox();
        fillContainer.getChildren().add(fillRegion);
        fillContainer.setPrefHeight(8);
        fillContainer.setStyle("-fx-background-color: #45475a; -fx-border-radius: 3;");

        // Percent label
        percentLabel = new Label(String.format("%.0f%%", initialProgress));
        percentLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #a6adc7;");

        getChildren().addAll(fillContainer, percentLabel);
    }

    public void setProgress(double progress) {
        progress = Math.max(0, Math.min(100, progress));
        
        Timeline timeline = new Timeline();
        timeline.getKeyFrames().add(new KeyFrame(Duration.millis(600),
                new KeyValue(fillRegion.prefWidthProperty(), progress * 3, Interpolator.EASE_OUT)));
        timeline.play();

        percentLabel.setText(String.format("%.0f%%", progress));
        this.currentProgress = progress;
    }

    public double getProgress() {
        return currentProgress;
    }
}
