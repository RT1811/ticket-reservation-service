package io.github.rt1811.ticketreservation.concurrency;

import java.util.concurrent.atomic.AtomicInteger;

public class RaceConditionDemo {

    private static final int INCREMENTS_PER_THREAD = 100_000;
    private final AtomicInteger count = new AtomicInteger(0);


    public void increaseCount() {
        count.incrementAndGet();
    }

    public int getCount() {
        return count.get();
    }

    public static void main(String[] args) throws InterruptedException {
        RaceConditionDemo counter = new RaceConditionDemo();

        Runnable task = () -> {
            for (int i = 1; i <= INCREMENTS_PER_THREAD; i++) {
                counter.increaseCount();
            }
        };

        Thread worker1 = new Thread(task, "worker-1");
        Thread worker2 = new Thread(task, "worker-2");

        worker1.start();
        worker2.start();

        worker1.join();
        worker2.join();

        System.out.println("Expected count: " + 2 * INCREMENTS_PER_THREAD);
        System.out.println("Actual count: " + counter.getCount());

    }
}
