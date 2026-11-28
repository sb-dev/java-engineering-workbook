package training.day08.exercise.feed;

import java.time.Instant;
import java.util.*;
import java.util.function.ToDoubleFunction;

public final class FeedAssembler {
    private FeedAssembler() {}

    public record Post(long postId, String authorId, Instant createdAt, String text) {
        public Post {
            if (postId <= 0) throw new IllegalArgumentException("postId must be positive");
            requireText(authorId, "authorId");
            Objects.requireNonNull(createdAt, "createdAt"); Objects.requireNonNull(text, "text");
        }
    }
    public record Cursor(Instant createdAt, long postId) {
        public Cursor {
            Objects.requireNonNull(createdAt, "createdAt");
            if (postId <= 0) throw new IllegalArgumentException("postId must be positive");
        }
    }
    public record Page(List<Post> items, Cursor nextCursor) {
        public Page { items = List.copyOf(items); }
    }
    public record RankedPage(List<Post> items, boolean usedFallback) {
        public RankedPage { items = List.copyOf(items); }
    }
    private static void requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) throw new IllegalArgumentException(name + " is blank");
    }
    public static Page getPage(List<Post> posts, Set<String> followedAuthors, Cursor before, int limit) {
        throw new UnsupportedOperationException("TODO B09");
    }
    public static RankedPage rankFirstPage(List<Post> posts, Set<String> followedAuthors,
                                          int limit, ToDoubleFunction<Post> scorer) {
        throw new UnsupportedOperationException("TODO B09");
    }
}
