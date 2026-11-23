package training.day06.solution;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class RecursionWarmupsReferenceCheck {
    @Test
    void emptyTreeHasZeroNodes() {
        assertThat(RecursionWarmups.countNodes(null)).isZero();
    }

    @Test
    void countsBothBranches() {
        var root = new RecursionWarmups.Node(5);
        root.left = new RecursionWarmups.Node(3);
        root.right = new RecursionWarmups.Node(8);
        root.left.left = new RecursionWarmups.Node(1);
        assertThat(RecursionWarmups.countNodes(root)).isEqualTo(4);
    }
}
