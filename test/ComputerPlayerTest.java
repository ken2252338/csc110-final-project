import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

// Tests for the computer's smart move (the random move can't be tested exactly).
public class ComputerPlayerTest {

    @Test
    void smartMoveTakesTheWin() {
        Board board = new Board();
        board.place(0, Game.DOGS);
        board.place(1, Game.DOGS);
        board.place(3, Game.CATS);
        board.place(4, Game.CATS);
        // Dogs can win at 2; Cats could win at 5. Winning comes first.
        assertEquals(2, new ComputerPlayer().chooseSmartSquare(board, Game.DOGS));
    }

    @Test
    void smartMoveBlocksTheOtherSide() {
        Board board = new Board();
        board.place(0, Game.CATS);
        board.place(1, Game.CATS);
        board.place(4, Game.DOGS);
        assertEquals(2, new ComputerPlayer().chooseSmartSquare(board, Game.DOGS));
    }
}
