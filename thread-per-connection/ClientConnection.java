// Each connection has a dedicated thread (Connection itself is a thread)

class ClientConnection extends Thread {
    private final String userName;
    private final UserRegistry registry;

    public ClientConnection(String userName, UserRegistry registry) {
        this.userName = userName;
        this.registry = registry;
    }

    public void receiveMessage(String message) {
        System.out.println("[Thread-" + this.threadId() + "] [" + userName + "] Received: " + message);
    }

    @Override
    public void run() {
        registry.register(this);
        System.out.println("[Thread-" + this.threadId() + "] [" + userName + "] Logged in.");

        // Simulating broadcasting a message to the shared registry
        System.out.println("[Thread-" + this.threadId() + "] [" + userName + "] Sending broadcast...");
        registry.broadcast("Hello everyone, I am " + userName, this);

        try {
            // Simulating an active session duration
            Thread.sleep((long) (Math.random() * 2000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        registry.deregister(this);
        System.out.println("[Thread-" + this.threadId() + "] [" + userName + "] Logged out (Graceful thread termination).");
    }
}
