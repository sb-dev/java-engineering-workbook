package training.day04.solution;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import training.day04.exercise.Event;

public final class SortWarmups {
    private SortWarmups() {
    }

    public static List<Event> sortByPriorityThenId(List<Event> events) {
        if (events == null) {
            throw new IllegalArgumentException("events must not be null");
        }
        for (Event event : events) {
            if (event == null || event.id() == null) {
                throw new IllegalArgumentException("event and ID must not be null");
            }
        }

        List<Event> result = new ArrayList<>(events);
        result.sort(Comparator.comparingInt(Event::priority).thenComparing(Event::id));
        return result;
    }
}
