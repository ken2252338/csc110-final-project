// One move: which side (Cats or Dogs) took which square. Never changes after it is made.
public class Move {
    private String side;
    private int square;   // 0-8, left to right, top to bottom

    public Move(String side, int square) {
        this.side = side;
        this.square = square;
    }

    public String getSide() {
        return side;
    }

    public int getSquare() {
        return square;
    }

    // Shows squares as 1-9 for people, e.g. "Cats took square 5"
    public String toString() {
        return side + " took square " + (square + 1);
    }
}
