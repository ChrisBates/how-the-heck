package dev.chris.howtheheck.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Project {
    private String id;
    private String name;
    private String description;
    private final List<TodoItem> todos = new ArrayList<>();
    private long createdAt;

    public Project() {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.createdAt = System.currentTimeMillis();
    }

    public Project(String name, String description) {
        this();
        this.name = name;
        this.description = description;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public long getCreatedAt() { return createdAt; }
    public List<TodoItem> getTodos() { return Collections.unmodifiableList(todos); }

    public TodoItem addTodo(String text) {
        TodoItem item = new TodoItem(text);
        todos.add(item);
        return item;
    }

    public void removeTodo(String todoId) {
        todos.removeIf(t -> t.getId().equals(todoId));
    }

    public TodoItem findTodo(String todoId) {
        return todos.stream()
                .filter(t -> t.getId().equals(todoId))
                .findFirst()
                .orElse(null);
    }
}
