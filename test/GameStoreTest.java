import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.File;
import org.junit.jupiter.api.Test;

// Save/load round trip. Uses folders inside out/ (deleted on every build), never the real data/ folder.
public class GameStoreTest {

    @Test
    void saveThenLoadKeepsHistoryCurrentGameAndStore() {
        Arcade arcade = new Arcade();
        arcade.addSampleRecords();
        arcade.findProfile("Kendra").wear(arcade.findItem("tophat"));
        arcade.startNewGame("Kendra", "Sam", Game.TWO_PLAYERS, "");
        arcade.playMove(4);
        arcade.playMove(0);
        GameStore store = new GameStore("out/test-data");
        store.save(arcade);

        Arcade loaded = store.load();
        assertEquals(7, loaded.getRecords().size());
        assertEquals("Kendra", loaded.getCurrentGame().getCatsName());
        assertEquals(2, loaded.getCurrentGame().getMoves().size());
        assertEquals(Game.CATS, loaded.getCurrentGame().getWhoseTurn());
        assertEquals("tophat", loaded.findProfile("kendra").getHatId());
    }

    @Test
    void missingFilesStartFresh() {
        new File("out/empty-folder").mkdirs();
        Arcade loaded = new GameStore("out/empty-folder").load();
        assertEquals(0, loaded.getRecords().size());
        assertNull(loaded.getCurrentGame());
    }
}
