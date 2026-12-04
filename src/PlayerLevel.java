// One player's level (1-5) and progress toward the next level, from games in both modes.
// The same level sets how smart the computer plays. Built fresh from the records, never saved.
public class PlayerLevel {
    public static final int MAX_LEVEL = 5;
    // WINS_NEEDED[level] = progress needed to leave that level (index 0 is not used)
    public static final int[] WINS_NEEDED = {0, 10, 10, 10, 10};

    private int level;
    private int progress;

    public PlayerLevel() {
        this.level = 1;
        this.progress = 0;
    }

    // Win: +1 progress (level up at WINS_NEEDED). Loss: -1, never below 0. Draw: nothing.
    public void addResult(String outcome) {
        if (level == MAX_LEVEL) {
            return;
        }
        if (outcome.equals(GameRecord.WIN)) {
            progress++;
            if (progress >= WINS_NEEDED[level]) {
                level++;
                progress = 0;
            }
        } else if (outcome.equals(GameRecord.LOSS) && progress > 0) {
            progress--;
        }
    }

    // The progress bar's maximum; 0 at the top level.
    public int getWinsNeeded() {
        if (level == MAX_LEVEL) {
            return 0;
        }
        return WINS_NEEDED[level];
    }

    public int getLevel() {
        return level;
    }

    public int getProgress() {
        return progress;
    }
}
