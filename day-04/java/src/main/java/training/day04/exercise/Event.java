package training.day04.exercise;

/** An event ID distinguishes equal-priority items when checking sort stability. */
public record Event(String id, int priority) {
}
