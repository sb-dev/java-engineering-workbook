package training.day07.solution;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.lang.reflect.Field;
import java.util.Random;
import org.junit.jupiter.api.Test;

class UnionFindReferenceCheck {
    @Test
    void initialAndEmptyStates() {
        UnionFind empty = new UnionFind(0);
        assertThat(empty.components()).isZero();
        assertThatThrownBy(() -> empty.find(0)).isInstanceOf(IndexOutOfBoundsException.class);
        UnionFind uf = new UnionFind(4);
        assertThat(uf.components()).isEqualTo(4);
        for (int i = 0; i < 4; i++) {
            assertThat(uf.find(i)).isEqualTo(i);
            assertThat(uf.componentSize(i)).isEqualTo(1);
            assertThat(uf.connected(i, i)).isTrue();
        }
    }

    @Test
    void connectsTransitivelyWithoutRepeatedMerges() {
        UnionFind uf = new UnionFind(6);
        assertThat(uf.union(0, 1)).isTrue();
        assertThat(uf.union(2, 3)).isTrue();
        assertThat(uf.union(1, 2)).isTrue();
        assertThat(uf.connected(0, 3)).isTrue();
        assertThat(uf.connected(0, 4)).isFalse();
        assertThat(uf.componentSize(3)).isEqualTo(4);
        assertThat(uf.components()).isEqualTo(3);
        assertThat(uf.union(3, 0)).isFalse();
        assertThat(uf.union(4, 4)).isFalse();
        assertThat(uf.components()).isEqualTo(3);
        assertThat(uf.union(3, 4)).isTrue();
        assertThat(uf.componentSize(4)).isEqualTo(5);
        assertThat(uf.components()).isEqualTo(2);
    }

    @Test
    void rejectsInvalidIndicesBeforeChangingConnectivity() {
        UnionFind uf = new UnionFind(3);
        assertThatThrownBy(() -> new UnionFind(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> uf.find(-1)).isInstanceOf(IndexOutOfBoundsException.class);
        assertThatThrownBy(() -> uf.find(3)).isInstanceOf(IndexOutOfBoundsException.class);
        assertThatThrownBy(() -> uf.union(0, 3)).isInstanceOf(IndexOutOfBoundsException.class);
        assertThatThrownBy(() -> uf.connected(-1, 1)).isInstanceOf(IndexOutOfBoundsException.class);
        assertThatThrownBy(() -> uf.componentSize(3)).isInstanceOf(IndexOutOfBoundsException.class);
        assertThat(uf.components()).isEqualTo(3);
    }

    @Test
    void compressesEntireFindPath() throws ReflectiveOperationException {
        UnionFind uf = new UnionFind(8);
        uf.union(0, 1);
        uf.union(2, 3);
        uf.union(4, 5);
        uf.union(6, 7);
        uf.union(0, 2);
        uf.union(4, 6);
        uf.union(0, 4);
        Field parentField = UnionFind.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        int[] parent = (int[]) parentField.get(uf);
        int root = uf.find(0);
        assertThat(parent[7]).isNotEqualTo(root); // Path has depth greater than one.
        assertThat(uf.find(7)).isEqualTo(root);
        assertThat(parent[7]).isEqualTo(root);
        assertThat(uf.componentSize(7)).isEqualTo(8);
    }

    @Test
    void randomConnectionsAgreeWithIndependentQuickFind() {
        Random random = new Random(7007);
        for (int size = 1; size <= 20; size++) {
            UnionFind uf = new UnionFind(size);
            int[] labels = new int[size];
            for (int i = 0; i < size; i++) labels[i] = i;
            for (int attempt = 0; attempt < 100; attempt++) {
                int a = random.nextInt(size);
                int b = random.nextInt(size);
                boolean expectedMerge = labels[a] != labels[b];
                int from = labels[b];
                int to = labels[a];
                for (int i = 0; i < size; i++) {
                    if (labels[i] == from) labels[i] = to;
                }
                assertThat(uf.union(a, b)).isEqualTo(expectedMerge);
                int query = random.nextInt(size);
                int another = random.nextInt(size);
                assertThat(uf.connected(query, another))
                        .isEqualTo(labels[query] == labels[another]);
                int componentSize = 0;
                for (int i = 0; i < size; i++) {
                    if (labels[i] == labels[query]) componentSize++;
                }
                // Counts based on label identity (not arbitrary representative identifiers).
                int[] unique = java.util.Arrays.stream(labels).distinct().toArray();
                assertThat(uf.componentSize(query)).isEqualTo(componentSize);
                assertThat(uf.components()).isEqualTo(unique.length);
            }
        }
    }
}
