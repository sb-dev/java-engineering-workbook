package training.day08.exercise.unseen;

public final class CapacityPool {
    public enum State { ACCEPTED, REJECTED, RELEASED }
    public record Allocation(String requestId, String owner, int units, State state) { }
    public CapacityPool(int capacity) {
        throw new UnsupportedOperationException("TODO B08: open the separate unseen prompt");
    }
    public Allocation acquire(String requestId, String owner, int units) {
        throw new UnsupportedOperationException("TODO B08");
    }
    public Allocation release(String requestId) {
        throw new UnsupportedOperationException("TODO B08");
    }
    public int available() {
        throw new UnsupportedOperationException("TODO B08");
    }
}
