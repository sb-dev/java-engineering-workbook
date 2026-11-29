import java.time.Instant;
import java.util.*;

public final class Solution {
    private Solution() {}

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

    public static void main(String[] args) {
        if (args.length != 1 || !args[0].equals("--check")) {
            System.out.println("Reference compiled. Run: java browser/solution/Solution.java --check");
            return;
        }
        Instant t = Instant.parse("2026-01-01T00:00:00Z");
        List<Message> messages = List.of(new Message("a","c",t,"a"),new Message("b","c",t,"b"),
                new Message("z","other",t.plusSeconds(1),"z"));
        Page first = getPage(messages,"c",null,1);
        if (!first.items().equals(List.of(messages.get(1)))) throw new AssertionError("first page");
        if (!new Cursor(t,"b").equals(first.nextCursor())) throw new AssertionError("cursor");
        Page last = getPage(messages,"c",first.nextCursor(),1);
        if (!last.items().equals(List.of(messages.get(0))) || last.nextCursor()!=null)
            throw new AssertionError("last page");
        System.out.println("3 example checks passed. Add your own cases from exercises/m2-message-history.md.");
    }
}
