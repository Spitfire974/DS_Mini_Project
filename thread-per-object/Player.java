import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

/**
 * Player thread simulating automated moves on the shared GameBoard.
 */
public class Player implements Runnable {
    private final char symbol;
    private final GameBoard board;
    private final Random random = new Random();

    public Player(char symbol, GameBoard board) {
        this.symbol = symbol;
        this.board = board;
    }

    @Override
    public void run() {
        log("Player " + symbol + " joined the game.");

        try {
            while (!board.isGameOver()) {
                // Check if it's player's turn
                if (board.getCurrentTurn() == symbol) {
                    // Simulate thinking time / delay
                    Thread.sleep(400);

                    int row = random.nextInt(3);
                    int col = random.nextInt(3);

                    // Attempt to place symbol on the board
                    board.makeMove(symbol, row, col);
                } else {
                    // Call makeMove to enter the wait() state gracefully if not your turn
                    board.makeMove(symbol, 0, 0);
                }
            }
        } catch (InterruptedException e) {
            log("Thread interrupted. Exiting.");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            // Fault Tolerance: Catch unexpected errors to prevent complete JVM crash
            log("Error occurred: " + e.getMessage());
        }

        log("Player " + symbol + " finished the game.");
    }

    private void log(String message) {
        String time = new SimpleDateFormat("HH:mm:ss.SSS").format(new Date());
        System.out.println("[" + time + "] [" + Thread.currentThread().getName() + "] [PLAYER_" + symbol + "] " + message);
    }
}
