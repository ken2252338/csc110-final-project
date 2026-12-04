// The 9 squares of the board. Places pieces and checks for a winner or a full board.
// It doesn't know whose turn it is; Game decides that.
public class Board {
    private String[] squares;   // each is "" (empty), Game.CATS or Game.DOGS

    public Board() {
        squares = new String[9];
        for (int i = 0; i < squares.length; i++) {
            squares[i] = "";
        }
    }

    public String getSquare(int square) {
        return squares[square];
    }

    public boolean isEmpty(int square) {
        return squares[square].equals("");
    }

    // Game checks that the move is legal before calling this.
    public void place(int square, String side) {
        squares[square] = side;
    }

    public boolean isFull() {
        for (int i = 0; i < squares.length; i++) {
            if (isEmpty(i)) {
                return false;
            }
        }
        return true;
    }

    // Returns Game.CATS, Game.DOGS, or "" if nobody has three in a row.
    public String getWinner() {
        int[] line = getWinningLine();
        if (line == null) {
            return "";
        }
        return squares[line[0]];
    }

    // The 3 square numbers of the winning line, or null if there is no winner.
    public int[] getWinningLine() {
        int[][] lines = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},   // rows
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},   // columns
            {0, 4, 8}, {2, 4, 6}               // diagonals
        };
        for (int[] line : lines) {
            if (!lineWinner(line[0], line[1], line[2]).equals("")) {
                return line;
            }
        }
        return null;
    }

    // The side in all three squares, or "" if they aren't all the same side.
    private String lineWinner(int a, int b, int c) {
        if (!isEmpty(a) && squares[a].equals(squares[b]) && squares[b].equals(squares[c])) {
            return squares[a];
        }
        return "";
    }

    // A new Board with the same pieces, so the computer can "try" a move without changing this one.
    public Board copy() {
        Board copy = new Board();
        for (int i = 0; i < squares.length; i++) {
            copy.place(i, squares[i]);
        }
        return copy;
    }
}
