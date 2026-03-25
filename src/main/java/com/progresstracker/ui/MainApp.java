package com.progresstracker.ui;

import com.progresstracker.controller.MainController;
import com.progresstracker.service.DataService;
import com.progresstracker.service.ProgressService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import java.io.IOException;
import java.io.File;
import java.io.FileWriter;

public class MainApp extends Application {
    private DataService dataService;
    private ProgressService progressService;
    private MainController mainController;

    @Override
    public void start(Stage primaryStage) throws IOException {
        // Initialize services
        dataService = new DataService();
        dataService.loadData();
        progressService = new ProgressService(dataService.getAppData());
        
        // Load FXML
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
        javafx.scene.Parent root = loader.load();
        mainController = loader.getController();
        mainController.setServices(dataService, progressService);
        
        // Create scene
        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/css/dark-theme.css").toExternalForm());
        
        // Configure stage
        primaryStage.setTitle("Progress Tracker");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1200);
        primaryStage.setMinHeight(800);
        primaryStage.show();
        
        // Start auto-save
        dataService.startAutoSave(30);
        
        // Show welcome dialog on first launch
        if (dataService.getAppData().getRoadmaps().size() == 1) {
            showWelcomeDialog();
        }
    }

    private void showWelcomeDialog() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Welcome to Progress Tracker");
        alert.setHeaderText("Welcome!");
        alert.setContentText("Your Web CTF → Pentester roadmap has been loaded. Start tracking your progress!");
        alert.showAndWait();
    }

    @Override
    public void stop() throws Exception {
        dataService.stopAutoSave();
        dataService.saveData();
        // Save notes data on application exit
        com.progresstracker.model.NotesData notesData = dataService.loadNotesData();
        dataService.saveNotesData(notesData);
        exportAllNotesToTxt(notesData);
        super.stop();
    }

    private void exportAllNotesToTxt(com.progresstracker.model.NotesData notesData) {
        try {
            String notesDir = System.getProperty("user.home") + "/.local/share/progress-tracker/notes";
            File dir = new File(notesDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            for (com.progresstracker.model.Note note : notesData.getNotes()) {
                String filename = note.getTitle().replaceAll("[^a-zA-Z0-9_-]", "_");
                if (filename.isEmpty()) filename = "note";
                
                File file = new File(notesDir, filename + ".txt");
                try (java.io.FileWriter writer = new java.io.FileWriter(file)) {
                    writer.write("# " + note.getTitle() + "\n");
                    writer.write("Updated: " + note.getUpdatedAt() + "\n");
                    writer.write("---\n\n");
                    writer.write(note.getContent() != null ? note.getContent() : "");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
