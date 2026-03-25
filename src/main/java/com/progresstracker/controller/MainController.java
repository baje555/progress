package com.progresstracker.controller;

import com.progresstracker.model.Roadmap;
import com.progresstracker.service.DataService;
import com.progresstracker.service.ProgressService;
import com.progresstracker.ui.dialogs.AddRoadmapDialog;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import java.io.IOException;

public class MainController {
    @FXML
    private BorderPane mainBorderPane;
    @FXML
    private VBox sidebarVBox;
    @FXML
    private VBox roadmapListVBox;
    @FXML
    private Label statusLabel;

    private DataService dataService;
    private ProgressService progressService;
    private DashboardController dashboardController;
    private RoadmapController roadmapController;
    private com.progresstracker.controller.NotesController notesController;
    private com.progresstracker.model.NotesData notesData;

    @FXML
    public void initialize() {
        setupSidebar();
    }

    public void setServices(DataService dataService, ProgressService progressService) {
        this.dataService = dataService;
        this.progressService = progressService;
        this.notesData = dataService.loadNotesData();
        loadRoadmaps();
        showDashboard();
    }

    private Button activeNavBtn = null;

    private void setupSidebar() {
        sidebarVBox.setSpacing(0);
        sidebarVBox.setPadding(new Insets(0));

        // ── App logo / title ──────────────────────────────────────
        Label appTitle = new Label("Progress");
        appTitle.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #cba6f7; -fx-padding: 18 16 14 16;");
        sidebarVBox.getChildren().add(appTitle);

        // ── Nav buttons ───────────────────────────────────────────
        Button dashboardBtn = navButton("⬛  Dashboard", false);
        dashboardBtn.setOnAction(e -> { setActive(dashboardBtn); showDashboard(); });

        Button notesBtn = navButton("📝  Notes", false);
        notesBtn.setOnAction(e -> { setActive(notesBtn); showNotes(); });

        sidebarVBox.getChildren().addAll(dashboardBtn, notesBtn);

        // ── Roadmaps section ──────────────────────────────────────
        // Collapsible header
        Button roadmapsHeader = new Button("🗺  Roadmaps  ▾");
        roadmapsHeader.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #a6adc7;" +
            "-fx-font-size: 11;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 16 6 16;" +
            "-fx-alignment: CENTER_LEFT;" +
            "-fx-cursor: hand;" +
            "-fx-max-width: Infinity;");
        roadmapsHeader.setMaxWidth(Double.MAX_VALUE);

        roadmapListVBox = new VBox();
        roadmapListVBox.setSpacing(0);
        roadmapListVBox.setPadding(new Insets(0, 8, 4, 8));

        final boolean[] roadmapsExpanded = {true};
        roadmapsHeader.setOnAction(e -> {
            roadmapsExpanded[0] = !roadmapsExpanded[0];
            roadmapListVBox.setVisible(roadmapsExpanded[0]);
            roadmapListVBox.setManaged(roadmapsExpanded[0]);
            roadmapsHeader.setText(roadmapsExpanded[0] ? "🗺  Roadmaps  ▾" : "🗺  Roadmaps  ▸");
        });

        sidebarVBox.getChildren().addAll(roadmapsHeader, roadmapListVBox);

        // ── Add roadmap ───────────────────────────────────────────
        Button addRoadmapBtn = new Button("＋  Add Roadmap");
        addRoadmapBtn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #6c7086;" +
            "-fx-font-size: 11;" +
            "-fx-padding: 6 16 10 16;" +
            "-fx-alignment: CENTER_LEFT;" +
            "-fx-cursor: hand;" +
            "-fx-max-width: Infinity;");
        addRoadmapBtn.setMaxWidth(Double.MAX_VALUE);
        addRoadmapBtn.setOnAction(e -> addNewRoadmap());
        sidebarVBox.getChildren().add(addRoadmapBtn);

        // Set dashboard as initially active
        setActive(dashboardBtn);
    }

    private Button navButton(String text, boolean active) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        btn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #a6adc7;" +
            "-fx-font-size: 13;" +
            "-fx-padding: 10 16;" +
            "-fx-cursor: hand;" +
            "-fx-max-width: Infinity;");
        return btn;
    }

    private void setActive(Button btn) {
        if (activeNavBtn != null) {
            activeNavBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #a6adc7;" +
                "-fx-font-size: 13;" +
                "-fx-padding: 10 16;" +
                "-fx-cursor: hand;" +
                "-fx-max-width: Infinity;");
        }
        activeNavBtn = btn;
        btn.setStyle(
            "-fx-background-color: #45475a;" +
            "-fx-text-fill: #cdd6f4;" +
            "-fx-font-size: 13;" +
            "-fx-padding: 10 16;" +
            "-fx-cursor: hand;" +
            "-fx-max-width: Infinity;" +
            "-fx-border-color: #cba6f7;" +
            "-fx-border-width: 0 0 0 3;");
    }

    private void loadRoadmaps() {
        roadmapListVBox.getChildren().clear();
        for (Roadmap roadmap : dataService.getAppData().getRoadmaps()) {
            if (!roadmap.isArchived()) {
                Button roadmapBtn = new Button(roadmap.getIconEmoji() + "  " + roadmap.getTitle());
                roadmapBtn.setMaxWidth(Double.MAX_VALUE);
                roadmapBtn.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                roadmapBtn.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #a6adc7;" +
                    "-fx-font-size: 12;" +
                    "-fx-padding: 8 16;" +
                    "-fx-cursor: hand;" +
                    "-fx-max-width: Infinity;");
                roadmapBtn.setOnAction(e -> {
                    setActive(roadmapBtn);
                    showRoadmap(roadmap);
                });
                roadmapListVBox.getChildren().add(roadmapBtn);
            }
        }
    }

    private void addNewRoadmap() {
        com.progresstracker.ui.dialogs.AddRoadmapDialog.show(null).ifPresent(roadmap -> {
            dataService.getAppData().addRoadmap(roadmap);
            dataService.notifyDataChanged();
            loadRoadmaps();
        });
    }

    private void showDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            javafx.scene.Parent dashboardView = loader.load();
            dashboardController = loader.getController();
            dashboardController.setServices(dataService, progressService);
            mainBorderPane.setCenter(dashboardView);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showRoadmap(Roadmap roadmap) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/roadmap.fxml"));
            javafx.scene.Parent roadmapView = loader.load();
            roadmapController = loader.getController();
            roadmapController.setServices(dataService, progressService);
            roadmapController.setOnRoadmapDeleted(() -> {
                loadRoadmaps();
                showDashboard();
            });
            roadmapController.loadRoadmap(roadmap);
            mainBorderPane.setCenter(roadmapView);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void updateStatus(String message) {
        statusLabel.setText(message);
    }

    private void showNotes() {
        com.progresstracker.ui.NotesView notesView = new com.progresstracker.ui.NotesView(dataService);
        SplitPane notesRoot = notesView.buildView();
        mainBorderPane.setCenter(notesRoot);
    }
}
