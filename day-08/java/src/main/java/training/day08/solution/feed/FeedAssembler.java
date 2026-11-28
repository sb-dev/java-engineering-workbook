package training.day08.solution.feed;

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
    private static final Comparator<Post> NEWEST = Comparator
            .comparing(Post::createdAt).thenComparingLong(Post::postId).reversed();

    public static Page getPage(List<Post> posts, Set<String> followedAuthors, Cursor before, int limit) {
        validate(posts, followedAuthors, limit);
        List<Post> eligible = posts.stream().filter(p -> followedAuthors.contains(p.authorId()))
                .filter(p -> before == null || p.createdAt().isBefore(before.createdAt())
                        || p.createdAt().equals(before.createdAt()) && p.postId() < before.postId())
                .sorted(NEWEST).toList();
        int size = Math.min(limit, eligible.size());
        List<Post> items = eligible.subList(0, size);
        Cursor next = size < eligible.size()
                ? new Cursor(items.getLast().createdAt(), items.getLast().postId()) : null;
        return new Page(items, next);
    }

    public static RankedPage rankFirstPage(List<Post> posts, Set<String> followedAuthors,
                                          int limit, ToDoubleFunction<Post> scorer) {
        validate(posts, followedAuthors, limit);
        Objects.requireNonNull(scorer, "scorer");
        List<Post> eligible = posts.stream().filter(p -> followedAuthors.contains(p.authorId()))
                .sorted(NEWEST).toList();
        Map<Long, Double> scores = new HashMap<>();
        try {
            for (Post post : eligible) {
                double score = scorer.applyAsDouble(post);
                if (!Double.isFinite(score)) throw new IllegalStateException("non-finite ranking score");
                scores.put(post.postId(), score == 0.0 ? 0.0 : score);
            }
        } catch (RuntimeException unavailable) {
            return new RankedPage(eligible.subList(0, Math.min(limit, eligible.size())), true);
        }
        List<Post> ranked = eligible.stream()
                .sorted(Comparator.<Post>comparingDouble(p -> scores.get(p.postId())).reversed().thenComparing(NEWEST))
                .limit(limit).toList();
        return new RankedPage(ranked, false);
    }

    private static void validate(List<Post> posts, Set<String> followedAuthors, int limit) {
        Objects.requireNonNull(posts, "posts"); Objects.requireNonNull(followedAuthors, "followedAuthors");
        if (limit < 1 || limit > 100) throw new IllegalArgumentException("limit must be 1..100");
        followedAuthors.forEach(author -> requireText(author, "author"));
        Set<Long> ids = new HashSet<>();
        for (Post post : posts) {
            Objects.requireNonNull(post, "post");
            if (!ids.add(post.postId())) throw new IllegalArgumentException("duplicate postId");
        }
    }
}
