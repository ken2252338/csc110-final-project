import java.util.ArrayList;
import java.util.Random;

// Chooses the computer's move. At level 1 it picks a random empty square;
// each higher level makes a smart move (win, block, center, corner) more often.
public class ComputerPlayer {
    // BEYOND CSC110: Random is a Java class that makes random numbers; nextInt(n) gives 0 to n-1.
    private Random random;

    public ComputerPlayer() {
        this.random = new Random();
    }

    // Level 1 = never smart, level 5 = always smart.
    public int chooseSquare(Board board, String side, int level) {
        if (random.nextInt(4) < level - 1) {
            return chooseSmartSquare(board, side);
        }
        return chooseRandomSquare(board);
    }

    // 1. win if possible, 2. block the other side's win, 3. center, 4. a corner, 5. random.
    public int chooseSmartSquare(Board board, String side) {
        int square = findWinningSquare(board, side);
        if (square != -1) {
            return square;
        }
        square = findWinningSquare(board, otherSide(side));
        if (square != -1) {
            return square;
        }
        if (board.isEmpty(4)) {
            return 4;
        }
        int[] corners = {0, 2, 6, 8};
        for (int corner : corners) {
            if (board.isEmpty(corner)) {
                return corner;
            }
        }
        return chooseRandomSquare(board);
    }

    // A square that would give `side` three in a row, or -1 if there isn't one.
    private int findWinningSquare(Board board, String side) {
        for (int i = 0; i < 9; i++) {
            if (board.isEmpty(i)) {
                Board tryBoard = board.copy();
                tryBoard.place(i, side);
                if (tryBoard.getWinner().equals(side)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private int chooseRandomSquare(Board board) {
        ArrayList<Integer> empty = new ArrayList<Integer>();
        for (int i = 0; i < 9; i++) {
            if (board.isEmpty(i)) {
                empty.add(i);
            }
        }
        return empty.get(random.nextInt(empty.size()));
    }

    private String otherSide(String side) {
        if (side.equals(Game.CATS)) {
            return Game.DOGS;
        }
        return Game.CATS;
    }
}
