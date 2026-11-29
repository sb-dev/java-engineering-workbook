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
    // Implement the contract in exercises/m2-message-history.md. Write tests in the exercise package.
    public static Page getPage(List<Message> messages, String channelId, Cursor before, int limit) {
        throw new UnsupportedOperationException("TODO M2");
    }

    public static void main(String[] args) {
        if (args.length != 1 || !args[0].equals("--check")) {
            System.out.println("Starter compiled. Implement getPage, then run: java browser/Solution.java --check");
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
