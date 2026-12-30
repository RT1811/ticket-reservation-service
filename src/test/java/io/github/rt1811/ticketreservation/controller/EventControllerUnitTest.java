package io.github.rt1811.ticketreservation.controller;

import io.github.rt1811.ticketreservation.domain.Event;
import io.github.rt1811.ticketreservation.dto.EventResponse;
import io.github.rt1811.ticketreservation.service.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class EventControllerUnitTest {

    @Test
    void returnsEventWhenEventExists() {
        EventService service = mock(EventService.class);
        Event event = new Event(42L, "Metallica", 100);
        when(service.getEvent(42L)).thenReturn(Optional.of(event));
        EventController controller = new EventController(service);

        ResponseEntity<EventResponse> response = controller.getEvent(42L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new EventResponse(42L, "Metallica", 100), response.getBody());
        verify(service).getEvent(42L);
    }

}
