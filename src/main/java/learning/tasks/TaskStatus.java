package learning.tasks;

/**
 * An enum constrains valid task states. JSON uses the enum name exactly.
 * A new task always starts at TODO; PUT can change its state.
 */
public enum TaskStatus { TODO, IN_PROGRESS, DONE }
