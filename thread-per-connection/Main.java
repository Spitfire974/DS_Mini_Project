public class Main {
    public static void main(String[] args) {
        UserRegistry registry = new UserRegistry();

        // As each client is a thread, each connection is handled concurrently.
        for (int i = 1; i <= 3; i++) {
            new ClientConnection("User_" + i, registry).start();
        }
    }
}
