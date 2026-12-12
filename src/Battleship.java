import java.util.Scanner;

public class Battleship {
    private static final int[] ships = {2, 3, 3, 4, 5};
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        char[][] userBoard = new char[10][10];
        char[][] computerBoard = new char[10][10];
        char[][] computerVisibleBoard = new char[10][10];
        char[][] computerShots = new char[10][10];
        placeWater(computerShots);
        placeWater(computerVisibleBoard);
        placeWater(userBoard);
        placeWater(computerBoard);
        boolean hasWon = false;
        boolean hasLost = false;
        placeShips(userBoard, sc);
        System.out.println("Game begin");
        randomPlaceShips(computerBoard);
        while (!hasWon && !hasLost) {
            printBoardsHorizontally(userBoard, computerVisibleBoard);
            shoot(computerBoard, computerVisibleBoard, sc);
            computerShoot(userBoard, computerShots);
            hasWon = checkWin(computerBoard);
            hasLost = checkLoss(userBoard);
        }
        if (hasWon)
            System.out.println("You won!");
        else
            System.out.println("You lost!");
    }

    public static void printBoardsHorizontally(char[][] userBoard, char[][] computerBoard) {

        System.out.printf("%-20s%-25s%n", "User board", "Computer board");

        for (int i = 0; i < userBoard.length; i++) {

            // Print user board row
            for (int j = 0; j < userBoard[i].length; j++) {
                System.out.print(userBoard[i][j] + " ");
            }

            System.out.print("          ");

            // Print computer board row
            for (int j = 0; j < computerBoard[i].length; j++) {
                System.out.print(computerBoard[i][j] + " ");
            }

            System.out.println();
        }
    }

    public static void randomPlaceShips(char[][] board) {

        for (int ship : ships) {

            boolean placed = false;

            while (!placed) {

                int row = (int) (Math.random() * board.length);
                int col = (int) (Math.random() * board[0].length);

                char direction = Math.random() > 0.5 ? 'V' : 'H';

                if (canPlaceShip(board, row, col, ship, direction)) {
                    continue;
                }

                for (int i = 0; i < ship; i++) {

                    int newRow = row + (direction == 'V' ? i : 0);
                    int newCol = col + (direction == 'H' ? i : 0);

                    board[newRow][newCol] = 'X';
                }

                placed = true;
            }
        }
    }

    public static void placeWater(char[][] board){
        for(int i = 0; i < board.length; i++){
            for(int j = 0; j < board[0].length; j++){
                board[i][j] = '~';
            }
        }
    }

    public static void printBoard(char[][] board){
        for (char[] chars : board) {
            for (int j = 0; j < board[0].length; j++) {
                System.out.print(chars[j] + " ");
            }
            System.out.println();
        }
    }

    public static void placeShips(char[][] board, Scanner sc) {

        for (int ship : ships) {

            boolean placed = false;

            while (!placed) {

                printBoard(board);

                System.out.println("\nPlace ship of length: " + ship);

                System.out.print("Enter row (0-9): ");
                int row = sc.nextInt();

                System.out.print("Enter column (0-9): ");
                int col = sc.nextInt();

                System.out.print("Direction (H/V): ");
                char direction = sc.next().toUpperCase().charAt(0);

                if (!canPlaceShip(board, row, col, ship, direction)) {
                    System.out.println("Invalid placement! Try again.");
                    continue;
                }

                for (int i = 0; i < ship; i++) {

                    int newRow = row + (direction == 'V' ? i : 0);
                    int newCol = col + (direction == 'H' ? i : 0);

                    board[newRow][newCol] = 'X';
                }

                placed = true;

                System.out.println("Ship placed successfully!");
            }
        }
    }

    public static boolean canPlaceShip(char[][] board, int row, int col, int ship, char direction) {
        if (direction != 'H' && direction != 'V')
            return false;
        else if (row < 0 || row >= board.length ||
                col < 0 || col >= board[0].length)
            return false;

        else if (direction == 'H' && col + ship > board[0].length)
            return false;

        else if (direction == 'V' && row + ship > board.length)
            return false;

        for (int i = 0; i < ship; i++) {
            int currentRow = row + (direction == 'V' ? i : 0);
            int currentCol = col + (direction == 'H' ? i : 0);
            for (int r = currentRow - 1; r <= currentRow + 1; r++)
                for (int c = currentCol - 1; c <= currentCol + 1; c++)
                    if (r >= 0 && r < board.length &&
                            c >= 0 && c < board[0].length)

                        if (board[r][c] != '~')
                            return false;
        }

        return true;
    }

    public static void shoot(char[][] enemyBoard, char[][] visibleBoard, Scanner sc) {
        while (true) {
            System.out.print("Enter row (0-9): ");
            int row = sc.nextInt();
            System.out.print("Enter column (0-9): ");
            int col = sc.nextInt();
            if (row < 0 || row >= enemyBoard.length || col < 0 || col >= enemyBoard[0].length) {
                System.out.println("Invalid coordinates!");
                continue;
            }
            if (visibleBoard[row][col] != '~') {
                System.out.println("You already shot here!");
                continue;
            }
            if (enemyBoard[row][col] == 'X') {
                System.out.println("HIT!");
                enemyBoard[row][col] = '*';
                visibleBoard[row][col] = '*';
                break;
            } else {
                System.out.println("MISS!");
                visibleBoard[row][col] = 'O';
                break;
            }
        }
    }

    public static void computerShoot(char[][] playerBoard, char[][] computerShots) {
        int row;
        int col;
        do {
            row = (int) (Math.random() * playerBoard.length);
            col = (int) (Math.random() * playerBoard[0].length);

        } while (computerShots[row][col] != '~');

        System.out.println("Computer shoots at: " + row + ", " + col);

        if (playerBoard[row][col] == 'X') {
            System.out.println("Computer HIT!");
            playerBoard[row][col] = '*';
            computerShots[row][col] = '*';
        } else {
            System.out.println("Computer MISS!");
            computerShots[row][col] = 'O';
        }
    }

    public static boolean checkWin(char[][] computerBoard){
        boolean hasWon = true;
        for (int i = 0; i < computerBoard.length; i++) {
            for (int j = 0; j < computerBoard[i].length; j++) {
                if (computerBoard[i][j] == 'X') {
                    hasWon = false;
                }
            }
        }
        return hasWon;
    }

    public static boolean checkLoss(char[][] userBoard){
        boolean hasWon = true;
        for (int i = 0; i < userBoard.length; i++) {
            for (int j = 0; j < userBoard[i].length; j++) {
                if (userBoard[i][j] == 'X') {
                    hasWon = false;
                }
            }
        }
        return hasWon;
    }
}
