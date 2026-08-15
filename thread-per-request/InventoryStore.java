class InventoryStore {
    private int items = 5; // Limited stock

    // The 'synchronized' keyword addresses race conditions that occur when multiple threads read/write stock simultaneously.
    // Only one thread can execute this method at a time, ensuring stock is not decremented below zero.
    public synchronized boolean purchaseItem() {
        if (items > 0) {
            items--;
            return true;
        } else {
            return false;
        }
    }
}
