package com.app.todo.controller;

import com.app.todo.models.Task;
import com.app.todo.services.TaskService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
//@RequestMapping("/tasks") // This is commented out in your original, so I kept it.
public class TaskController {

    private final TaskService taskService;

    // --- METRICS ---
    // 1. Define your custom counters
    private final Counter tasksCreated;
    private final Counter tasksDeleted;
    private final Counter tasksToggled;
    // --- END METRICS ---

    // 2. Inject the MeterRegistry (to manage metrics) along with your TaskService
    public TaskController(TaskService taskService, MeterRegistry registry) {
        this.taskService = taskService;

        // --- METRICS ---
        // 3. Initialize your counters. This registers them with Prometheus.
        this.tasksCreated = Counter.builder("todo_tasks_created_total")
                .description("Total number of tasks created")
                .tag("app", "todo") // Tag for filtering in Grafana
                .register(registry);

        this.tasksDeleted = Counter.builder("todo_tasks_deleted_total")
                .description("Total number of tasks deleted")
                .tag("app", "todo")
                .register(registry);

        this.tasksToggled = Counter.builder("todo_tasks_toggled_total")
                .description("Total number of tasks toggled (completed or un-completed)")
                .tag("app", "todo")
                .register(registry);
        // --- END METRICS ---
    }

    @GetMapping
    public String getTasks(Model model){
        List<Task> tasks = taskService.getAllTasks();
        model.addAttribute("tasks",tasks);
        return "tasks"; // No counter here - this just views data.
    }

    @PostMapping
    public String createTask(@RequestParam String title){
        taskService.createTask(title);

        // --- METRICS ---
        // 4. Increment the counter when the action happens!
        this.tasksCreated.increment();
        // --- END METRICS ---

        return "redirect:/";
    }

    @GetMapping("/{id}/delete")
    public String deleteTask(@PathVariable Long id){
        // Note for SDE project: Using GET for delete/update actions is not
        // standard practice. Prefer @DeleteMapping or @PostMapping.
        // But for metrics, we can still instrument it!

        taskService.deleteTask(id);

        // --- METRICS ---
        // 4. Increment the counter
        this.tasksDeleted.increment();
        // --- END METRICS ---

        return "redirect:/";
    }

    @GetMapping("/{id}/toggle")
    public String toggleTask(@PathVariable Long id){
        taskService.toggleTask(id);

        // --- METRICS ---
        // 4. Increment the counter
        this.tasksToggled.increment();
        // --- END METRICS ---

        return "redirect:/";
    }
}
