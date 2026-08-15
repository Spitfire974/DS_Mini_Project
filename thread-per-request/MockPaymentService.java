class MockPaymentService {
    public static void processPayment() {
        try {
            Thread.sleep(1000); // Simulates a 1-second payment processing time.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
