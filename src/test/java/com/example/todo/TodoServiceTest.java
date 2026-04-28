package com.example.todo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class TodoServiceTest {

    private final TodoService todoService = new TodoService();

    @Test
    void addsTodoWithTrimmedTitle() {
        Todo todo = todoService.add("  Buy milk  ", Priority.HIGH, LocalDate.now().plusDays(1));

        assertThat(todo.getTitle()).isEqualTo("Buy milk");
        assertThat(todo.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(todo.getDueDate()).isEqualTo(LocalDate.now().plusDays(1));
        assertThat(todoService.findAll()).containsExactly(todo);
    }

    @Test
    void rejectsBlankTitle() {
        assertThatThrownBy(() -> todoService.add("   ", Priority.MEDIUM, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Todo title is required");
    }

    @Test
    void togglesTodoCompletion() {
        Todo todo = todoService.add("Write tests", Priority.MEDIUM, null);

        todoService.toggle(todo.getId());

        assertThat(todo.isCompleted()).isTrue();
        assertThat(todoService.countRemaining()).isZero();
    }

    @Test
    void filtersAndClearsCompletedTodos() {
        Todo active = todoService.add("Active task", Priority.LOW, null);
        Todo completed = todoService.add("Completed task", Priority.MEDIUM, null);
        Todo overdue = todoService.add("Overdue task", Priority.HIGH, LocalDate.now().minusDays(1));

        todoService.toggle(completed.getId());

        assertThat(todoService.findByFilter("active")).containsExactly(overdue, active);
        assertThat(todoService.findByFilter("completed")).containsExactly(completed);
        assertThat(todoService.findByFilter("overdue")).containsExactly(overdue);

        todoService.clearCompleted();

        assertThat(todoService.findAll()).doesNotContain(completed);
    }
}
