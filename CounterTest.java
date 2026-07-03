public class CounterTest {
    private static final int OPERATIONS_PER_THREAD = 1_000_000;

    public static void main(String[] args) throws InterruptedException {
        testUnsafeCounter();
        testSynchronizedCounter();
    }

    private static void testUnsafeCounter() throws InterruptedException {
        CounterUnsafe counter = new CounterUnsafe();

        Thread incrementer1 = new Thread(() -> repeat(counter::increment), "unsafe-incrementer-1");
        Thread incrementer2 = new Thread(() -> repeat(counter::increment), "unsafe-incrementer-2");
        Thread decrementer1 = new Thread(() -> repeat(counter::decrement), "unsafe-decrementer-1");
        Thread decrementer2 = new Thread(() -> repeat(counter::decrement), "unsafe-decrementer-2");

        runAll(incrementer1, incrementer2, decrementer1, decrementer2);
        System.out.println("Unsafe counter expected 0, actual " + counter.value());
    }

    private static void testSynchronizedCounter() throws InterruptedException {
        CounterSynchronized counter = new CounterSynchronized();

        Thread incrementer1 = new Thread(() -> repeat(counter::increment), "sync-incrementer-1");
        Thread incrementer2 = new Thread(() -> repeat(counter::increment), "sync-incrementer-2");
        Thread decrementer1 = new Thread(() -> repeat(counter::decrement), "sync-decrementer-1");
        Thread decrementer2 = new Thread(() -> repeat(counter::decrement), "sync-decrementer-2");

        runAll(incrementer1, incrementer2, decrementer1, decrementer2);
        System.out.println("Synchronized counter expected 0, actual " + counter.value());
    }

    private static void repeat(Runnable operation) {
        for (int i = 0; i < OPERATIONS_PER_THREAD; i++) {
            operation.run();
        }
    }

    private static void runAll(Thread... threads) throws InterruptedException {
        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
    }
}
