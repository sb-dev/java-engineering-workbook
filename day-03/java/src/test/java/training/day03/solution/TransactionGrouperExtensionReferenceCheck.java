package training.day03.solution;

import training.day03.common.Transaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionGrouperExtensionReferenceCheck {
    @Test
    void totalsOnlyFirstRecordsIncludingRefunds() {
        assertThat(TransactionGrouper.totalsByAccount(List.of(
                new Transaction("t1", "A", 500),
                new Transaction("t2", "A", -100),
                new Transaction("t1", "A", 500),
                new Transaction("t3", "B", 0))))
                .containsExactlyInAnyOrderEntriesOf(Map.of("A", 400L, "B", 0L));
    }

    @Test
    void emptyListReturnsEmptyMap() {
        assertThat(TransactionGrouper.totalsByAccount(List.of())).isEmpty();
    }

    @Test
    void duplicateConflictAndInvalidInputAreRejected() {
        assertThatThrownBy(() -> TransactionGrouper.totalsByAccount(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> TransactionGrouper.totalsByAccount(List.of(
                new Transaction("t1", "A", 1), new Transaction("t1", "A", 2))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void reportsLongOverflow() {
        assertThatThrownBy(() -> TransactionGrouper.totalsByAccount(List.of(
                new Transaction("a", "A", Long.MAX_VALUE),
                new Transaction("b", "A", 1))))
                .isInstanceOf(ArithmeticException.class);
    }
}
