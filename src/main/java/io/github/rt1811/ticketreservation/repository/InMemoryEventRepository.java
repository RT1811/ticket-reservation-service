package io.github.rt1811.ticketreservation.repository;

import io.github.rt1811.ticketreservation.domain.Event;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryEventRepository implements EventRepository {

    private final Map<Long, Event> events = Map.of(
            1L, new Event(1L, "Linkin Park", 250),
            2L, new Event(2L, "Coldplay Live", 500),
            3L, new Event(3L, "Imagine Dragons", 100)
    );

    @Override
    public Optional<Event> findById(Long id) {
        return Optional.ofNullable(events.get(id));
    }
}
