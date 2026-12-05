import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;

// Tests for the rules the Arcade manager enforces.
public class ArcadeTest {

    // Cats win on the top row: Cats 0, Dogs 3, Cats 1, Dogs 4, Cats 2.
    private void playCatsWin(Arcade arcade) {
        int[] squares = {0, 3, 1, 4, 2};
        for (int square : squares) {
            arcade.playMove(square);
        }
    }

    @Test
    void rejectsBlankAndDuplicateNames() {
        Arcade arcade = new Arcade();
        assertNotEquals("", arcade.checkNames("   ", "Sam", Game.TWO_PLAYERS, ""));
        assertNotEquals("", arcade.checkNames("Kendra", " kendra ", Game.TWO_PLAYERS, ""));
        assertEquals("", arcade.checkNames("Kendra", "Sam", Game.TWO_PLAYERS, ""));
    }

    @Test
    void rejectsHumanNamedComputer() {
        Arcade arcade = new Arcade();
        String message = arcade.startNewGame("computer", "Sam", Game.TWO_PLAYERS, "");
        assertNotEquals("", message);
        assertNull(arcade.getCurrentGame());
    }

    @Test
    void vsComputerNamesTheOtherSideComputer() {
        Arcade arcade = new Arcade();
        assertEquals("", arcade.startNewGame("  Kendra ", "", Game.VS_COMPUTER, Game.CATS));
        assertEquals("Kendra", arcade.getCurrentGame().getCatsName());
        assertEquals(Game.COMPUTER_NAME, arcade.getCurrentGame().getDogsName());
    }

    @Test
    void computerMovesFirstWhenItIsCatsAndAnswersEachHumanMove() {
        Arcade arcade = new Arcade();
        arcade.startNewGame("", "Kendra", Game.VS_COMPUTER, Game.DOGS);
        assertTrue(arcade.isComputersTurn());
        arcade.playComputerMove();
        assertEquals(1, arcade.getCurrentGame().getMoves().size());
        int empty = 0;
        while (!arcade.getCurrentGame().getBoard().isEmpty(empty)) {
            empty++;
        }
        assertEquals("", arcade.playMove(empty));
        arcade.playComputerMove();
        assertEquals(3, arcade.getCurrentGame().getMoves().size());
    }

    @Test
    void finishedGameIsRecordedExactlyOnce() {
        Arcade arcade = new Arcade();
        arcade.startNewGame("Kendra", "Sam", Game.TWO_PLAYERS, "");
        playCatsWin(arcade);
        assertNotEquals("", arcade.playMove(5));   // game over: refused
        assertEquals(1, arcade.getRecords().size());
        assertEquals(Game.CATS_WIN, arcade.getRecords().get(0).getResult());
    }

    @Test
    void abandonedGameIsNotRecorded() {
        Arcade arcade = new Arcade();
        arcade.startNewGame("Kendra", "Sam", Game.TWO_PLAYERS, "");
        arcade.playMove(4);
        arcade.startNewGame("Kendra", "Sam", Game.TWO_PLAYERS, "");
        assertEquals(0, arcade.getRecords().size());
        assertEquals(0, arcade.getCurrentGame().getMoves().size());
    }

    @Test
    void totalsCountOnlyGamesOfThatMode() {
        Arcade arcade = new Arcade();
        arcade.addSampleRecords();
        ArrayList<PlayerTotals> twoPlayers = arcade.calculateTotals(Game.TWO_PLAYERS);
        PlayerTotals kendra = arcade.findTotals(twoPlayers, "kendra");
        // Two Players samples for Kendra: win (Cats), draw, win (Dogs). Her Vs Computer win must NOT count here.
        assertEquals(2, kendra.getWins());
        assertEquals(1, kendra.getDraws());
        assertEquals(0, kendra.getLosses());
    }

    @Test
    void saveGameNeedsAMoveThenResumesTheSameGame() {
        Arcade arcade = new Arcade();
        arcade.startNewGame("Kendra", "Sam", Game.TWO_PLAYERS, "");
        assertNotEquals("", arcade.saveGame());
        arcade.playMove(4);
        assertEquals("", arcade.saveGame());
        assertNull(arcade.getCurrentGame());
        assertEquals("", arcade.resumeSavedGame());
        assertEquals(1, arcade.getCurrentGame().getMoves().size());
        assertFalse(arcade.hasSavedGame());
    }

    @Test
    void buyNeedsEnoughCoinsAndOnlyChangesThatPlayer() {
        Arcade arcade = new Arcade();
        assertNotEquals("", arcade.buy("Kendra", "tophat"));   // 0 coins
        arcade.startNewGame("Kendra", "Sam", Game.TWO_PLAYERS, "");
        playCatsWin(arcade);                                     // Kendra +5 coins
        assertEquals("", arcade.buy("Kendra", "tophat"));
        assertEquals(0, arcade.getCoins("Kendra"));
        assertTrue(arcade.owns("Kendra", arcade.findItem("tophat")));
        assertFalse(arcade.owns("Sam", arcade.findItem("tophat")));
    }

    @Test
    void knownNamesListsEachNameOnceWithoutComputer() {
        Arcade arcade = new Arcade();
        arcade.addSampleRecords();
        ArrayList<String> names = arcade.knownNames();
        assertEquals(4, names.size());   // Kendra, Sam, Priya, Marcus
        assertFalse(names.contains(Game.COMPUTER_NAME));
    }

    @Test
    void sampleGamesAreOnlyAddedOnce() {
        Arcade arcade = new Arcade();
        assertEquals("", arcade.addSampleRecords());
        int coins = arcade.getCoins("Kendra");
        assertNotEquals("", arcade.addSampleRecords());   // second click: already loaded
        assertEquals(7, arcade.getRecords().size());
        assertEquals(coins, arcade.getCoins("Kendra"));
    }
}
