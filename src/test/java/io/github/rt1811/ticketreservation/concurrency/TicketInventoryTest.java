package io.github.rt1811.ticketreservation.concurrency;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TicketInventoryTest {

    @Test
    void reservesLastAvailableSeatSuccessfully() {
        TicketInventory inventory = new TicketInventory(1);

        ReservationResult result = inventory.reserveTicket();

        assertEquals(ReservationResult.SUCCESS, result);
        assertEquals(0, inventory.getAvailableSeats());
    }

    @Test
    void positiveInventoryCreatesSuccessfully() {
        TicketInventory inventory = new TicketInventory(100);

        assertEquals(100, inventory.getAvailableSeats());
    }

    @Test
    void emptyInventoryCreatesSuccessfully() {
        TicketInventory inventory = new TicketInventory(0);

        assertEquals(0, inventory.getAvailableSeats());
    }

    @Test
    void zeroSeatsReturnSoldOutStatus() {
        TicketInventory inventory = new TicketInventory(0);

        ReservationResult result = inventory.reserveTicket();

        assertEquals(ReservationResult.SOLD_OUT, result);
        assertEquals(0, inventory.getAvailableSeats());
    }

    @Test
    void reservesSuccessfullyFromPositiveInventory() {
        TicketInventory inventory = new TicketInventory(100);

        ReservationResult result = inventory.reserveTicket();

        assertEquals(ReservationResult.SUCCESS, result);
        assertEquals(99, inventory.getAvailableSeats());
    }

    @Test
    void rejectsNegativeInitialInventory() {
        assertThrows(IllegalArgumentException.class, () -> new TicketInventory(-1));
    }

    @Test
    void inventoryExhaustionResults() {
        TicketInventory inventory = new TicketInventory(3);

        for (int i = 0; i < 3; i++) {
            ReservationResult result1 = inventory.reserveTicket();
            assertEquals(ReservationResult.SUCCESS, result1);
        }

        ReservationResult result2 = inventory.reserveTicket();
        assertEquals(ReservationResult.SOLD_OUT, result2);

        assertEquals(0, inventory.getAvailableSeats());
    }

    @Test
    void repeatReservationAfterSeatExhaustion() {
        TicketInventory inventory = new TicketInventory(0);

        for (int i = 0; i < 100; i++) {
            ReservationResult result = inventory.reserveTicket();

            assertEquals(ReservationResult.SOLD_OUT, result);
            assertEquals(0, inventory.getAvailableSeats(), "Reservation attempt " + (i + 1));
        }
    }

    @Test
    void checkInventoryIndependence() {
        TicketInventory inventory1 = new TicketInventory(10);
        TicketInventory inventory2 = new TicketInventory(20);

        ReservationResult result = inventory1.reserveTicket();
        assertEquals(ReservationResult.SUCCESS, result);

        assertEquals(9, inventory1.getAvailableSeats());
        assertEquals(20, inventory2.getAvailableSeats());
    }
}
