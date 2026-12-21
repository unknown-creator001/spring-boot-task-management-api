package learning.tasks;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

/**
 * Data access layer. @Repository registers this class as a Spring bean.
 * Multiple HTTP requests may run concurrently, so a concurrent map and
 * AtomicLong avoid corrupting the map or assigning duplicate IDs.
 * This is still in-memory, single-process storage, not a database.
 */
@Repository
public class TaskRepository {
    private final ConcurrentHashMap<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    /** Allocate a unique ID and save an immutable record. */
    public Task create(String title, String description) {
        long id = sequence.incrementAndGet();
        Task task = new Task(id, title, description, TaskStatus.TODO);
        tasks.put(id, task);
        return task;
    }

    /** Optional expresses that the requested ID may not exist. */
    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    /** Return tasks ordered by ID. A null status means no filter. */
    public List<Task> findAll(TaskStatus status) {
        return tasks.values().stream()
                .filter(task -> status == null || task.status() == status)
                .sorted(Comparator.comparingLong(Task::id))
                .toList();
    }

    /** computeIfPresent atomically replaces one entry; missing IDs stay absent. */
    public Optional<Task> replace(long id, String title, String description, TaskStatus status) {
        return Optional.ofNullable(tasks.computeIfPresent(id,
                (key, oldTask) -> oldTask.updated(title, description, status)));
    }

    /** remove returns the previous value or null, so callers know what happened. */
    public boolean delete(long id) {
        return tasks.remove(id) != null;
    }

    // Package-private test helper: clear records without recycling IDs.
    void clear() { tasks.clear(); }
}
