package training.day06.common;

import java.time.Instant;

/** An immutable event. The index validates non-null fields when adding it. */
public record Event(String id, Instant timestamp, String payload) {}
