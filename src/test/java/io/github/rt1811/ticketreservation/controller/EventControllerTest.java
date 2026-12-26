package io.github.rt1811.ticketreservation.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
class EventControllerTest {

    private final MockMvc mockMvc;

    @Autowired
    EventControllerTest(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void returnsEventWhenEventExists() throws Exception {
        mockMvc.perform(get("/events/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Linkin Park"))
                .andExpect(jsonPath("$.availableSeats").value(250));
    }

    @Test
    void returnsNotFoundWhenEventDoesNotExist() throws Exception {
        mockMvc.perform(get("/events/42"))
                .andExpect(status().isNotFound())
                .andExpect(content().bytes(new byte[0]));
    }

    @Test
    void returnsNotFoundForNegativeEventId() throws Exception {
        mockMvc.perform(get("/events/-1"))
                .andExpect(status().isNotFound())
                .andExpect(header().doesNotExist("Content-Type"));
    }

    @Test
    void returnsBadRequestForMalformedEventId() throws Exception {
        mockMvc.perform(get("/events/hello"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsMethodNotAllowedForPostRequest() throws Exception {
        mockMvc.perform(post("/events/1"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", "GET"));
    }
}
