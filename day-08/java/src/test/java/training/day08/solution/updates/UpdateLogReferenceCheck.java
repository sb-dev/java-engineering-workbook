package training.day08.solution.updates;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class UpdateLogReferenceCheck {
    @Test void emptyAndContiguousReplay() {
        var log = new UpdateLog(2);
        assertEquals(0, log.replay(0).latestSequence());
        assertFalse(log.replay(0).snapshotRequired());
        log.append("pending"); log.append("paid");
        assertEquals(List.of(2L), log.replay(1).updates().stream().map(UpdateLog.Update::sequence).toList());
        assertTrue(log.replay(2).updates().isEmpty());
    }

    @Test void retentionBoundaryAndImmutableSnapshot() {
        var log = new UpdateLog(2);
        log.append("one"); log.append("two");
        var earlier = log.replay(0);
        log.append("three");
        assertTrue(log.replay(0).snapshotRequired());
        assertEquals("three", log.replay(0).snapshot().orElseThrow());
        assertTrue(log.replay(0).updates().isEmpty());
        assertFalse(log.replay(1).snapshotRequired());
        assertEquals(List.of(1L, 2L), earlier.updates().stream().map(UpdateLog.Update::sequence).toList());
        assertThrows(UnsupportedOperationException.class, () -> earlier.updates().clear());
    }

    @Test void rejectsImpossibleCursorsAndBadValues() {
        assertThrows(IllegalArgumentException.class, () -> new UpdateLog(0));
        var log = new UpdateLog(1);
        assertThrows(IllegalArgumentException.class, () -> log.replay(-1));
        assertThrows(IllegalArgumentException.class, () -> log.replay(1));
        assertThrows(NullPointerException.class, () -> log.append(null));
        assertThrows(IllegalArgumentException.class, () -> log.append(" "));
        assertEquals(1, log.append("ok").sequence());
    }
}
