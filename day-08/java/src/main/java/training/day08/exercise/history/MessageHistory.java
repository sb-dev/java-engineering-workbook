package training.day08.exercise.history;

import java.time.Instant;
import java.util.*;

public final class MessageHistory {
    private MessageHistory() {}

    public record Message(String messageId, String channelId, Instant sentAt, String body) {
        public Message {
            requireText(messageId, "messageId"); requireText(channelId, "channelId");
            Objects.requireNonNull(sentAt, "sentAt"); Objects.requireNonNull(body, "body");
        }
    }
    public record Cursor(Instant sentAt, String messageId) {
        public Cursor { Objects.requireNonNull(sentAt, "sentAt"); requireText(messageId, "messageId"); }
    }
    public record Page(List<Message> items, Cursor nextCursor) {
        public Page { items = List.copyOf(items); }
    }
    private static void requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) throw new IllegalArgumentException(name + " is blank");
    }
    // Implement the contract in day-08/java/exercises/m2-message-history.md. Write tests in this package.
    public static Page getPage(List<Message> messages, String channelId, Cursor before, int limit) {
        throw new UnsupportedOperationException("TODO M2");
    }
}
