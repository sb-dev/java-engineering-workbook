package training.day08.solution.search;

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
    private static final Comparator<Hit> BEST = Comparator.comparingLong(Hit::score)
            .reversed().thenComparing(Hit::id);
    private record Position(Shard shard, int offset) {
        Hit hit() { return shard.hits().get(offset); }
    }

    public static Result topK(List<Shard> shards, int k) {
        Objects.requireNonNull(shards, "shards");
        if (k < 1 || k > 100) throw new IllegalArgumentException("k must be 1..100");
        Set<String> shardIds = new HashSet<>();
        Set<String> unavailable = new TreeSet<>();
        PriorityQueue<Position> heads = new PriorityQueue<>(
                Comparator.comparing(Position::hit, BEST).thenComparing(p -> p.shard().shardId()));
        for (Shard shard : shards) {
            Objects.requireNonNull(shard, "shard");
            if (!shardIds.add(shard.shardId())) throw new IllegalArgumentException("duplicate shardId");
            for (int i = 1; i < shard.hits().size(); i++) {
                if (BEST.compare(shard.hits().get(i - 1), shard.hits().get(i)) > 0)
                    throw new IllegalArgumentException("shard hits must be sorted");
            }
            if (!shard.available()) unavailable.add(shard.shardId());
            else if (!shard.hits().isEmpty()) heads.add(new Position(shard, 0));
        }
        List<Hit> result = new ArrayList<>();
        Set<String> emitted = new HashSet<>();
        while (!heads.isEmpty() && result.size() < k) {
            Position current = heads.remove();
            if (emitted.add(current.hit().id())) result.add(current.hit());
            int next = current.offset() + 1;
            if (next < current.shard().hits().size()) heads.add(new Position(current.shard(), next));
        }
        return new Result(result, unavailable.isEmpty(), unavailable);
    }
}
