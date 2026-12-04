// One player's wins, draws and losses. Always built fresh from the game records by Arcade,
// never saved, so the numbers can't drift or count a game twice.
public class PlayerTotals {
    private String name;
    private int wins;
    private int draws;
    private int losses;

    public PlayerTotals(String name) {
        this.name = name;
        this.wins = 0;
        this.draws = 0;
        this.losses = 0;
    }

    // outcome is GameRecord.WIN, DRAW or LOSS
    public void addResult(String outcome) {
        if (outcome.equals(GameRecord.WIN)) {
            wins++;
        } else if (outcome.equals(GameRecord.DRAW)) {
            draws++;
        } else if (outcome.equals(GameRecord.LOSS)) {
            losses++;
        }
    }

    public String getName() {
        return name;
    }

    public int getWins() {
        return wins;
    }

    public int getDraws() {
        return draws;
    }

    public int getLosses() {
        return losses;
    }

    // e.g. "Kendra: 3 W / 1 D / 2 L"
    public String toString() {
        return name + ": " + wins + " W / " + draws + " D / " + losses + " L";
    }
}
