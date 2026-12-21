package learning.tasks;

import java.util.List;
import org.springframework.stereotype.Service;
import learning.tasks.TaskDtos.CreateTask;
import learning.tasks.TaskDtos.UpdateTask;
import learning.tasks.TaskDtos.TaskResponse;

/**
 * The service implements use cases and translates missing records into business
 * errors. It does not know about JSON, HTTP request paths or the web server.
 *
 * @Service registers a Spring-managed bean. Constructor injection supplies its
 * dependency; using a constructor makes the class easy to instantiate in tests.
 */
@Service
public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    /** Normalize user text, create a TODO task and convert it to a response DTO. */
    public TaskResponse create(CreateTask request) {
        Task task = repository.create(request.title().strip(), normalize(request.description()));
        return TaskResponse.from(task);
    }

    /** Retrieve ordered tasks, optionally filtering by a requested status. */
    public List<TaskResponse> list(TaskStatus status) {
        // map converts each domain value to the public response representation.
        return repository.findAll(status).stream().map(TaskResponse::from).toList();
    }

    /** orElseThrow creates a 404 business error rather than returning null. */
    public TaskResponse get(long id) {
        return TaskResponse.from(repository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Task not found.")));
    }

    /** Replace editable fields; the repository atomically preserves the ID. */
    public TaskResponse update(long id, UpdateTask request) {
        return TaskResponse.from(repository.replace(id, request.title().strip(),
                        normalize(request.description()), request.status())
                .orElseThrow(() -> ApiException.notFound("Task not found.")));
    }

    /** Delete or return a meaningful 404 if the ID never existed or was deleted. */
    public void delete(long id) {
        if (!repository.delete(id)) throw ApiException.notFound("Task not found.");
    }

    /** This API consistently represents a missing description as an empty string. */
    private String normalize(String text) {
        return text == null ? "" : text.strip();
    }
}
