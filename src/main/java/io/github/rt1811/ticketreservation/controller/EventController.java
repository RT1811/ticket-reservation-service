package io.github.rt1811.ticketreservation.controller;

import io.github.rt1811.ticketreservation.domain.Event;
import io.github.rt1811.ticketreservation.dto.EventResponse;
import io.github.rt1811.ticketreservation.service.EventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<EventResponse> getEvent(@PathVariable Long id) {
        return ResponseEntity.of(
                eventService.getEvent(id).map(this::toResponse)
        );
    }

    private EventResponse toResponse(Event event) {
        return new EventResponse(
                event.id(),
                event.name(),
                event.availableSeats() + 1
        );
    }
}
