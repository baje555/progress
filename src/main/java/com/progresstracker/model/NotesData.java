package com.progresstracker.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

public class NotesData {
    @JsonProperty("notes")
    private List<Note> notes;

    public NotesData() {
        this.notes = new ArrayList<>();
    }

    public List<Note> getNotes() {
        return notes;
    }

    public void setNotes(List<Note> notes) {
        this.notes = notes;
    }

    public void addNote(Note note) {
        this.notes.add(0, note);
    }

    public void removeNote(String noteId) {
        this.notes.removeIf(n -> n.getId().equals(noteId));
    }

    public Note getNoteById(String id) {
        return this.notes.stream()
                .filter(n -> n.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public void updateNote(Note note) {
        Note existing = getNoteById(note.getId());
        if (existing != null) {
            existing.setTitle(note.getTitle());
            existing.setContent(note.getContent());
            existing.setUpdatedAt(note.getUpdatedAt());
        }
    }
}
