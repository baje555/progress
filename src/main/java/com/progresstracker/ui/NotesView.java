package com.progresstracker.ui;

import com.progresstracker.model.Note;
import com.progresstracker.service.DataService;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class NotesView {

    private final DataService dataService;
    private final List<Note> notes = new ArrayList<>();
    private Note currentNote;

    // Left panel
    private VBox noteListVBox;
    private TextField searchField;
    private Button deleteLeftButton;

    // Right panel
    private TextField titleField;
    private Label updatedLabel;
    private TextArea contentArea;
    private ScrollPane renderedPane;
    private StackPane contentSlot;   // always holds exactly one child
    private boolean isReadMode = false;
    private Label savedLabel;

    // ── Constructor ───────────────────────────────────────────────

    public NotesView(DataService dataService) {
        this.dataService = dataService;
        if (dataService.getAppData().getNotes() == null) {
            dataService.getAppData().setNotes(new ArrayList<>());
        }
        syncFromTxtFiles();
        notes.addAll(dataService.getAppData().getNotes());
        notes.sort((a, b) -> b.getUpdatedAt().compareTo(a.getUpdatedAt()));
    }

    // ── Public entry point ────────────────────────────────────────

    public SplitPane buildView() {
        VBox left = buildLeftPanel();
        VBox right = buildRightPanel();

        SplitPane split = new SplitPane(left, right);
        split.setDividerPositions(0.22);
        split.setStyle("-fx-background-color: #1e1e2e;");

        if (!notes.isEmpty()) selectNote(notes.get(0));
        else clearEditor();

        return split;
    }

    // ── Left panel ────────────────────────────────────────────────

    private VBox buildLeftPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #1e1e2e; -fx-border-color: #313244; -fx-border-width: 0 1 0 0;");

        HBox header = new HBox(10);
        Label title = new Label("🗒 Notes");
        title.setStyle("-fx-font-size: 15; -fx-font-weight: bold; -fx-text-fill: #cdd6f4;");
        Button newBtn = new Button("+ New");
        newBtn.setStyle("-fx-padding: 5 10; -fx-font-size: 11; -fx-text-fill: #cdd6f4; -fx-background-color: #313244; -fx-border-color: #45475a; -fx-border-width: 1;");
        newBtn.setOnAction(e -> createNewNote());
        HBox.setHgrow(title, Priority.ALWAYS);
        header.getChildren().addAll(title, newBtn);
        panel.getChildren().add(header);

        searchField = new TextField();
        searchField.setPromptText("🔍 Search...");
        searchField.setStyle("-fx-control-inner-background: #313244; -fx-text-fill: #cdd6f4; -fx-prompt-text-fill: #6c7086; -fx-border-color: #45475a; -fx-border-width: 1; -fx-padding: 7;");
        searchField.textProperty().addListener((obs, o, n) -> refreshNoteList());
        panel.getChildren().add(searchField);

        noteListVBox = new VBox(6);
        noteListVBox.setPadding(new Insets(4, 0, 4, 0));
        noteListVBox.setStyle("-fx-background-color: #1e1e2e;");

        ScrollPane scroll = new ScrollPane(noteListVBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #1e1e2e; -fx-background-color: #1e1e2e;");
        scroll.skinProperty().addListener((obs, o, n) -> {
            if (n != null) {
                javafx.scene.Node vp = scroll.lookup(".viewport");
                if (vp != null) vp.setStyle("-fx-background-color: #1e1e2e;");
            }
        });
        VBox.setVgrow(scroll, Priority.ALWAYS);
        panel.getChildren().add(scroll);

        deleteLeftButton = new Button("🗑 Delete");
        deleteLeftButton.setStyle("-fx-padding: 7 12; -fx-font-size: 11; -fx-text-fill: #f38ba8; -fx-background-color: transparent; -fx-border-color: #f38ba8; -fx-border-width: 1;");
        deleteLeftButton.setOnAction(e -> deleteCurrentNote());
        deleteLeftButton.setDisable(true);
        panel.getChildren().add(deleteLeftButton);

        return panel;
    }

    // ── Right panel ───────────────────────────────────────────────

    private VBox buildRightPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #1e1e2e;");

        // Title row
        HBox titleBox = new HBox(10);
        titleField = new TextField();
        titleField.setStyle(
            "-fx-control-inner-background: #1e1e2e;" +
            "-fx-text-fill: #cba6f7;" +
            "-fx-font-size: 18;" +
            "-fx-font-weight: bold;" +
            "-fx-border-color: transparent transparent #313244 transparent;" +
            "-fx-border-width: 0 0 1 0;" +
            "-fx-padding: 4 0 4 0;");
        titleField.setPromptText("Note title...");
        titleField.textProperty().addListener((obs, o, n) -> {
            if (currentNote != null) currentNote.setTitle(n);
        });

        updatedLabel = new Label("");
        updatedLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #6c7086;");

        HBox.setHgrow(titleField, Priority.ALWAYS);
        titleBox.getChildren().addAll(titleField, updatedLabel);
        panel.getChildren().add(titleBox);

        // Single TextArea — always visible, always editable
        contentArea = new TextArea();
        contentArea.setStyle(
            "-fx-control-inner-background: #1e1e2e;" +
            "-fx-text-fill: #cdd6f4;" +
            "-fx-font-family: 'JetBrains Mono', 'Courier New', monospace;" +
            "-fx-font-size: 14;" +
            "-fx-border-color: transparent;" +
            "-fx-border-width: 0;" +
            "-fx-padding: 10;" +
            "-fx-background-radius: 0;");
        contentArea.setWrapText(true);
        contentArea.setPromptText("Start writing...");
        contentArea.textProperty().addListener((obs, o, n) -> {
            if (currentNote != null) currentNote.setContent(n);
        });
        contentArea.setOnKeyPressed(e -> {
            if (e.isControlDown() && e.getCode() == KeyCode.S) {
                handleSave(); e.consume();
            } else if (e.isControlDown() && e.getCode() == KeyCode.X) {
                handleSaveTxt(); e.consume();
            } else if (e.isControlDown() && e.getCode() == KeyCode.N) {
                createNewNote(); e.consume();
            } else if (e.isControlDown() && e.getCode() == KeyCode.DELETE) {
                deleteCurrentNote(); e.consume();
            }
        });

        // contentSlot — single-child StackPane, swapped between TextArea and rendered view
        contentSlot = new StackPane();
        contentSlot.setStyle("-fx-background-color: #1e1e2e;");
        VBox.setVgrow(contentSlot, Priority.ALWAYS);
        // TextArea is built but not added yet — added when entering edit mode
        contentSlot.getChildren().add(contentArea);   // default: edit mode for new notes

        panel.getChildren().add(contentSlot);

        // Bottom bar — just saved feedback
        HBox bar = new HBox();
        bar.setPadding(new Insets(4, 0, 0, 0));
        savedLabel = new Label();
        savedLabel.setStyle("-fx-text-fill: #a6e3a1; -fx-font-size: 10;");
        savedLabel.setVisible(false);
        bar.getChildren().add(savedLabel);
        panel.getChildren().add(bar);

        return panel;
    }

    // ── Note list ─────────────────────────────────────────────────

    private void refreshNoteList() {
        noteListVBox.getChildren().clear();
        String q = searchField.getText().toLowerCase();
        notes.stream()
            .filter(n -> n.getTitle().toLowerCase().contains(q) ||
                         (n.getContent() != null && n.getContent().toLowerCase().contains(q)))
            .forEach(n -> noteListVBox.getChildren().add(createNoteCard(n)));
    }

    private VBox createNoteCard(Note note) {
        VBox card = new VBox(3);
        card.setPadding(new Insets(9, 12, 9, 12));
        card.setMaxWidth(Double.MAX_VALUE);

        boolean selected = currentNote != null && currentNote.getId().equals(note.getId());
        applyCardStyle(card, selected);

        String displayTitle = (note.getTitle() != null && !note.getTitle().isEmpty()) ? note.getTitle() : "Untitled";
        Label titleLbl = new Label(displayTitle);
        titleLbl.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #cdd6f4;");
        titleLbl.setWrapText(true);

        Label dateLbl = new Label(note.getUpdatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        dateLbl.setStyle("-fx-font-size: 10; -fx-text-fill: #6c7086;");

        String raw = note.getContent() != null ? note.getContent() : "";
        // Strip markdown symbols for preview
        String preview = raw.replaceAll("^#+\\s*", "").replaceAll("\\*\\*(.+?)\\*\\*", "$1");
        if (preview.length() > 55) preview = preview.substring(0, 55) + "…";
        Label previewLbl = new Label(preview);
        previewLbl.setStyle("-fx-font-size: 10; -fx-text-fill: #585b70;");
        previewLbl.setWrapText(true);

        card.getChildren().addAll(titleLbl, dateLbl, previewLbl);

        card.setOnMouseClicked(e -> selectNote(note));
        card.setOnMouseEntered(e -> {
            if (currentNote == null || !currentNote.getId().equals(note.getId()))
                card.setStyle(card.getStyle() + "-fx-background-color: #2a2a3e;");
        });
        card.setOnMouseExited(e ->
            applyCardStyle(card, currentNote != null && currentNote.getId().equals(note.getId())));

        card.setOnContextMenuRequested(e -> {
            ContextMenu menu = new ContextMenu();
            MenuItem dup = new MenuItem("Duplicate");
            dup.setOnAction(ev -> duplicateNote(note));
            MenuItem del = new MenuItem("Delete");
            del.setOnAction(ev -> deleteNote(note));
            menu.getItems().addAll(dup, del);
            menu.show(card, e.getScreenX(), e.getScreenY());
        });

        return card;
    }

    private void applyCardStyle(VBox card, boolean selected) {
        card.setStyle(
            "-fx-background-color: " + (selected ? "#313244" : "#1e1e2e") + ";" +
            "-fx-border-color: " + (selected ? "#cba6f7" : "transparent") + ";" +
            "-fx-border-width: 0 0 0 3;" +
            "-fx-cursor: hand;");
    }

    // ── Select / clear ────────────────────────────────────────────

    private void selectNote(Note note) {
        currentNote = note;
        titleField.setText(note.getTitle() != null ? note.getTitle() : "");
        contentArea.setText(note.getContent() != null ? note.getContent() : "");
        updatedLabel.setText("Saved " + note.getUpdatedAt().format(DateTimeFormatter.ofPattern("MMM dd HH:mm")));
        deleteLeftButton.setDisable(false);
        refreshNoteList();
        showReadMode();   // open existing notes in read mode
    }

    private void clearEditor() {
        currentNote = null;
        titleField.setText("");
        contentArea.setText("");
        updatedLabel.setText("");
        deleteLeftButton.setDisable(true);
    }

    // ── Save ──────────────────────────────────────────────────────

    private void handleSave() {
        if (currentNote == null) return;
        currentNote.setTitle(titleField.getText());
        currentNote.setContent(contentArea.getText());
        currentNote.setUpdatedAt(LocalDateTime.now());
        dataService.saveData();
        saveNoteToTxtFile(currentNote);
        updatedLabel.setText("Saved " + currentNote.getUpdatedAt().format(DateTimeFormatter.ofPattern("MMM dd HH:mm")));
        refreshNoteList();
        showReadMode();   // go to read mode after save
        flash("Saved ✓");
    }

    private void handleSaveTxt() {
        if (currentNote == null) return;
        currentNote.setTitle(titleField.getText());
        currentNote.setContent(contentArea.getText());
        currentNote.setUpdatedAt(LocalDateTime.now());
        saveNoteToTxtFile(currentNote);
        flash("Saved .txt ✓");
    }

    // ── CRUD ──────────────────────────────────────────────────────

    private void createNewNote() {
        Note note = new Note();
        note.setId(UUID.randomUUID().toString());
        note.setTitle("New Note");
        note.setContent("");
        note.setCreatedAt(LocalDateTime.now());
        note.setUpdatedAt(LocalDateTime.now());
        notes.add(0, note);
        dataService.getAppData().getNotes().add(0, note);
        dataService.saveData();
        currentNote = note;
        titleField.setText(note.getTitle());
        contentArea.setText("");
        updatedLabel.setText("");
        deleteLeftButton.setDisable(false);
        refreshNoteList();
        showEditMode();   // new notes open in edit mode
        titleField.requestFocus();
        titleField.selectAll();
    }

    private void deleteCurrentNote() {
        if (currentNote == null) return;
        deleteNote(currentNote);
    }

    private void deleteNote(Note note) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Note");
        alert.setHeaderText("Delete \"" + note.getTitle() + "\"?");
        alert.setContentText("This cannot be undone.");
        alert.getDialogPane().setStyle("-fx-background-color: #1e1e2e; -fx-text-fill: #cdd6f4;");
        alert.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                notes.remove(note);
                dataService.getAppData().getNotes().remove(note);
                dataService.saveData();
                deleteNoteFile(note.getId());
                if (currentNote != null && currentNote.getId().equals(note.getId())) {
                    if (!notes.isEmpty()) selectNote(notes.get(0));
                    else clearEditor();
                }
                refreshNoteList();
            }
        });
    }

    private void duplicateNote(Note note) {
        Note copy = new Note();
        copy.setId(UUID.randomUUID().toString());
        copy.setTitle("Copy of " + note.getTitle());
        copy.setContent(note.getContent());
        copy.setCreatedAt(LocalDateTime.now());
        copy.setUpdatedAt(LocalDateTime.now());
        notes.add(0, copy);
        dataService.getAppData().getNotes().add(0, copy);
        dataService.saveData();
        selectNote(copy);
    }

    // ── Read / edit mode ──────────────────────────────────────────

    private void showReadMode() {
        if (currentNote == null) return;
        isReadMode = true;

        // Build rendered content
        VBox rendered = new VBox(6);
        rendered.setStyle("-fx-background-color: #1e1e2e; -fx-padding: 14;");
        rendered.setFillWidth(true);
        buildRenderedContent(rendered, currentNote.getContent());

        renderedPane = new ScrollPane(rendered);
        renderedPane.setFitToWidth(true);
        renderedPane.setStyle("-fx-background: #1e1e2e; -fx-background-color: #1e1e2e;");
        renderedPane.skinProperty().addListener((obs, o, n) -> {
            if (n != null) {
                javafx.scene.Node vp = renderedPane.lookup(".viewport");
                if (vp != null) vp.setStyle("-fx-background-color: #1e1e2e;");
            }
        });
        StackPane.setAlignment(renderedPane, javafx.geometry.Pos.TOP_LEFT);

        // Double-click → edit mode
        rendered.setOnMouseClicked(e -> { if (e.getClickCount() == 2) showEditMode(); });
        renderedPane.setOnMouseClicked(e -> { if (e.getClickCount() == 2) showEditMode(); });

        contentSlot.getChildren().setAll(renderedPane);

        renderedPane.applyCss();
        renderedPane.layout();
        javafx.scene.Node vp = renderedPane.lookup(".viewport");
        if (vp != null) vp.setStyle("-fx-background-color: #1e1e2e;");
    }

    private void showEditMode() {
        isReadMode = false;
        renderedPane = null;
        contentSlot.getChildren().setAll(contentArea);
        contentArea.requestFocus();
        contentArea.positionCaret(contentArea.getText().length());
    }

    private void buildRenderedContent(VBox container, String text) {
        container.getChildren().clear();
        if (text == null || text.isEmpty()) {
            Label empty = new Label("Double-click to edit");
            empty.setStyle("-fx-text-fill: #45475a; -fx-font-size: 13;");
            container.getChildren().add(empty);
            return;
        }
        for (String line : text.split("\n", -1)) {
            container.getChildren().add(parseLine(line));
        }
    }

    private javafx.scene.Node parseLine(String line) {
        if (line == null || line.isEmpty()) {
            Region r = new Region(); r.setPrefHeight(6); return r;
        }
        if (line.startsWith("###### ")) return mkLabel(line.substring(7), "#f38ba8", 13, true);
        if (line.startsWith("##### "))  return mkLabel(line.substring(6), "#fab387", 14, true);
        if (line.startsWith("#### "))   return mkLabel(line.substring(5), "#a6e3a1", 16, true);
        if (line.startsWith("### "))    return mkLabel(line.substring(4), "#94e2d5", 18, true);
        if (line.startsWith("## "))     return mkLabel(line.substring(3), "#89b4fa", 22, true);
        if (line.startsWith("# "))      return mkLabel(line.substring(2), "#cba6f7", 28, true);
        if (line.startsWith("- ") || line.startsWith("* "))
            return mkLabel("•  " + line.substring(2), "#cdd6f4", 14, false);
        if (line.startsWith("**") && line.endsWith("**") && line.length() > 4)
            return mkLabel(line.substring(2, line.length() - 2), "#f9e2af", 14, true);
        if (line.equals("---")) {
            Region hr = new Region();
            hr.setPrefHeight(1); hr.setMaxWidth(Double.MAX_VALUE);
            hr.setStyle("-fx-background-color: #45475a;");
            return hr;
        }
        return mkLabel(line, "#cdd6f4", 14, false);
    }

    private Label mkLabel(String text, String color, double size, boolean bold) {
        Label lbl = new Label(text);
        lbl.setMaxWidth(Double.MAX_VALUE);
        lbl.setWrapText(true);
        lbl.setStyle(
            "-fx-text-fill: " + color + ";" +
            "-fx-font-size: " + size + "px;" +
            "-fx-font-weight: " + (bold ? "bold" : "normal") + ";" +
            "-fx-font-family: 'JetBrains Mono', 'Courier New', monospace;");
        return lbl;
    }

    // ── File persistence ──────────────────────────────────────────

    private void saveNoteToTxtFile(Note note) {
        try {
            Path dir = Paths.get(System.getProperty("user.home"), ".local/share/progress-tracker", "notes");
            Files.createDirectories(dir);
            String sep = "─".repeat(40);
            String out = "TITLE:   " + note.getTitle() + "\n" +
                "CREATED: " + note.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "\n" +
                "UPDATED: " + note.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "\n" +
                sep + "\n" + (note.getContent() != null ? note.getContent() : "");
            Files.writeString(dir.resolve(note.getId() + ".txt"), out,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) { System.err.println("txt save failed: " + e.getMessage()); }
    }

    private void deleteNoteFile(String id) {
        try {
            Files.deleteIfExists(Paths.get(System.getProperty("user.home"),
                ".local/share/progress-tracker", "notes", id + ".txt"));
        } catch (IOException e) { System.err.println("txt delete failed: " + e.getMessage()); }
    }

    private void syncFromTxtFiles() {
        try {
            Path dir = Paths.get(System.getProperty("user.home"), ".local/share/progress-tracker", "notes");
            if (!Files.exists(dir)) return;
            Set<String> knownIds = new HashSet<>();
            for (Note n : dataService.getAppData().getNotes()) knownIds.add(n.getId());
            Files.list(dir)
                .filter(p -> p.toString().endsWith(".txt"))
                .forEach(p -> {
                    String id = p.getFileName().toString().replace(".txt", "");
                    if (knownIds.contains(id)) return;
                    try {
                        Note note = parseTxtFile(id, Files.readString(p));
                        if (note != null) { dataService.getAppData().getNotes().add(note); knownIds.add(id); }
                    } catch (IOException ex) { System.err.println("read failed: " + p); }
                });
            dataService.saveData();
        } catch (IOException e) { System.err.println("syncFromTxtFiles failed: " + e.getMessage()); }
    }

    private Note parseTxtFile(String id, String raw) {
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            String[] lines = raw.split("\n", -1);
            String title = "Untitled";
            LocalDateTime created = LocalDateTime.now(), updated = LocalDateTime.now();
            int contentStart = 0;
            for (int i = 0; i < lines.length; i++) {
                String l = lines[i];
                if (l.startsWith("TITLE:"))        title = l.substring("TITLE:".length()).trim();
                else if (l.startsWith("CREATED:")) { try { created = LocalDateTime.parse(l.substring("CREATED:".length()).trim(), fmt); } catch (Exception ignored) {} }
                else if (l.startsWith("UPDATED:")) { try { updated = LocalDateTime.parse(l.substring("UPDATED:".length()).trim(), fmt); } catch (Exception ignored) {} }
                else if (l.startsWith("─") || l.startsWith("-")) { contentStart = i + 1; break; }
            }
            String content = contentStart > 0 && contentStart < lines.length
                ? String.join("\n", Arrays.copyOfRange(lines, contentStart, lines.length)) : "";
            Note note = new Note();
            note.setId(id); note.setTitle(title); note.setContent(content);
            note.setCreatedAt(created); note.setUpdatedAt(updated);
            return note;
        } catch (Exception e) { return null; }
    }

    // ── UI helpers ────────────────────────────────────────────────

    private void flash(String msg) {
        savedLabel.setText(msg);
        savedLabel.setVisible(true);
        FadeTransition ft = new FadeTransition(Duration.millis(1500), savedLabel);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setDelay(Duration.millis(600));
        ft.setOnFinished(e -> savedLabel.setVisible(false));
        ft.play();
    }
}
