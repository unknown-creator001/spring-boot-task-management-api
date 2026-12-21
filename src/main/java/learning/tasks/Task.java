package learning.tasks;

/**
 * Immutable domain model. Unlike a request DTO, this represents a saved task
 * with an ID and status. Updates construct a replacement instead of mutating it.
 */
public record Task(long id, String title, String description, TaskStatus status) {
    /** Keep the identifier stable while replacing the editable fields. */
    public Task updated(String title, String description, TaskStatus status) {
        return new Task(id, title, description, status);
    }
}
