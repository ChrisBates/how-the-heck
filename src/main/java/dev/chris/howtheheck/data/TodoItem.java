package dev.chris.howtheheck.data;

import java.util.UUID;

public class TodoItem {
    private String id;
    private String text;
    private boolean completed;

    public TodoItem() {
        this.id = UUID.randomUUID().toString().substring(0, 8);
    }

    public TodoItem(String text) {
        this();
        this.text = text;
        this.completed = false;
    }

    public String getId() { return id; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public void toggle() {
        this.completed = !this.completed;
    }
}
