package com.example.todo;

import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TodoController {

    private static final Set<String> FILTERS = Set.of("all", "active", "completed", "overdue");

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping("/")
    public String index(@RequestParam(defaultValue = "all") String filter, Model model) {
        String activeFilter = FILTERS.contains(filter) ? filter : "all";
        model.addAttribute("todos", todoService.findByFilter(activeFilter));
        model.addAttribute("todoForm", new TodoForm());
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("activeFilter", activeFilter);
        model.addAttribute("totalCount", todoService.countAll());
        model.addAttribute("remainingCount", todoService.countRemaining());
        model.addAttribute("completedCount", todoService.countCompleted());
        model.addAttribute("overdueCount", todoService.countOverdue());
        return "index";
    }

    @PostMapping("/todos")
    public String add(
            @Validated @ModelAttribute("todoForm") TodoForm todoForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please enter a todo between 1 and 90 characters.");
            return "redirect:/";
        }

        todoService.add(todoForm.getTitle(), todoForm.getPriority(), todoForm.getDueDate());
        return "redirect:/";
    }

    @PostMapping("/todos/{id}/toggle")
    public String toggle(@PathVariable long id) {
        todoService.toggle(id);
        return "redirect:/";
    }

    @PostMapping("/todos/{id}/delete")
    public String delete(@PathVariable long id) {
        todoService.delete(id);
        return "redirect:/";
    }

    @PostMapping("/todos/completed")
    public String clearCompleted() {
        todoService.clearCompleted();
        return "redirect:/";
    }

    public static class TodoForm {

        @NotBlank
        @Size(max = 90)
        private String title;

        private Priority priority = Priority.MEDIUM;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate dueDate;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public Priority getPriority() {
            return priority;
        }

        public void setPriority(Priority priority) {
            this.priority = priority;
        }

        public LocalDate getDueDate() {
            return dueDate;
        }

        public void setDueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
        }
    }
}
