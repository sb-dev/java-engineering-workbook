package training.day06.solution;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import training.day06.common.Event;

class TimelineIndexReferenceCheck {
    private static final Instant BASE = Instant.parse("2026-11-15T10:00:00Z");

    private static Event at(String id, int minutes) {
        return new Event(id, BASE.plusSeconds(60L * minutes), "payload-" + id);
    }

    @Test
    void emptyAndEqualRanges() {
        var index = new TimelineIndex();
        assertThat(index.between(BASE, BASE.plusSeconds(60))).isEmpty();
        index.add(at("A", 0));
        assertThat(index.between(BASE, BASE)).isEmpty();
    }

    @Test
    void sortsByTimestampAndKeepsTiesInInsertionOrder() {
        var index = new TimelineIndex();
        index.add(at("D", 10));
        index.add(at("B", 5));
        index.add(at("A", 0));
        index.add(at("C", 5));
        assertThat(index.between(BASE, BASE.plusSeconds(600))).extracting(Event::id)
                .containsExactly("A", "B", "C");
        assertThat(index.between(BASE.plusSeconds(300), BASE.plusSeconds(601)))
                .extracting(Event::id).containsExactly("B", "C", "D");
    }

    @Test
    void repeatedIdentifiersRemainDistinctEvents() {
        var index = new TimelineIndex();
        index.add(at("same", 1));
        index.add(at("same", 1));
        assertThat(index.between(BASE, BASE.plusSeconds(120))).hasSize(2);
    }

    @Test
    void rejectsInvalidInputsWithoutChangingStoredEvents() {
        var index = new TimelineIndex();
        index.add(at("valid", 0));
        assertThatThrownBy(() -> index.add(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> index.add(new Event(null, BASE, "x"))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> index.add(new Event("x", null, "x"))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> index.add(new Event("x", BASE, null))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> index.between(null, BASE)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> index.between(BASE, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> index.between(BASE.plusSeconds(1), BASE)).isInstanceOf(IllegalArgumentException.class);
        assertThat(index.between(BASE, BASE.plusSeconds(1))).extracting(Event::id).containsExactly("valid");
    }

    @Test
    void returnsIndependentMutableList() {
        var index = new TimelineIndex();
        index.add(at("A", 0));
        List<Event> result = index.between(BASE, BASE.plusSeconds(1));
        result.clear();
        assertThat(index.between(BASE, BASE.plusSeconds(1))).hasSize(1);
    }

    @Test
    void optionalFloorQueryKeepsLatestTie() {
        var index = new TimelineIndex();
        assertThat(index.latestAtOrBefore(BASE)).isEmpty();
        index.add(at("A", 1));
        index.add(at("B", 1));
        index.add(at("C", 2));
        assertThat(index.latestAtOrBefore(BASE.plusSeconds(60))).contains(at("B", 1));
        assertThat(index.latestAtOrBefore(BASE.plusSeconds(120))).contains(at("C", 2));
    }

    @Test
    void generatedRangesAgreeWithStableSortedFilter() {
        var random = new Random(612);
        var index = new TimelineIndex();
        List<Event> all = new ArrayList<>();
        for (int i = 0; i < 2_000; i++) {
            Event event = at("E" + i, random.nextInt(101) - 50);
            index.add(event);
            all.add(event);
        }
        for (int q = 0; q < 300; q++) {
            int lower = random.nextInt(111) - 55;
            int upper = lower + random.nextInt(111);
            Instant start = BASE.plusSeconds(60L * lower);
            Instant end = BASE.plusSeconds(60L * upper);
            List<Event> expected = all.stream()
                    .filter(e -> !e.timestamp().isBefore(start) && e.timestamp().isBefore(end))
                    .sorted(Comparator.comparing(Event::timestamp))
                    .toList();
            assertThat(index.between(start, end)).containsExactlyElementsOf(expected);
        }
    }
}
