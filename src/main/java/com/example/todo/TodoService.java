package com.example.todo;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TodoService {

    private final AtomicLong nextId = new AtomicLong(1);
    private final ConcurrentMap<Long, Todo> todos = new ConcurrentHashMap<>();

    public List<Todo> findAll() {
        return todos.values()
                .stream()
                .sorted(Comparator
                        .comparing(Todo::isCompleted)
                        .thenComparing(todo -> Optional.ofNullable(todo.getDueDate()).orElse(LocalDate.MAX))
                        .thenComparing(Todo::getPriority, Comparator.reverseOrder())
                        .thenComparingLong(Todo::getId))
                .toList();
    }

    public List<Todo> findByFilter(String filter) {
        return findAll().stream()
                .filter(todo -> switch (filter) {
                    case "active" -> !todo.isCompleted();
                    case "completed" -> todo.isCompleted();
                    case "overdue" -> todo.isOverdue();
                    default -> true;
                })
                .toList();
    }

    public Todo add(String title, Priority priority, LocalDate dueDate) {
        String cleanTitle = Optional.ofNullable(title)
                .map(String::trim)
                .filter(StringUtils::hasText)
                .orElseThrow(() -> new IllegalArgumentException("Todo title is required"));

        Todo todo = new Todo(nextId.getAndIncrement(), cleanTitle, Optional.ofNullable(priority).orElse(Priority.MEDIUM), dueDate);
        todos.put(todo.getId(), todo);
        return todo;
    }

    public void toggle(long id) {
        Todo todo = todos.get(id);
        if (todo != null) {
            todo.toggleCompleted();
        }
    }

    public void delete(long id) {
        todos.remove(id);
    }

    public void clearCompleted() {
        todos.values().removeIf(Todo::isCompleted);
    }

    public long countAll() {
        return todos.size();
    }

    public long countRemaining() {
        return todos.values().stream().filter(todo -> !todo.isCompleted()).count();
    }

    public long countCompleted() {
        return todos.values().stream().filter(Todo::isCompleted).count();
    }

    public long countOverdue() {
        return todos.values().stream().filter(Todo::isOverdue).count();
    }
}
