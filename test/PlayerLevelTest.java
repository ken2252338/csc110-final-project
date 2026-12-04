import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

// Tests for levels: 10 net wins per level, losses never push progress below 0.
public class PlayerLevelTest {

    @Test
    void tenWinsLevelUpAndProgressStartsAgain() {
        PlayerLevel level = new PlayerLevel();
        for (int i = 0; i < 10; i++) {
            level.addResult(GameRecord.WIN);
        }
        assertEquals(2, level.getLevel());
        assertEquals(0, level.getProgress());
    }

    @Test
    void lossNeverGoesBelowZeroAndDrawChangesNothing() {
        PlayerLevel level = new PlayerLevel();
        level.addResult(GameRecord.LOSS);
        level.addResult(GameRecord.WIN);
        level.addResult(GameRecord.DRAW);
        assertEquals(1, level.getProgress());
        assertEquals(1, level.getLevel());
    }
}
