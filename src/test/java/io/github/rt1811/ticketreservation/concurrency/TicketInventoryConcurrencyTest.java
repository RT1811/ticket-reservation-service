package io.github.rt1811.ticketreservation.concurrency;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class TicketInventoryConcurrencyTest {

    private record ReservationSummary(int initialSeats,
                                      int customerCount,
                                      long successfulReservations,
                                      long soldOutReservations,
                                      long retriesExceededReservations,
                                      int remainingSeats
    ) {}

    private ReservationSummary runConcurrentReservations(
            int initialSeats,
            int customerCount
    ) throws InterruptedException {
        TicketInventory inventory = new TicketInventory(initialSeats);
        ReservationResult[] results = new ReservationResult[customerCount];

        CountDownLatch ready = new CountDownLatch(customerCount);
        CountDownLatch start = new CountDownLatch(1);

        Thread[] workers = new Thread[customerCount];

        for (int i = 0; i < customerCount; i++) {
            int workerIndex = i;
            workers[i] = new Thread(() -> {
                ready.countDown();

                try {
                    start.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }

                results[workerIndex] = inventory.reserveTicket();
            },"worker-" + (workerIndex + 1));
        }

        try {
            for (Thread worker : workers) {
                worker.start();
            }

            assertTrue(
                    ready.await(5, TimeUnit.SECONDS),
                    () -> ready.getCount() + " of " + customerCount
                            + " workers failed to become ready within five seconds"
            );

            start.countDown();

            for (Thread worker : workers) {
                worker.join(5_000);
                assertFalse(worker.isAlive(), worker.getName() + " did not terminate");
            }

        } finally {
            for (Thread worker : workers) {
                worker.interrupt();
            }
        }

        long nullReservations = Arrays.stream(results)
                .filter(Objects::isNull)
                .count();

        assertEquals(0, nullReservations);

        long successfulReservations = Arrays.stream(results)
                .filter(result -> result == ReservationResult.SUCCESS)
                .count();

        long soldOutReservations = Arrays.stream(results)
                .filter(result -> result == ReservationResult.SOLD_OUT)
                .count();

        long retriesExceededReservations = Arrays.stream(results)
                .filter(result -> result == ReservationResult.RETRY_LIMIT_EXCEEDED)
                .count();

        int remainingSeats = inventory.getAvailableSeats();

        return new ReservationSummary(initialSeats,
                customerCount,
                successfulReservations,
                soldOutReservations,
                retriesExceededReservations,
                remainingSeats
        );
    }

    @Test
    void concurrentReservationsCannotOversellLastSeat() throws InterruptedException {
        int initialSeats = 1;
        int customerCount = 2;

        ReservationSummary summary = runConcurrentReservations(initialSeats, customerCount);

        assertReservationInvariants(summary);

        assertEquals(1, summary.soldOutReservations());
        assertEquals(1, summary.successfulReservations());
        assertEquals(0, summary.retriesExceededReservations());
    }

    @Test
    void 	onlyOneCustomerCanReserveTheLastSeatUnderContention() throws InterruptedException {
        int initialSeats = 1;
        int customerCount = 100;

        ReservationSummary summary = runConcurrentReservations(initialSeats, customerCount);

        assertReservationInvariants(summary);

        assertEquals(1, summary.successfulReservations());
        assertEquals(99, summary.soldOutReservations());
        assertEquals(0, summary.retriesExceededReservations());
        assertEquals(0, summary.remainingSeats());
    }

    @Test
    void preservesInventoryUnderHeavyContention() throws InterruptedException {
        int initialSeats = 10;
        int customerCount = 100;

        ReservationSummary summary = runConcurrentReservations(initialSeats, customerCount);

        assertReservationInvariants(summary);

        // Min 5 successes is expected since our retry limit is 5 and the limit
        // could be exhausted before any other seat is sold out.
        assertTrue(
                summary.successfulReservations() >= 5,
                "Expected at least five successful reservations"
        );
    }

    @Test
    void allThreeCustomersSucceedWhenInventoryIsSufficient() throws InterruptedException {
        int initialSeats = 100;
        int customerCount = 3;

        ReservationSummary summary = runConcurrentReservations(initialSeats, customerCount);

        assertReservationInvariants(summary);

        assertEquals(3, summary.successfulReservations());
        assertEquals(0, summary.soldOutReservations());
        assertEquals(0, summary.retriesExceededReservations());
        assertEquals(97, summary.remainingSeats());
    }

    private void assertReservationInvariants(ReservationSummary summary) {
        assertEquals(summary.initialSeats(), summary.successfulReservations() + summary.remainingSeats());

        assertEquals(summary.customerCount(),
                summary.successfulReservations() +
                        summary.soldOutReservations() +
                        summary.retriesExceededReservations()
        );

        assertTrue(
                summary.remainingSeats() >= 0,
                () -> "Expected at least 0, but got " + summary.remainingSeats()
        );

        assertTrue(Math.min(summary.initialSeats(), summary.customerCount()) >=
                summary.successfulReservations());

        if (summary.soldOutReservations() > 0) {
            assertEquals(0, summary.remainingSeats());
        }
    }
}
