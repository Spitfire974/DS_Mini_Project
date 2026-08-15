import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class Main {
    public static void main(String[] args) {
        // Inventory store with limited stock.
        InventoryStore store = new InventoryStore();

        // Fixed thread pool of 3 threads.
        // Each request gets an available thread from the pool to process.
        // Other requests wait in the queue until a thread becomes available.
        ExecutorService pool = Executors.newFixedThreadPool(3);

        // Client Simulator: Generating 10 concurrent checkout requests.
        for (int i = 1; i <= 10; i++) {
            final int requestNumber = i;

            pool.submit(() -> {
                long threadId = Thread.currentThread().threadId();
                System.out.println("[Thread-" + threadId + "] [CHECKOUT] Request " + requestNumber + " received.");

                if (store.purchaseItem()) {
                    System.out.println("[Thread-" + threadId + "] [CHECKOUT] Inventory updated. Processing payment...");
                    MockPaymentService.processPayment(); // Long blocking task depletes the pool
                    System.out.println("[Thread-" + threadId + "] [CHECKOUT] Payment successful.");
                } else {
                    System.out.println("[Thread-" + threadId + "] [CHECKOUT] Out of stock. Request " + requestNumber + " failed.");
                }
            });
        }

        pool.shutdown();
    }
}
