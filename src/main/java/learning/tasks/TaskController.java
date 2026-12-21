package learning.tasks;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import learning.tasks.TaskDtos.CreateTask;
import learning.tasks.TaskDtos.UpdateTask;
import learning.tasks.TaskDtos.TaskResponse;

/**
 * REST controller: Spring converts JSON bodies to request records and converts
 * responses back to JSON. Keep data access and business rules in the service.
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService service;

    // Spring resolves the single constructor to inject the TaskService bean.
    public TaskController(TaskService service) { this.service = service; }

    /** POST creates a resource; 201 and Location identify the newly created task. */
    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTask request) {
        TaskResponse result = service.create(request);
        return ResponseEntity.created(URI.create("/api/tasks/" + result.id())).body(result);
    }

    /** GET is read-only. Missing query parameter becomes null (no filter). */
    @GetMapping
    public List<TaskResponse> list(@RequestParam(required = false) TaskStatus status) {
        return service.list(status);
    }

    /** @PathVariable takes the ID from /api/tasks/{id}. */
    @GetMapping("/{id}")
    public TaskResponse get(@PathVariable long id) { return service.get(id); }

    /** PUT replaces editable fields, not the resource identifier. */
    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable long id, @Valid @RequestBody UpdateTask request) {
        return service.update(id, request);
    }

    /** DELETE has no response body on success: HTTP 204 No Content. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
