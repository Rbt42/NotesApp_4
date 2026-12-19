package com.example.notesapp4;

public class Note {
    long id;
    String title, content, category;
    long created;

    public Note(long id, String title, String content, String category, long created) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.category = category;
        this.created = created;
    }
}