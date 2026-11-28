package training.day08.solution.boundedset;

public final class BoundedIntSet {
    public static final int MAX_UNIVERSE_SIZE = 1_000_000;
    private final int universeSize;
    private final long[] words;
    private int size;

    public BoundedIntSet(int universeSize) {
        if (universeSize < 0 || universeSize > MAX_UNIVERSE_SIZE)
            throw new IllegalArgumentException("universeSize must be 0..1000000");
        this.universeSize = universeSize;
        this.words = new long[(int) ((universeSize + 63L) / 64)];
    }
    public boolean add(int value) {
        check(value);
        long mask = 1L << (value & 63);
        int word = value >>> 6;
        if ((words[word] & mask) != 0) return false;
        words[word] |= mask; size++; return true;
    }
    public boolean contains(int value) {
        check(value);
        return (words[value >>> 6] & (1L << (value & 63))) != 0;
    }
    public boolean remove(int value) {
        check(value);
        long mask = 1L << (value & 63);
        int word = value >>> 6;
        if ((words[word] & mask) == 0) return false;
        words[word] &= ~mask; size--; return true;
    }
    public int size() { return size; }
    public long storageBytes() { return 8L * words.length; }
    private void check(int value) {
        if (value < 0 || value >= universeSize) throw new IndexOutOfBoundsException("outside universe");
    }
}
