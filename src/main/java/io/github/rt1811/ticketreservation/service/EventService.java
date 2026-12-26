package io.github.rt1811.ticketreservation.service;

import io.github.rt1811.ticketreservation.domain.Event;
import io.github.rt1811.ticketreservation.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EventService {

    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    public Optional<Event> getEvent(Long id) {
        return repository.findById(id);
    }

}
