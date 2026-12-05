import java.util.ArrayList;

// A finished game in the history: names, mode, result and every move.
// Answers questions for filtering, totals and review. Never changes after it is made.
public class GameRecord {
    public static final String WIN = "Win";
    public static final String DRAW = "Draw";
    public static final String LOSS = "Loss";

    private String catsName;
    private String dogsName;
    private String mode;
    private String result;
    private ArrayList<Move> moves;

    public GameRecord(String catsName, String dogsName, String mode, String result, ArrayList<Move> moves) {
        this.catsName = catsName;
        this.dogsName = dogsName;
        this.mode = mode;
        this.result = result;
        this.moves = moves;
    }

    // True if either player has this name (capitals don't matter).
    public boolean hasPlayer(String name) {
        return catsName.equalsIgnoreCase(name.trim()) || dogsName.equalsIgnoreCase(name.trim());
    }

    // Filter test: a player's name starts with nameStart (blank = any player) AND the mode matches ("All" = any).
    public boolean matches(String nameStart, String modeFilter) {
        String start = nameStart.trim().toLowerCase();
        boolean nameOk = catsName.toLowerCase().startsWith(start) || dogsName.toLowerCase().startsWith(start);
        boolean modeOk = modeFilter.equals(Arcade.ALL_MODES) || modeFilter.equals(mode);
        return nameOk && modeOk;
    }

    // "Win", "Draw" or "Loss" for the player with this name.
    public String getResultFor(String name) {
        if (result.equals(Game.DRAW)) {
            return DRAW;
        }
        boolean isCats = catsName.equalsIgnoreCase(name.trim());
        boolean catsWon = result.equals(Game.CATS_WIN);
        if (isCats == catsWon) {
            return WIN;
        }
        return LOSS;
    }

    // A new board with only the first moveCount moves played (for Review).
    public Board boardAfter(int moveCount) {
        Board board = new Board();
        for (int i = 0; i < moveCount && i < moves.size(); i++) {
            Move move = moves.get(i);
            board.place(move.getSquare(), move.getSide());
        }
        return board;
    }

    // True if the other record has the same players, mode, result and squares in the same order.
    public boolean isSameGameAs(GameRecord other) {
        if (!catsName.equals(other.getCatsName()) || !dogsName.equals(other.getDogsName())) {
            return false;
        }
        if (!mode.equals(other.getMode()) || !result.equals(other.getResult())) {
            return false;
        }
        ArrayList<Move> otherMoves = other.getMoves();
        if (moves.size() != otherMoves.size()) {
            return false;
        }
        for (int i = 0; i < moves.size(); i++) {
            if (moves.get(i).getSquare() != otherMoves.get(i).getSquare()) {
                return false;
            }
        }
        return true;
    }

    public String getCatsName() {
        return catsName;
    }

    public String getDogsName() {
        return dogsName;
    }

    public String getMode() {
        return mode;
    }

    public String getResult() {
        return result;
    }

    public ArrayList<Move> getMoves() {
        return moves;
    }
}
