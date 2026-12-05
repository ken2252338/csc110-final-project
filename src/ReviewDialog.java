import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;

// Replays one finished game: a small board that can't be clicked, Previous / Next buttons that step
// through the moves (using GameRecord.boardAfter), and the list of moves with the current one highlighted.
// BEYOND CSC110: "extends JDialog" means a ReviewDialog IS a pop-up Swing window.
public class ReviewDialog extends JDialog {
    private static final int SQUARE_SIZE = 56;

    private GameRecord record;
    private int movesShown;
    private BoardPanel board;
    private JLabel stepLabel;
    private JList<String> moveList;
    private ImageIcon catsPicture;
    private ImageIcon dogsPicture;

    public ReviewDialog(MainWindow owner, Arcade arcade, GameRecord record) {
        super(owner, "Review Game", true);
        this.record = record;
        this.movesShown = 0;
        this.board = new BoardPanel(null, SQUARE_SIZE);
        int size = board.getPictureSize();
        this.catsPicture = Pictures.avatarIcon(arcade.findProfile(record.getCatsName()), Game.CATS, size);
        this.dogsPicture = Pictures.avatarIcon(arcade.findProfile(record.getDogsName()), Game.DOGS, size);
        this.stepLabel = new JLabel(" ");
        this.moveList = new JList<String>(movesText());
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);   // only Close closes it
        add(buildContent());
        pack();
        setLocationRelativeTo(owner);
        showStep();
    }

    private DefaultListModel<String> movesText() {
        DefaultListModel<String> lines = new DefaultListModel<String>();
        ArrayList<Move> moves = record.getMoves();
        for (int i = 0; i < moves.size(); i++) {
            lines.addElement((i + 1) + ". " + moves.get(i).toString());
        }
        return lines;
    }

    private JPanel buildContent() {
        JLabel title = Theme.makeLabel(record.getCatsName() + " (Cats) vs " + record.getDogsName() + " (Dogs) — "
                + record.getMode() + " — " + record.getResult(), Font.BOLD, 14, Theme.TEXT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        JButton previous = Theme.makeButton("< Previous");
        JButton next = Theme.makeButton("Next >");
        JButton close = Theme.makeButton("Close");
        // BEYOND CSC110: each lambda is the code that runs when that button is clicked.
        previous.addActionListener(e -> stepBy(-1));
        next.addActionListener(e -> stepBy(1));
        close.addActionListener(e -> dispose());
        JPanel stepButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        stepButtons.setOpaque(false);
        stepButtons.add(previous);
        stepButtons.add(next);
        JPanel left = new JPanel(new BorderLayout(0, 6));
        left.setOpaque(false);
        left.add(board, BorderLayout.NORTH);
        left.add(stepLabel, BorderLayout.CENTER);
        left.add(stepButtons, BorderLayout.SOUTH);
        return layout(title, left, close);
    }

    private JPanel layout(JLabel title, JPanel left, JButton close) {
        moveList.setBackground(Theme.PAGE);
        moveList.setSelectionBackground(Theme.SELECTED_ROW);
        moveList.setSelectionForeground(Theme.TEXT);
        moveList.setFocusable(false);
        JScrollPane scroll = new JScrollPane(moveList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
        right.add(Theme.makeLabel("Moves", Font.BOLD, 14, Theme.TEXT), BorderLayout.NORTH);
        right.add(scroll, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
        bottom.setOpaque(false);
        bottom.add(close);
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.PAGE);
        content.setBorder(BorderFactory.createEmptyBorder(14, 14, 4, 14));
        content.add(title, BorderLayout.NORTH);
        content.add(left, BorderLayout.WEST);
        content.add(right, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        return content;
    }

    // Moves forward or back one move, staying between 0 and the number of moves.
    private void stepBy(int change) {
        movesShown = movesShown + change;
        if (movesShown < 0) {
            movesShown = 0;
        }
        if (movesShown > record.getMoves().size()) {
            movesShown = record.getMoves().size();
        }
        showStep();
    }

    private void showStep() {
        Board shown = record.boardAfter(movesShown);
        int[] winningLine = null;
        if (movesShown == record.getMoves().size()) {
            winningLine = shown.getWinningLine();
        }
        board.showBoard(shown, winningLine, catsPicture, dogsPicture);
        stepLabel.setText("Move " + movesShown + " of " + record.getMoves().size());
        if (movesShown == 0) {
            moveList.clearSelection();
        } else {
            moveList.setSelectedIndex(movesShown - 1);
            moveList.ensureIndexIsVisible(movesShown - 1);
        }
    }
}
