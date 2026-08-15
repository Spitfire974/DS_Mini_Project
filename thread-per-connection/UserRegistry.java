import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;


class UserRegistry {
    // CopyOnWriteArrayList addresses the ConcurrentModificationException that would occur
    // if User A broadcasts exactly when User B disconnects and removes themselves from the list.
    private final List<ClientConnection> activeUsers = new CopyOnWriteArrayList<>();

    public void register(ClientConnection client) {
        activeUsers.add(client);
    }

    public void deregister(ClientConnection client) {
        activeUsers.remove(client);
    }

    public void broadcast(String message, ClientConnection sender) {
        for (ClientConnection client : activeUsers) {
            if (client != sender) { // From A to B, C . Not from A to A
                client.receiveMessage(message);
            }
        }
    }
}
