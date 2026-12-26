package io.github.rt1811.ticketreservation.concurrency;

import java.util.concurrent.atomic.AtomicInteger;

public class TicketInventory {

    private static final int MAX_ATTEMPTS = 5;
    private final AtomicInteger availableSeats;

    public TicketInventory(int totalSeats) {
        if (totalSeats < 0) {
            throw new IllegalArgumentException("Seats cannot be negative");
        }

        availableSeats = new AtomicInteger(totalSeats);
    }

    /**
     * Attempts to reserve exactly one ticket.
     *
     * <p>Concurrent modifications may cause the reservation to fail
     * even when seats remain available.
     *
     * @return {@link ReservationResult#SUCCESS} if one seat was reserved,
     *         {@link ReservationResult#SOLD_OUT} if no seats were available,
     *         or {@link ReservationResult#RETRY_LIMIT_EXCEEDED} if all
     *         permitted attempts failed due to contention
     */
    public ReservationResult reserveTicket() {
        int attemptsRemaining = MAX_ATTEMPTS;

        while (attemptsRemaining > 0) {

            attemptsRemaining--;

            int available = availableSeats.get();

            if (available == 0) {
                return ReservationResult.SOLD_OUT;
            }

            if (availableSeats.compareAndSet(available, available - 1)) {
                return ReservationResult.SUCCESS;
            }
        }

        return ReservationResult.RETRY_LIMIT_EXCEEDED;
    }

    public int getAvailableSeats() {
        return availableSeats.get();
    }

}
