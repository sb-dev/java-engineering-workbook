package training.day08.solution.feed;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static training.day08.solution.feed.FeedAssembler.*;

class FeedAssemblerReferenceCheck {
    private static final Instant T = Instant.parse("2026-01-01T00:00:00Z");
    private static Post p(long id, String author, long seconds) {
        return new Post(id, author, T.plusSeconds(seconds), "post " + id);
    }
    @Test void followsOnlySelectedAuthorsAndUsesStableCursor() {
        var data = List.of(p(1,"a",1),p(2,"b",1),p(3,"x",8),p(4,"a",2));
        var page = getPage(data, Set.of("a","b"), null, 2);
        assertThat(page.items()).extracting(Post::postId).containsExactly(4L,2L);
        assertThat(getPage(data,Set.of("a","b"),page.nextCursor(),2).items())
                .extracting(Post::postId).containsExactly(1L);
    }
    @Test void ranksByScoreThenChronology() {
        var data = List.of(p(1,"a",1),p(2,"a",2),p(3,"a",3));
        var ranked = rankFirstPage(data,Set.of("a"),3,p -> p.postId()==1 ? 10 : 5);
        assertThat(ranked.items()).extracting(Post::postId).containsExactly(1L,3L,2L);
        assertThat(ranked.usedFallback()).isFalse();
    }
    @Test void rankingExceptionUsesTheWholeChronologicalFallback() {
        var data = List.of(p(1,"a",1),p(2,"a",2),p(3,"a",3));
        var ranked = rankFirstPage(data,Set.of("a"),2,p -> {
            if(p.postId()==2) throw new IllegalStateException("unavailable");
            return 50;
        });
        assertThat(ranked.items()).extracting(Post::postId).containsExactly(3L,2L);
        assertThat(ranked.usedFallback()).isTrue();
    }
    @Test void nonFiniteScoresAlsoFallBack() {
        assertThat(rankFirstPage(List.of(p(1,"a",1)),Set.of("a"),1,p -> Double.NaN).usedFallback()).isTrue();
    }
    @Test void signedZeroScoresUseChronologyAsTheirTieBreak() {
        var ranked = rankFirstPage(List.of(p(1,"a",1),p(2,"a",2)),Set.of("a"),2,
                p -> p.postId()==1 ? 0.0 : -0.0);
        assertThat(ranked.items()).extracting(Post::postId).containsExactly(2L,1L);
        assertThat(ranked.usedFallback()).isFalse();
    }
    @Test void emptyAndValidationContractsAreExplicit() {
        assertThat(getPage(List.of(p(1,"a",1)),Set.of(),null,1).items()).isEmpty();
        assertThatThrownBy(() -> getPage(List.of(),Set.of("a"),null,0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> getPage(List.of(p(1,"a",1),p(1,"b",2)),Set.of("a"),null,1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> rankFirstPage(List.of(),Set.of("a"),1,null)).isInstanceOf(NullPointerException.class);
    }
    @Test void inputAndOutputAreIsolated() {
        var data = new ArrayList<>(List.of(p(1,"a",1),p(2,"a",2)));
        var copy = List.copyOf(data);
        var page = getPage(data,Set.of("a"),null,2);
        assertThat(data).isEqualTo(copy);
        assertThatThrownBy(() -> page.items().clear()).isInstanceOf(UnsupportedOperationException.class);
    }
}
