package learning.tasks;

import java.util.List;
import org.springframework.stereotype.Service;
import learning.tasks.TaskDtos.CreateTask;
import learning.tasks.TaskDtos.UpdateTask;
import learning.tasks.TaskDtos.TaskResponse;

/**
 * Implement the use cases in milestone order. The repository and controller are
 * supplied so you can focus on the service first. See LEARNING.md and API.md.
 */
@Service
public class TaskService {
    private final TaskRepository repository;

    // Constructor injection: Spring provides the existing repository bean.
    public TaskService(TaskRepository repository) { this.repository = repository; }

    /** TODO milestone 2: normalize input, create and map response. */
    public TaskResponse create(CreateTask request) {
        throw new UnsupportedOperationException("TODO: create task");
    }

    /** TODO milestone 2: return DTOs for matching tasks (null = all). */
    public List<TaskResponse> list(TaskStatus status) {
        throw new UnsupportedOperationException("TODO: list tasks");
    }

    /** TODO milestone 2: return requested DTO or throw ApiException.notFound. */
    public TaskResponse get(long id) {
        throw new UnsupportedOperationException("TODO: get task");
    }

    /** TODO milestone 3: replace fields while retaining ID, reject missing ID. */
    public TaskResponse update(long id, UpdateTask request) {
        throw new UnsupportedOperationException("TODO: update task");
    }

    /** TODO milestone 3: delete and reject an unknown ID. */
    public void delete(long id) {
        throw new UnsupportedOperationException("TODO: delete task");
    }

    // Helper: normalize nullable optional description consistently.
    private String normalize(String text) { return text == null ? "" : text.strip(); }
}
