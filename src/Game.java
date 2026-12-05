import java.util.ArrayList;

// One game being played: the two players, the mode, the moves so far and the board.
// Decides whose turn it is, rejects illegal moves, and notices when the game is won or drawn.
public class Game {
    // BEYOND CSC110: "public static final" makes a constant that every class can use, like Game.CATS. It never changes.
    public static final String CATS = "Cats";
    public static final String DOGS = "Dogs";
    public static final String TWO_PLAYERS = "Two Players";
    public static final String VS_COMPUTER = "Vs Computer";
    public static final String CATS_WIN = "Cats win";
    public static final String DOGS_WIN = "Dogs win";
    public static final String DRAW = "Draw";
    public static final String IN_PROGRESS = "In progress";
    public static final String COMPUTER_NAME = "Computer";

    private String catsName;
    private String dogsName;
    private String mode;
    private ArrayList<Move> moves;
    private Board board;
    private String result;

    // Names are already checked by Arcade before a Game is made.
    public Game(String catsName, String dogsName, String mode) {
        this.catsName = catsName;
        this.dogsName = dogsName;
        this.mode = mode;
        this.moves = new ArrayList<Move>();
        this.board = new Board();
        this.result = IN_PROGRESS;
    }

    // Cats always go first, so an even number of moves means it's Cats' turn.
    public String getWhoseTurn() {
        if (moves.size() % 2 == 0) {
            return CATS;
        }
        return DOGS;
    }

    public String getCurrentPlayerName() {
        if (getWhoseTurn().equals(CATS)) {
            return catsName;
        }
        return dogsName;
    }

    // Makes the move and returns "", or returns an error message and changes nothing.
    public String tryMove(int square) {
        if (isOver()) {
            return "The game is over. Click Play Again, or Menu to change players.";
        }
        if (square < 0 || square > 8) {
            return "That isn't a square on the board.";
        }
        if (!board.isEmpty(square)) {
            return "That square is taken. Pick an empty square.";
        }
        String side = getWhoseTurn();
        board.place(square, side);
        moves.add(new Move(side, square));
        updateResult();
        return "";
    }

    private void updateResult() {
        String winner = board.getWinner();
        if (winner.equals(CATS)) {
            result = CATS_WIN;
        } else if (winner.equals(DOGS)) {
            result = DOGS_WIN;
        } else if (board.isFull()) {
            result = DRAW;
        }
    }

    public boolean isOver() {
        return !result.equals(IN_PROGRESS);
    }

    // A history record of this finished game. The move list is copied so the record never changes.
    public GameRecord toRecord() {
        ArrayList<Move> movesCopy = new ArrayList<Move>(moves);
        return new GameRecord(catsName, dogsName, mode, result, movesCopy);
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

    public ArrayList<Move> getMoves() {
        return moves;
    }

    public Board getBoard() {
        return board;
    }

    public String getResult() {
        return result;
    }
}
