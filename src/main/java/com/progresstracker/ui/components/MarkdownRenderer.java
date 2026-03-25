package com.progresstracker.ui.components;

import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class MarkdownRenderer {
    private static final String BG = "#1e1e2e";
    private static final String BORDER_COLOR = "#a6e3a1";

    public static ScrollPane renderScrollable(String content) {
        VBox vbox = render(content);
        ScrollPane scroll = new ScrollPane(vbox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + BG + "; -fx-background-color: " + BG + "; -fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1px;");
        
        scroll.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                javafx.scene.Node viewport = scroll.lookup(".viewport");
                if (viewport != null) {
                    viewport.setStyle("-fx-background-color: " + BG + ";");
                }
            }
        });
        
        return scroll;
    }

    public static VBox render(String content) {
        VBox container = new VBox(6);
        container.setStyle("-fx-background-color: " + BG + "; -fx-padding: 20;");
        container.setMaxWidth(Double.MAX_VALUE);
        container.setFillWidth(true);

        if (content == null || content.isEmpty()) {
            container.getChildren().add(createLabel("", "#cdd6f4", 14, false));
            return container;
        }

        String[] lines = content.split("\n", -1);
        for (String line : lines) {
            container.getChildren().add(parseLine(line));
        }

        return container;
    }

    private static javafx.scene.Node parseLine(String line) {
        if (line == null || line.isEmpty()) {
            Region spacer = new Region();
            spacer.setPrefHeight(8);
            spacer.setMaxHeight(8);
            return spacer;
        }

        if (line.startsWith("###### ")) {
            return createLabel(line.substring(7), "#f38ba8", 13, true);
        } else if (line.startsWith("##### ")) {
            return createLabel(line.substring(6), "#fab387", 14, true);
        } else if (line.startsWith("#### ")) {
            return createLabel(line.substring(5), "#a6e3a1", 16, true);
        } else if (line.startsWith("### ")) {
            return createLabel(line.substring(4), "#94e2d5", 18, true);
        } else if (line.startsWith("## ")) {
            return createLabel(line.substring(3), "#89b4fa", 22, true);
        } else if (line.startsWith("# ")) {
            return createLabel(line.substring(2), "#cba6f7", 28, true);
        } else if (line.startsWith("- ") || line.startsWith("* ")) {
            return createLabel("•  " + line.substring(2), "#cdd6f4", 14, false);
        } else if (line.startsWith("**") && line.endsWith("**") && line.length() > 4) {
            return createLabel(line.substring(2, line.length() - 2), "#f9e2af", 14, true);
        } else if (line.equals("---")) {
            Region hr = new Region();
            hr.setPrefHeight(1);
            hr.setMaxWidth(Double.MAX_VALUE);
            hr.setStyle("-fx-background-color: #313244;");
            return hr;
        } else {
            return createLabel(line, "#cdd6f4", 14, false);
        }
    }

    private static Label createLabel(String text, String color, double size, boolean bold) {
        Label label = new Label(text);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: " + color + "; -fx-font-size: " + size + "px; -fx-font-weight: " + (bold ? "bold" : "normal") + "; -fx-font-family: 'JetBrains Mono', 'Courier New', monospace; -fx-wrap-text: true; -fx-padding: " + getPadding(size) + ";");
        return label;
    }

    private static String getPadding(double size) {
        if (size >= 28) return "10 0 4 0";
        if (size >= 22) return "8 0 3 0";
        if (size >= 18) return "6 0 2 0";
        if (size >= 16) return "4 0 2 0";
        return "1 0 1 0";
    }
}
