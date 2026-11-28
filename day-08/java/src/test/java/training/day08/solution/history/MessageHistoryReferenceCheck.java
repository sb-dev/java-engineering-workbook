package training.day08.solution.history;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static training.day08.solution.history.MessageHistory.*;

class MessageHistoryReferenceCheck {
    private static final Instant T = Instant.parse("2026-01-01T00:00:00Z");
    private static Message m(String id, String channel, long seconds) {
        return new Message(id, channel, T.plusSeconds(seconds), id);
    }
    @Test void filtersAndUsesTheFullCursor() {
        var data = List.of(m("a", "c", 1), m("b", "c", 1), m("z", "other", 9), m("c", "c", 2));
        var first = getPage(data, "c", null, 2);
        assertThat(first.items()).extracting(Message::messageId).containsExactly("c", "b");
        assertThat(first.nextCursor()).isEqualTo(new Cursor(T.plusSeconds(1), "b"));
        var second = getPage(data, "c", first.nextCursor(), 2);
        assertThat(second.items()).extracting(Message::messageId).containsExactly("a");
        assertThat(second.nextCursor()).isNull();
    }
    @Test void doesNotRepeatWhenNewMessagesArrive() {
        var data = new ArrayList<>(List.of(m("a", "c", 1), m("b", "c", 2), m("c", "c", 3)));
        var first = getPage(data, "c", null, 1);
        data.add(m("d", "c", 4));
        assertThat(getPage(data, "c", first.nextCursor(), 10).items())
                .extracting(Message::messageId).containsExactly("b", "a");
    }
    @Test void preservesInputAndReturnsImmutableItems() {
        var data = new ArrayList<>(List.of(m("a", "c", 1), m("b", "c", 2)));
        var original = List.copyOf(data);
        var page = getPage(data, "c", null, 10);
        assertThat(data).isEqualTo(original);
        assertThatThrownBy(() -> page.items().clear()).isInstanceOf(UnsupportedOperationException.class);
    }
    @Test void emptyAndExactLastPageHaveNoCursor() {
        assertThat(getPage(List.of(), "c", null, 2)).isEqualTo(new Page(List.of(), null));
        assertThat(getPage(List.of(m("a", "c", 1)), "c", null, 1).nextCursor()).isNull();
        assertThat(getPage(List.of(m("a", "c", 1)), "missing", null, 1).items()).isEmpty();
    }
    @Test void rejectsBadBoundsAndDuplicateIdsAcrossChannels() {
        assertThatThrownBy(() -> getPage(List.of(), "c", null, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> getPage(List.of(), "c", null, 101)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> getPage(List.of(m("a", "c", 1), m("a", "other", 2)), "c", null, 10))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> getPage(null, "c", null, 1)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> getPage(List.of(), " ", null, 1)).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void rejectsInvalidRecordsAndHandlesCursorOutsideData() {
        assertThatThrownBy(() -> new Message("", "c", T, "")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Cursor(null, "a")).isInstanceOf(NullPointerException.class);
        assertThat(getPage(List.of(m("a", "c", 1)), "c", new Cursor(T, "z"), 1).items()).isEmpty();
    }
}
