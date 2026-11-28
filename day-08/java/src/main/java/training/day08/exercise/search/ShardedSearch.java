package training.day08.exercise.search;

import java.util.*;

public final class ShardedSearch {
    private ShardedSearch() {}

    public record Hit(String id, long score) {
        public Hit {
            Objects.requireNonNull(id, "id");
            if (id.isBlank()) throw new IllegalArgumentException("id is blank");
        }
    }
    public record Shard(String shardId, List<Hit> hits, boolean available) {
        public Shard {
            Objects.requireNonNull(shardId, "shardId");
            if (shardId.isBlank()) throw new IllegalArgumentException("shardId is blank");
            hits = List.copyOf(hits);
            if (!available && !hits.isEmpty()) throw new IllegalArgumentException("unavailable shard has hits");
        }
    }
    public record Result(List<Hit> hits, boolean complete, Set<String> unavailableShardIds) {
        public Result {
            hits = List.copyOf(hits);
            unavailableShardIds = Collections.unmodifiableSet(new TreeSet<>(unavailableShardIds));
        }
    }
    public static Result topK(List<Shard> shards, int k) {
        throw new UnsupportedOperationException("TODO B16");
    }
}
