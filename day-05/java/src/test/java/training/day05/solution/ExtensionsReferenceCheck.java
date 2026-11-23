package training.day05.solution;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExtensionsReferenceCheck {
    @Test
    void quickSortHandlesEmptyAndRepeatedValues() {
        Partition.quickSort(new int[0]);
        int[] values = {4, 4, -2, 8, 1};
        Partition.quickSort(values);
        assertThat(values).containsExactly(-2, 1, 4, 4, 8);
        assertThatThrownBy(() -> Partition.quickSort(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void snapshotsPreserveDuplicatesAndDoNotConsumeTheTracker() {
        TopKTracker tracker = new TopKTracker(2);
        tracker.add(3);
        var early = tracker.largest();
        tracker.add(7);
        tracker.add(7);
        tracker.add(2);
        assertThat(early).containsExactly(3);
        assertThat(tracker.largest()).containsExactly(7, 7);
        tracker.add(8);
        assertThat(tracker.largest()).containsExactly(8, 7);
    }

    @Test
    void handlesZeroAndRejectsNegativeCapacity() {
        TopKTracker empty = new TopKTracker(0);
        empty.add(10);
        assertThat(empty.largest()).isEmpty();
        assertThatThrownBy(() -> new TopKTracker(-1)).isInstanceOf(IllegalArgumentException.class);
    }
}
