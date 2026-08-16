public class Main {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println(" Architecture (C): Thread-per-Object (Tic-Tac-Toe)");
        System.out.println("==================================================");

        // 1. Shared Object
        GameBoard sharedBoard = new GameBoard();

        // 2. Dedicated Threads per Player
        Thread playerX = new Thread(new Player('X', sharedBoard), "Thread-Player-X");
        Thread playerO = new Thread(new Player('O', sharedBoard), "Thread-Player-O");

        // Start both threads
        playerX.start();
        playerO.start();

        try {
            // Wait for both threads to finish
            playerX.join();
            playerO.join();
        } catch (InterruptedException e) {
            System.err.println("Main thread interrupted: " + e.getMessage());
        }

        System.out.println("\n==================================================");
        System.out.println("Game Summary: Final Winner -> " + 
            (sharedBoard.getWinner() == 'D' ? "Draw" : "Player " + sharedBoard.getWinner()));
        System.out.println("==================================================");
    }
}
