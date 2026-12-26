package io.github.rt1811.ticketreservation.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController{

    @GetMapping("/")
    public String home() {
        return "Ticket Reservation Service is running.";
    }

}
