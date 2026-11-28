package training.day08.solution.boundedset;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.assertj.core.api.Assertions.*;

class BoundedIntSetReferenceCheck {
    @Test void addsContainsRemovesAndCountsOnlyChanges() {
        var set = new BoundedIntSet(129);
        for (int value : new int[]{0,63,64,127,128}) {
            assertThat(set.add(value)).isTrue(); assertThat(set.add(value)).isFalse();
            assertThat(set.contains(value)).isTrue();
        }
        assertThat(set.size()).isEqualTo(5);
        assertThat(set.remove(64)).isTrue(); assertThat(set.remove(64)).isFalse();
        assertThat(set.size()).isEqualTo(4);
    }
    @Test void reportsOnlyWordPayloadAndAllowsEmptyUniverse() {
        assertThat(new BoundedIntSet(0).storageBytes()).isZero();
        assertThat(new BoundedIntSet(64).storageBytes()).isEqualTo(8);
        assertThat(new BoundedIntSet(65).storageBytes()).isEqualTo(16);
        assertThat(new BoundedIntSet(1_000_000).storageBytes()).isEqualTo(125_000);
    }
    @Test void checksBoundsBeforeShifting() {
        var set = new BoundedIntSet(65);
        assertThatThrownBy(() -> set.add(-1)).isInstanceOf(IndexOutOfBoundsException.class);
        assertThatThrownBy(() -> set.contains(65)).isInstanceOf(IndexOutOfBoundsException.class);
        assertThatThrownBy(() -> set.remove(Integer.MAX_VALUE)).isInstanceOf(IndexOutOfBoundsException.class);
        assertThatThrownBy(() -> new BoundedIntSet(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new BoundedIntSet(1_000_001)).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void seededOperationsMatchASetOracle() {
        var actual = new BoundedIntSet(513); var expected = new HashSet<Integer>(); var rng = new Random(8015);
        for (int i=0;i<5_000;i++) {
            int value=rng.nextInt(513);
            if(rng.nextBoolean()) assertThat(actual.add(value)).isEqualTo(expected.add(value));
            else assertThat(actual.remove(value)).isEqualTo(expected.remove(value));
            assertThat(actual.contains(value)).isEqualTo(expected.contains(value));
            assertThat(actual.size()).isEqualTo(expected.size());
        }
    }
}
