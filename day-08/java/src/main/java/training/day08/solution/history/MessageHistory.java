package training.day08.solution.history;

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
    private static final Comparator<Message> NEWEST = Comparator
            .comparing(Message::sentAt).thenComparing(Message::messageId).reversed();

    public static Page getPage(List<Message> messages, String channelId, Cursor before, int limit) {
        Objects.requireNonNull(messages, "messages"); requireText(channelId, "channelId");
        if (limit < 1 || limit > 100) throw new IllegalArgumentException("limit must be 1..100");
        Set<String> ids = new HashSet<>();
        List<Message> eligible = new ArrayList<>();
        for (Message message : messages) {
            Objects.requireNonNull(message, "message");
            if (!ids.add(message.messageId())) throw new IllegalArgumentException("duplicate messageId");
            if (message.channelId().equals(channelId) && isBefore(message, before)) eligible.add(message);
        }
        eligible.sort(NEWEST);
        int count = Math.min(limit, eligible.size());
        List<Message> items = List.copyOf(eligible.subList(0, count));
        Cursor next = null;
        if (count < eligible.size()) {
            Message last = items.getLast();
            next = new Cursor(last.sentAt(), last.messageId());
        }
        return new Page(items, next);
    }

    private static boolean isBefore(Message message, Cursor cursor) {
        if (cursor == null) return true;
        int time = message.sentAt().compareTo(cursor.sentAt());
        return time < 0 || time == 0 && message.messageId().compareTo(cursor.messageId()) < 0;
    }
}
