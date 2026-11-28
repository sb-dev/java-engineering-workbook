package training.day08.solution.search;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static training.day08.solution.search.ShardedSearch.*;

class ShardedSearchReferenceCheck {
    @Test void mergesByScoreThenIdAndKeepsHighestDuplicate() {
        var a=new Shard("a",List.of(new Hit("z",20),new Hit("b",10),new Hit("x",4)),true);
        var b=new Shard("b",List.of(new Hit("a",10),new Hit("b",8)),true);
        var result=topK(List.of(a,b),3);
        assertThat(result.hits()).containsExactly(new Hit("z",20),new Hit("a",10),new Hit("b",10));
        assertThat(result.complete()).isTrue();
    }
    @Test void exposesPartialResultsEvenWhenPageIsFull() {
        var result=topK(List.of(new Shard("good",List.of(new Hit("a",2)),true),new Shard("down",List.of(),false)),1);
        assertThat(result.complete()).isFalse();
        assertThat(result.unavailableShardIds()).containsExactly("down");
        assertThat(result.hits()).containsExactly(new Hit("a",2));
    }
    @Test void emptyAndAllUnavailableResultsAreDistinct() {
        assertThat(topK(List.of(),1).complete()).isTrue();
        var result=topK(List.of(new Shard("down",List.of(),false)),1);
        assertThat(result.hits()).isEmpty(); assertThat(result.complete()).isFalse();
    }
    @Test void rejectsInvalidOrderAndDuplicateShardNames() {
        var shard=new Shard("a",List.of(new Hit("a",1),new Hit("b",2)),true);
        assertThatThrownBy(() -> topK(List.of(shard),1)).isInstanceOf(IllegalArgumentException.class);
        var empty=new Shard("same",List.of(),true);
        assertThatThrownBy(() -> topK(List.of(empty,empty),1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> topK(List.of(),0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Shard("bad",List.of(new Hit("a",1)),false)).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void duplicateRunDoesNotConsumeUniqueSlots() {
        var result=topK(List.of(new Shard("s",List.of(new Hit("a",9),new Hit("a",8),new Hit("b",7)),true)),2);
        assertThat(result.hits()).containsExactly(new Hit("a",9),new Hit("b",7));
        assertThatThrownBy(() -> result.hits().clear()).isInstanceOf(UnsupportedOperationException.class);
    }
    @Test void validatesTheWholeInputEvenPastTheTopKBoundary() {
        var unsortedTail=new Shard("s",List.of(new Hit("a",100),new Hit("b",1),new Hit("c",2)),true);
        assertThatThrownBy(() -> topK(List.of(unsortedTail),1)).isInstanceOf(IllegalArgumentException.class);
    }
}
