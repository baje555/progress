package com.progresstracker.controller;

import com.progresstracker.model.Note;
import com.progresstracker.service.DataService;
import com.progresstracker.ui.components.MarkdownRenderer;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;
import java.io.IOException;
import java.net.URL;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.UUID;

/**
 * NotesController — drop-in replacement.
 *
 * WIRING CHECKLIST (match your FXML fx:id names):
 *   noteListContainer   → VBox inside the "Your Notes" ScrollPane
 *   notesScrollPane     → the left ScrollPane (Your Notes panel)
 *   editorContainer     → the VBox/AnchorPane that holds the editor area
 *   noteTitleField      → TextField at the top for note title
 *   updatedLabel        → Label showing "Updated: ..."
 *   saveButton          → Button "Save (Ctrl+S)"
 *   deleteButton        → Button "Delete"
 *   newNoteButton       → Button "+ New Note"
 *   savedFeedbackLabel  → Label next to save button (initially invisible)
 *
 * If your FXML uses different fx:id names, either rename them in FXML
 * or rename the @FXML fields here — they must match exactly.
 */
public class NotesController implements Initializable {
    // ── FXML injected fields — rename to match your FXML fx:id ───
    @FXML private VBox       noteListContainer;    // left panel list
    @FXML private ScrollPane notesScrollPane;      // left panel scroll
    @FXML private VBox       editorContainer;      // right panel wrapper
    @FXML private TextField  noteTitleField;       // note title input
    @FXML private Label      updatedLabel;         // "Updated: ..." label
    @FXML private Button     saveButton;
    @FXML private Button     deleteButton;
    @FXML private Button     newNoteButton;
    @FXML private Label      savedFeedbackLabel;   // "Saved ✓" flash label

    // ── Internal state ────────────────────────────────────────────
    private DataService dataService;
    private com.progresstracker.model.NotesData notesData;
    private java.util.List<Note> notes = new ArrayList<>();
    private Note currentNote = null;

    // The raw-text editor (edit mode)
    private TextArea editorTextArea;

    // The rendered scroll pane (view mode) — null when in edit mode
    private ScrollPane renderedScrollPane = null;

    private boolean isEditMode = true;

    private static final DateTimeFormatter DT_FMT =
        DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' HH:mm");
    private static final DateTimeFormatter FILE_FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // ── Init ──────────────────────────────────────────────────────

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Build the TextArea once and reuse it
        editorTextArea = buildEditorTextArea();

        // Style the left panel dark
        styleLeftPanel();

        // Wire buttons
        if (saveButton   != null) saveButton.setOnAction(e -> handleSave());
        if (deleteButton != null) deleteButton.setOnAction(e -> handleDelete());
        if (newNoteButton != null) newNoteButton.setOnAction(e -> handleNewNote());

        // Ctrl+S shortcut
        if (editorContainer != null) {
            editorContainer.sceneProperty().addListener((obs, old, scene) -> {
                if (scene != null) {
                    scene.getAccelerators().put(
                        new javafx.scene.input.KeyCodeCombination(
                            javafx.scene.input.KeyCode.S,
                            javafx.scene.input.KeyCombination.CONTROL_DOWN),
                        this::handleSave);
                }
            });
        }

