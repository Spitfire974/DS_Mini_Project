import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * GameBoard represents the shared object where Player threads interact.
 * It manages mutual exclusion, turn coordination (wait/notify), and win/draw checks.
 */
public class GameBoard {
    private final char[][] board;
    private char currentTurn;
    private boolean gameOver;
    private char winner;
    private int movesCount;

    public GameBoard() {
        board = new char[3][3];
        // Initialize an empty 3x3 board
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = ' ';
            }
        }
        this.currentTurn = 'X'; // Player X starts first
        this.gameOver = false;
        this.winner = ' ';
        this.movesCount = 0;
    }

    /**
     * Synchronized method ensuring Mutual Exclusion and Turn Coordination using wait/notifyAll.
     */
    public synchronized boolean makeMove(char playerSymbol, int row, int col) {
        // Wait while it is not this player's turn and the game is still running
        while (currentTurn != playerSymbol && !gameOver) {
            try {
                log("Waiting for turn...");
                wait(); // Release lock and wait for notification
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log("Interrupted while waiting.");
                return false;
            }
        }

        // Exit if game is over
        if (gameOver) {
            return false;
        }

        // Mutual Exclusion: Ensure the chosen cell is empty
        if (board[row][col] == ' ') {
            board[row][col] = playerSymbol;
            movesCount++;
            log("Placed '" + playerSymbol + "' at position (" + row + ", " + col + ")");
            printBoard();

            // Arbiter logic: Check win or draw conditions
            if (checkWin(playerSymbol)) {
                gameOver = true;
                winner = playerSymbol;
                log("Player " + playerSymbol + " WINS!");
            } else if (movesCount == 9) {
                gameOver = true;
                winner = 'D'; // Draw
                log("Game ended in a DRAW!");
            } else {
                // Switch turn to the next player
                currentTurn = (currentTurn == 'X') ? 'O' : 'X';
            }

            // Deadlock Prevention: Wake up all waiting player threads to evaluate conditions
            notifyAll();
            return true;
        } else {
            log("Cell (" + row + ", " + col + ") already occupied! Retry.");
            return false;
        }
    }

    public synchronized boolean isGameOver() {
        return gameOver;
    }

    public synchronized char getWinner() {
        return winner;
    }

    public synchronized char getCurrentTurn() {
        return currentTurn;
    }

    /**
     * Checks all rows, columns, and diagonals for a winning condition.
     */
    private boolean checkWin(char s) {
        // Rows & Columns
        for (int i = 0; i < 3; i++) {
            if ((board[i][0] == s && board[i][1] == s && board[i][2] == s) ||
                (board[0][i] == s && board[1][i] == s && board[2][i] == s)) {
                return true;
            }
        }
        // Diagonals
        return (board[0][0] == s && board[1][1] == s && board[2][2] == s) ||
               (board[0][2] == s && board[1][1] == s && board[2][0] == s);
    }

    /**
     * Prints current state of the board.
     */
    private void printBoard() {
        System.out.println("-------------");
        for (int i = 0; i < 3; i++) {
            System.out.print("| ");
            for (int j = 0; j < 3; j++) {
                System.out.print(board[i][j] + " | ");
            }
            System.out.println("\n-------------");
        }
    }

    /**
     * Standard timestamped logging requirement.
     */
    private void log(String message) {
        String time = new SimpleDateFormat("HH:mm:ss.SSS").format(new Date());
        System.out.println("[" + time + "] [" + Thread.currentThread().getName() + "] [GAME_BOARD] " + message);
    }
}
