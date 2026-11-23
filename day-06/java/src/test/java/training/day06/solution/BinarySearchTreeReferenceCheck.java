package training.day06.solution;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class BinarySearchTreeReferenceCheck {
    @Test
    void inOrderVisitsEveryDistinctKeyAndReturnsAnIndependentList() {
        BinarySearchTree tree = new BinarySearchTree();
        assertThat(tree.keysInOrder()).isEmpty();
        tree.put(5, "A");
        tree.put(8, "B");
        tree.put(3, "C");
        tree.put(3, "D");
        var keys = tree.keysInOrder();
        assertThat(keys).containsExactly(3, 5, 8);
        keys.clear();
        assertThat(tree.keysInOrder()).containsExactly(3, 5, 8);
    }

    @Test
    void emptyTree() {
        var tree = new BinarySearchTree();
        assertThat(tree.size()).isZero();
        assertThat(tree.get(0)).isEmpty();
    }

    @Test
    void insertsAndReplacesWithoutDuplicating() {
        var tree = new BinarySearchTree();
        tree.put(5, "A");
        tree.put(3, "B");
        tree.put(8, "C");
        tree.put(3, "D");
        assertThat(tree.size()).isEqualTo(3);
        assertThat(tree.get(3)).contains("D");
        assertThat(tree.get(5)).contains("A");
        assertThat(tree.get(8)).contains("C");
        assertThat(tree.get(7)).isEmpty();
    }

    @Test
    void sortedKeysAndNegativeValues() {
        var tree = new BinarySearchTree();
        for (int i = -50; i <= 50; i++) {
            tree.put(i, "v" + i);
        }
        assertThat(tree.size()).isEqualTo(101);
        assertThat(tree.get(-50)).contains("v-50");
        assertThat(tree.get(50)).contains("v50");
        assertThat(tree.get(51)).isEmpty();
    }

    @Test
    void rejectsNullWithoutChangingExistingData() {
        var tree = new BinarySearchTree();
        tree.put(4, "keep");
        assertThatThrownBy(() -> tree.put(4, null)).isInstanceOf(IllegalArgumentException.class);
        assertThat(tree.get(4)).contains("keep");
        assertThat(tree.size()).isEqualTo(1);
    }

    @Test
    void randomOperationsAgreeWithTreeMap() {
        var random = new Random(601);
        var tree = new BinarySearchTree();
        Map<Integer, String> expected = new TreeMap<>();
        for (int i = 0; i < 1_000; i++) {
            int key = random.nextInt(301) - 150;
            String value = "item-" + i;
            tree.put(key, value);
            expected.put(key, value);
            assertThat(tree.size()).isEqualTo(expected.size());
            assertThat(tree.get(key)).isEqualTo(Optional.of(value));
        }
        for (int key = -175; key <= 175; key++) {
            assertThat(tree.get(key)).isEqualTo(Optional.ofNullable(expected.get(key)));
        }
    }
}