        // Hide feedback label initially
        if (savedFeedbackLabel != null) {
            savedFeedbackLabel.setVisible(false);
            savedFeedbackLabel.setStyle("-fx-text-fill: #a6e3a1; -fx-font-size: 13px;");
        }
    }

    /** Call this from your MainController after construction */
    public void setDataService(DataService dataService) {
        this.dataService = dataService;
        this.notesData = dataService.loadNotesData();
        loadNotes();
    }

    // ── Data loading ──────────────────────────────────────────────

    private void loadNotes() {
        notes.clear();
        if (notesData != null && notesData.getNotes() != null) {
            notes.addAll(notesData.getNotes());
        }
        refreshNoteList();
        if (!notes.isEmpty()) {
            selectNote(notes.get(0));
        } else {
            clearEditor();
        }
    }

    private void refreshNoteList() {
        if (noteListContainer == null) return;
        noteListContainer.getChildren().clear();
        noteListContainer.setStyle("-fx-background-color: #1e1e2e; -fx-padding: 8;");
        for (Note note : notes) {
            noteListContainer.getChildren().add(buildNoteCard(note));
        }
    }

    // ── Note card (left panel) ────────────────────────────────────

    private VBox buildNoteCard(Note note) {
        VBox card = new VBox(4);
        card.setPadding(new Insets(10, 12, 10, 12));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setUserData(note);

        Label titleLbl = new Label(firstLine(note.getContent(), note.getTitle()));
        titleLbl.setStyle("-fx-text-fill: #cdd6f4;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: 500;");
        titleLbl.setMaxWidth(Double.MAX_VALUE);
        titleLbl.setEllipsisString("...");

        Label dateLbl = new Label(formatDate(note.getUpdatedAt()));
        dateLbl.setStyle("-fx-text-fill: #6c7086; -fx-font-size: 11px;");

        card.getChildren().addAll(titleLbl, dateLbl);

        boolean selected = currentNote != null &&
            currentNote.getId().equals(note.getId());
        applyCardStyle(card, selected);

        card.setOnMouseClicked(e -> selectNote(note));

        card.setOnMouseEntered(e -> {
            if (currentNote == null || !currentNote.getId().equals(note.getId())) {
                applyCardStyle(card, false);
                card.setStyle(card.getStyle() +
                    "-fx-background-color: #2a2a3d;");
            }
        });

        card.setOnMouseExited(e -> {
            boolean sel = currentNote != null &&
                currentNote.getId().equals(note.getId());
            applyCardStyle(card, sel);
        });

        return card;
    }

    private void applyCardStyle(VBox card, boolean selected) {
        card.setStyle("-fx-background-color: " + (selected ? "#45475a" : "#313244") + ";" +
            "-fx-background-radius: 6;" +
            "-fx-border-color: " + (selected ? "#cba6f7" : "transparent") + ";" +
            "-fx-border-width: 0 0 0 3;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 10 12 10 12;");
    }

    // ── Select / clear ────────────────────────────────────────────

    private void selectNote(Note note) {
        currentNote = note;
        refreshNoteList();   // re-renders cards with correct selection style
        if (noteTitleField != null) {
            noteTitleField.setText(note.getTitle() != null ? note.getTitle() : "");
        }
        if (updatedLabel != null) {
            updatedLabel.setText("Updated: " + formatDate(note.getUpdatedAt()));
        }
        // Always open in edit mode when selecting a note
        showEditMode(note.getContent() != null ? note.getContent() : "");
    }

    private void clearEditor() {
        currentNote = null;
        if (noteTitleField != null) noteTitleField.setText("");
        if (updatedLabel   != null) updatedLabel.setText("");
        showEditMode("");
    }

    // ── Edit / render mode ────────────────────────────────────────

    /** Shows the raw TextArea for editing */
    private void showEditMode(String content) {
        editorTextArea.setText(content != null ? content : "");
        isEditMode = true;
        if (editorContainer == null) return;

        // Remove rendered pane if present
        if (renderedScrollPane != null) {
            editorContainer.getChildren().remove(renderedScrollPane);
            renderedScrollPane = null;
        }

        // Add TextArea if not already present
        if (!editorContainer.getChildren().contains(editorTextArea)) {
            editorContainer.getChildren().add(editorTextArea);
            VBox.setVgrow(editorTextArea, Priority.ALWAYS);
        }
        editorTextArea.requestFocus();
    }

    /** Renders markdown and swaps in the rendered pane */
    private void showRenderedMode(String content) {
        isEditMode = false;

        // Build rendered scroll pane
        renderedScrollPane = MarkdownRenderer.renderScrollable(content);
        renderedScrollPane.setMaxWidth(Double.MAX_VALUE);
        renderedScrollPane.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(renderedScrollPane, Priority.ALWAYS);

        // Click anywhere on rendered view → back to edit mode
        renderedScrollPane.setOnMouseClicked(e -> showEditMode(content));
        renderedScrollPane.getContent().setOnMouseClicked(e -> showEditMode(content));

        if (editorContainer == null) return;

        // Swap TextArea → renderedScrollPane
        if (editorContainer.getChildren().contains(editorTextArea)) {
            int idx = editorContainer.getChildren().indexOf(editorTextArea);
            editorContainer.getChildren().set(idx, renderedScrollPane);
        } else {
            editorContainer.getChildren().add(renderedScrollPane);
        }
    }

    // ── Save ──────────────────────────────────────────────────────

    @FXML
    private void handleSave() {
        if (currentNote == null) return;

        String rawContent = editorTextArea.getText();
        String title = (noteTitleField != null && !noteTitleField.getText().isBlank())
            ? noteTitleField.getText().trim()
            : firstLine(rawContent, "Untitled Note");

        // 1. Update model
        currentNote.setContent(rawContent);
        currentNote.setTitle(title);
        currentNote.setUpdatedAt(LocalDateTime.now());

        // 2. Save JSON (your existing DataService)
        if (dataService != null) {
            dataService.saveData();
            dataService.saveNotesData(notesData);
        }

        // 3. Save .txt file
        saveNoteToTxtFile(currentNote);

        // 4. Update timestamp label
        if (updatedLabel != null) {
            updatedLabel.setText("Updated: " +
                currentNote.getUpdatedAt().format(DT_FMT));
        }

        // 5. Refresh note list (updates title in left panel)
        refreshNoteList();

        // 6. Switch to rendered mode
        showRenderedMode(rawContent);

        // 7. Flash "Saved ✓"
        flashSaved();
    }

    // ── Delete ────────────────────────────────────────────────────

    @FXML
    private void handleDelete() {
        if (currentNote == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Note");
        confirm.setHeaderText("Delete \"" + currentNote.getTitle() + "\"?");
        confirm.setContentText("This cannot be undone.");
        confirm.getDialogPane().setStyle("-fx-background-color: #1e1e2e; -fx-font-size: 13px;");

        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                String deletedId = currentNote.getId();
                notes.remove(currentNote);
                if (notesData != null && notesData.getNotes() != null) {
                    notesData.getNotes().remove(currentNote);
                    if (dataService != null) {
                        dataService.saveNotesData(notesData);
                    }
                }
                deleteNoteFile(deletedId);
                currentNote = null;
                if (!notes.isEmpty()) {
                    selectNote(notes.get(0));
                } else {
                    clearEditor();
                }
                refreshNoteList();
            }
        });
    }

    // ── New note ──────────────────────────────────────────────────

    @FXML
    private void handleNewNote() {
        Note note = new Note();
        note.setId(UUID.randomUUID().toString());
        note.setTitle("New Note");
        note.setContent("");
        note.setCreatedAt(LocalDateTime.now());
        note.setUpdatedAt(LocalDateTime.now());
        notes.add(0, note);

        if (notesData != null) {
            if (notesData.getNotes() == null) {
                notesData.setNotes(new ArrayList<>());
            }
            notesData.getNotes().add(0, note);
            if (dataService != null) {
                dataService.saveNotesData(notesData);
            }
        }

        refreshNoteList();
        selectNote(note);
    }

    // ── .txt file persistence ─────────────────────────────────────

    private void saveNoteToTxtFile(Note note) {
        try {
            Path dir = Paths.get(System.getProperty("user.home"),
                ".local/share/progress-tracker", "notes");
            Files.createDirectories(dir);
            Path file = dir.resolve(note.getId() + ".txt");
            String sep = "─".repeat(40);
            String content =
                "TITLE:   " + safe(note.getTitle()) + "\n" +
                "CREATED: " + fmt(note.getCreatedAt()) + "\n" +
                "UPDATED: " + fmt(note.getUpdatedAt()) + "\n" +
                sep + "\n" +
                safe(note.getContent());
            Files.writeString(file, content,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException ex) {
            System.err.println("[NotesController] Failed to save .txt: " +
                ex.getMessage());
        }
    }

    private void deleteNoteFile(String id) {
        try {
            Path file = Paths.get(System.getProperty("user.home"),
                ".local/share/progress-tracker", "notes", id + ".txt");
            Files.deleteIfExists(file);
        } catch (IOException ex) {
            System.err.println("[NotesController] Failed to delete .txt: " +
                ex.getMessage());
        }
    }

    // ── UI helpers ────────────────────────────────────────────────

    private TextArea buildEditorTextArea() {
        TextArea ta = new TextArea();
        ta.setWrapText(true);
        ta.setMaxWidth(Double.MAX_VALUE);
        ta.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(ta, Priority.ALWAYS);
        ta.setStyle("-fx-control-inner-background: #1e1e2e;" +
            "-fx-background-color: #1e1e2e;" +
            "-fx-text-fill: #cdd6f4;" +
            "-fx-font-family: 'JetBrains Mono', 'Fira Code', 'Courier New', monospace;" +
            "-fx-font-size: 14px;" +
            "-fx-border-color: #a6e3a1;" +
            "-fx-border-width: 1px;" +
            "-fx-border-radius: 4px;" +
            "-fx-background-radius: 4px;" +
            "-fx-highlight-fill: #313244;" +
            "-fx-highlight-text-fill: #cdd6f4;" +
            "-fx-prompt-text-fill: #6c7086;");
        ta.setPromptText("# Heading 1\n## Heading 2\n### Heading 3\n\nPlain text here...\n- Bullet item\n**Bold text**");
        return ta;
    }

    private void styleLeftPanel() {
        if (notesScrollPane != null) {
            notesScrollPane.setStyle("-fx-background: #1e1e2e;" +
                "-fx-background-color: #1e1e2e;");
            notesScrollPane.skinProperty().addListener((obs, o, n) -> {
                if (n != null) {
                    javafx.scene.Node viewport = notesScrollPane.lookup(".viewport");
                    if (viewport != null) {
                        viewport.setStyle("-fx-background-color: #1e1e2e;");
                    }
                }
            });
        }
        if (noteListContainer != null) {
            noteListContainer.setStyle("-fx-background-color: #1e1e2e; -fx-spacing: 6;");
        }
    }

    private void flashSaved() {
        if (savedFeedbackLabel == null) return;
        savedFeedbackLabel.setText("Saved ✓");
        savedFeedbackLabel.setOpacity(1.0);
        savedFeedbackLabel.setVisible(true);
        FadeTransition ft = new FadeTransition(Duration.millis(1200), savedFeedbackLabel);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setDelay(Duration.millis(900));
        ft.setOnFinished(e -> savedFeedbackLabel.setVisible(false));
        ft.play();
    }

    // ── Tiny utilities ────────────────────────────────────────────

    private String firstLine(String content, String fallback) {
        if (content == null || content.isBlank()) return fallback;
        for (String line : content.split("\n")) {
            String stripped = line.replaceAll("^#+\\s*", "").trim();
            if (!stripped.isEmpty()) return stripped;
        }
        return fallback;
    }

    private String formatDate(LocalDateTime dt) {
        if (dt == null) return "";
        return dt.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
    }

    private String fmt(LocalDateTime dt) {
        if (dt == null) return "—";
        return dt.format(FILE_FMT);
    }

    private String safe(String s) {
        return s != null ? s : "";
    }
}
