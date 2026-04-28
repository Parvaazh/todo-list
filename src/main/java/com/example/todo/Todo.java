package com.example.todo;

import java.time.LocalDate;

public class Todo {

    private final long id;
    private final String title;
    private final Priority priority;
    private final LocalDate dueDate;
    private boolean completed;

    public Todo(long id, String title, Priority priority, LocalDate dueDate) {
        this.id = id;
        this.title = title;
        this.priority = priority;
        this.dueDate = dueDate;
        this.completed = false;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean isOverdue() {
        return dueDate != null && !completed && dueDate.isBefore(LocalDate.now());
    }

    public void toggleCompleted() {
        this.completed = !this.completed;
    }
}
