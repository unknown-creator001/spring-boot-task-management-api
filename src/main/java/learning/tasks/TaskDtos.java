package learning.tasks;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO = Data Transfer Object. Request shapes describe what a client may submit;
 * response shapes describe what the server returns. No client-provided ID.
 */
public final class TaskDtos {
    private TaskDtos() {}

    /** @NotBlank rejects null, empty and whitespace-only titles. */
    public record CreateTask(
            @NotBlank @Size(max = 120) String title,
            @Size(max = 500) String description) {}

    /** PUT requires a title and a status; description may be absent or null. */
    public record UpdateTask(
            @NotBlank @Size(max = 120) String title,
            @Size(max = 500) String description,
            @NotNull TaskStatus status) {}

    /** Explicit public response shape, independent of internal storage. */
    public record TaskResponse(long id, String title, String description, TaskStatus status) {
        public static TaskResponse from(Task task) {
            return new TaskResponse(task.id(), task.title(), task.description(), task.status());
        }
    }
}
