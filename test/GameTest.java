import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

// Tests the game rules in Game and Board: taken squares, wins, draws, and turns.
public class GameTest {

    @Test
    void rejectsTakenSquare() {
        Game game = new Game("Kendra", "Sam", Game.TWO_PLAYERS);
        assertEquals("", game.tryMove(4));
        assertNotEquals("", game.tryMove(4));          // Dogs try the same square
        assertEquals(Game.DOGS, game.getWhoseTurn());  // still Dogs' turn
        assertEquals(1, game.getMoves().size());
    }

    @Test
    void catsWinOnDiagonal() {
        Game game = new Game("Kendra", "Sam", Game.TWO_PLAYERS);
        int[] squares = {0, 1, 4, 2, 8};   // Cats: 0, 4, 8 (diagonal)
        for (int square : squares) {
            game.tryMove(square);
        }
        assertEquals(Game.CATS_WIN, game.getResult());
        assertEquals(true, game.isOver());
    }

    @Test
    void fullBoardWithNoWinnerIsDraw() {
        Game game = new Game("Kendra", "Sam", Game.TWO_PLAYERS);
        int[] squares = {4, 0, 8, 2, 1, 7, 6, 3, 5};
        for (int square : squares) {
            game.tryMove(square);
        }
        assertEquals(Game.DRAW, game.getResult());
        assertNotEquals("", game.tryMove(0));   // no moves after the game is over
    }
}
