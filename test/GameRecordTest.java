import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;

// Tests for filtering, results and replaying a finished game.
public class GameRecordTest {

    private GameRecord kendraBeatsSam() {
        ArrayList<Move> moves = new ArrayList<Move>();
        moves.add(new Move(Game.CATS, 0));
        moves.add(new Move(Game.DOGS, 4));
        return new GameRecord("Kendra", "Sam", Game.TWO_PLAYERS, Game.CATS_WIN, moves);
    }

    @Test
    void filterNeedsNameStartAndMode() {
        GameRecord record = kendraBeatsSam();
        assertTrue(record.matches("ke", Arcade.ALL_MODES));
        assertTrue(record.matches("", Game.TWO_PLAYERS));
        assertFalse(record.matches("ke", Game.VS_COMPUTER));
        assertFalse(record.matches("Priya", Arcade.ALL_MODES));
    }

    @Test
    void resultIsWinForWinnerAndLossForOther() {
        GameRecord record = kendraBeatsSam();
        assertEquals(GameRecord.WIN, record.getResultFor("kendra"));
        assertEquals(GameRecord.LOSS, record.getResultFor("Sam"));
    }

    @Test
    void boardAfterReplaysOnlyThatManyMoves() {
        Board board = kendraBeatsSam().boardAfter(1);
        assertEquals(Game.CATS, board.getSquare(0));
        assertTrue(board.isEmpty(4));
    }
}
