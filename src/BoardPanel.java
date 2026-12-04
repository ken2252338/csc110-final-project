import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;

// The 3x3 board on screen: nine squares that show each side's avatar picture.
// On the Play tab a click tells the MainWindow which square (0-8); in Review the board can't be clicked.
// It never checks rules itself.
// BEYOND CSC110: "extends JPanel" means a BoardPanel IS a Swing panel, with extra code of our own.
public class BoardPanel extends JPanel {
    private JButton[] squares;
    private String[] shownSides;   // what each square shows right now: "", Game.CATS or Game.DOGS
    private MainWindow window;     // null = review board (look, don't touch)
    private int squareSize;

    public BoardPanel(MainWindow window, int squareSize) {
        this.window = window;
        this.squareSize = squareSize;
        this.squares = new JButton[9];
        this.shownSides = new String[9];
        // BEYOND CSC110: GridLayout lays the squares out in 3 rows of 3, with 6-pixel gaps.
        setLayout(new GridLayout(3, 3, 6, 6));
        setBackground(Theme.BUTTON_GREEN);
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        for (int i = 0; i < 9; i++) {
            shownSides[i] = "";
            squares[i] = makeSquare(i);
            add(squares[i]);
        }
        int boardSize = squareSize * 3 + 6 * 2 + 12;
        setPreferredSize(new Dimension(boardSize, boardSize));
        setMaximumSize(new Dimension(boardSize, boardSize));
    }

    private JButton makeSquare(int square) {
        JButton button = new JButton();
        button.setBackground(Theme.LIGHT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder());
        if (window == null) {
            button.setEnabled(false);
            return button;
        }
        // BEYOND CSC110: this "lambda" is the code that runs when the square is clicked.
        button.addActionListener(e -> window.squareClicked(square));
        // BEYOND CSC110: an object whose methods run when the mouse moves onto / off the square.
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (shownSides[square].equals("")) {
                    button.setBackground(Theme.HOVER_SQUARE);
                }
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(colorFor(shownSides[square]));
            }
        });
        return button;
    }

    // Shows a board. winningLine is the 3 winning squares (gold outline) or null.
    public void showBoard(Board board, int[] winningLine, ImageIcon catsPicture, ImageIcon dogsPicture) {
        for (int i = 0; i < 9; i++) {
            String side = board.getSquare(i);
            shownSides[i] = side;
            ImageIcon picture = null;
            if (side.equals(Game.CATS)) {
                picture = catsPicture;
            } else if (side.equals(Game.DOGS)) {
                picture = dogsPicture;
            }
            squares[i].setIcon(picture);
            squares[i].setDisabledIcon(picture);   // review board: keep the colors, not grayed out
            squares[i].setBackground(colorFor(side));
            squares[i].setBorder(BorderFactory.createEmptyBorder());
        }
        if (winningLine != null) {
            for (int square : winningLine) {
                squares[square].setBorder(BorderFactory.createLineBorder(Theme.GOLD, 5));
            }
        }
    }

    // The size of picture that fits a square (85% of it, like the prototype).
    public int getPictureSize() {
        return squareSize * 85 / 100;
    }

    private Color colorFor(String side) {
        if (side.equals(Game.CATS)) {
            return Theme.CATS_SQUARE;
        } else if (side.equals(Game.DOGS)) {
            return Theme.DOGS_SQUARE;
        }
        return Theme.LIGHT;
    }
}
