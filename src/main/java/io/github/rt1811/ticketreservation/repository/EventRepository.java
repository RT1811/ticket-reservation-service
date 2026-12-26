package io.github.rt1811.ticketreservation.repository;

import io.github.rt1811.ticketreservation.domain.Event;

import java.util.Optional;

public interface EventRepository {

    Optional<Event> findById(Long id);
}
