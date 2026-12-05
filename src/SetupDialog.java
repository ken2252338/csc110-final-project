import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

// The New Game dialog. Step 1: choose the mode (or resume the saved game, or go to the Store).
// Step 2: type or pick names (and, in Vs Computer, choose Cats or Dogs). Start asks the Arcade to start
// the game and shows its error message if there is one.
// BEYOND CSC110: "extends JDialog" means a SetupDialog IS a pop-up Swing window.
public class SetupDialog extends JDialog {
    private Arcade arcade;
    private String mode;
    private boolean gameStarted;
    private boolean storeWanted;
    private JPanel steps;      // holds whichever step is showing
    private JPanel modeStep;
    private JPanel nameStep;
    private JLabel modeLabel;
    private JPanel sideRow;
    private JComboBox<String> sideBox;
    private JComboBox<String> catsBox;
    private JComboBox<String> dogsBox;
    private JLabel levelNote;
    private JLabel error;

    public SetupDialog(MainWindow owner, Arcade arcade) {
        // BEYOND CSC110: "true" makes the dialog modal: the main window waits until it closes.
        super(owner, "New Game", true);
        this.arcade = arcade;
        this.mode = Game.TWO_PLAYERS;
        this.gameStarted = false;
        this.storeWanted = false;
        JPanel content = column();
        content.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        if (arcade.hasUnfinishedGame()) {
            Game game = arcade.getCurrentGame();
            content.add(note("You have an unfinished game: <b>" + game.getCatsName() + " vs " + game.getDogsName()
                    + "</b>.<br>Click Cancel to keep playing it."));
        }
        modeStep = buildModeStep();
        nameStep = buildNameStep();
        steps = new JPanel(new BorderLayout());
        steps.setOpaque(false);
        steps.add(modeStep, BorderLayout.CENTER);
        alignLeft(steps);
        content.add(steps);
        add(content);
        pack();
        setLocationRelativeTo(owner);
    }

    // ---------- Small layout helpers ----------

    // BEYOND CSC110: BoxLayout stacks things top to bottom.
    private JPanel column() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Theme.PAGE);
        return panel;
    }

    private JPanel row() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        row.setOpaque(false);
        alignLeft(row);
        return row;
    }

    private void alignLeft(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private JLabel note(String html) {
        JLabel label = Theme.makeLabel("<html>" + html + "</html>", Font.PLAIN, 12, Theme.GRAY_NOTE);
        alignLeft(label);
        return label;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = Theme.makeLabel(text, Font.PLAIN, 14, Theme.TEXT);
        alignLeft(label);
        label.setBorder(BorderFactory.createEmptyBorder(8, 0, 2, 0));
        return label;
    }

    // ---------- Step 1 ----------

    private JPanel buildModeStep() {
        JPanel panel = column();
        if (arcade.hasSavedGame()) {
            Game saved = arcade.getSavedGame();
            panel.add(note("Saved game: <b>" + saved.getCatsName() + " vs " + saved.getDogsName() + "</b> ("
                    + saved.getMode() + ", " + saved.getMoves().size() + " moves)"));
            JButton resume = Theme.makeButton("Resume saved game");
            // BEYOND CSC110: this lambda is the code that runs when that button is clicked.
            resume.addActionListener(e -> resume());
            JPanel resumeRow = row();
            resumeRow.add(resume);
            panel.add(resumeRow);
        }
        JLabel question = Theme.makeLabel("How do you want to play?", Font.PLAIN, 14, Theme.TEXT);
        alignLeft(question);
        panel.add(question);
        JButton twoPlayers = Theme.makeButton(Game.TWO_PLAYERS);
        JButton vsComputer = Theme.makeButton(Game.VS_COMPUTER);
        JButton store = Theme.makeButton("Go to Store");
        JButton cancel = Theme.makeButton("Cancel");
        // BEYOND CSC110: each lambda is the code that runs when that button is clicked.
        twoPlayers.addActionListener(e -> chooseMode(Game.TWO_PLAYERS));
        vsComputer.addActionListener(e -> chooseMode(Game.VS_COMPUTER));
        store.addActionListener(e -> goToStore());
        cancel.addActionListener(e -> dispose());
        JPanel modeRow = row();
        modeRow.add(twoPlayers);
        modeRow.add(vsComputer);
        JPanel otherRow = row();
        otherRow.add(store);
        otherRow.add(cancel);
        panel.add(modeRow);
        panel.add(otherRow);
        return panel;
    }

    // ---------- Step 2 ----------

    private JPanel buildNameStep() {
        JPanel panel = column();
        modeLabel = Theme.makeLabel(" ", Font.BOLD, 14, Theme.TEXT);
        alignLeft(modeLabel);
        sideBox = new JComboBox<String>(new String[] {Game.CATS, Game.DOGS});
        // BEYOND CSC110: this lambda runs when the player picks Cats or Dogs.
        sideBox.addActionListener(e -> modeChanged());
        sideRow = column();
        sideRow.add(fieldLabel("You play as"));
        alignLeft(sideBox);
        sideRow.add(sideBox);
        catsBox = nameBox();
        dogsBox = nameBox();
        levelNote = note(" ");
        error = Theme.makeLabel(" ", Font.BOLD, 14, Theme.ERROR);
        alignLeft(error);
        panel.add(modeLabel);
        alignLeft(sideRow);
        panel.add(sideRow);
        panel.add(fieldLabel("Cats player (moves first)"));
        panel.add(catsBox);
        panel.add(fieldLabel("Dogs player"));
        panel.add(dogsBox);
        panel.add(levelNote);
        panel.add(error);
        panel.add(nameButtons());
        return panel;
    }

    // A box you can type a name into, or pick a saved name from its list.
    private JComboBox<String> nameBox() {
        JComboBox<String> box = new JComboBox<String>();
        box.setEditable(true);
        for (String name : arcade.knownNames()) {
            box.addItem(name);
        }
        box.setSelectedItem("");
        box.setMaximumSize(new Dimension(220, 28));
        box.setPreferredSize(new Dimension(220, 28));
        // BEYOND CSC110: this lambda runs when a name is picked from the drop-down list.
        box.addActionListener(e -> showLevelNote());
        // BEYOND CSC110: an object whose keyReleased method runs after each key typed in the box.
        box.getEditor().getEditorComponent().addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                if (isTypingKey(e.getKeyCode())) {
                    showSuggestions(box);
                }
                showLevelNote();
            }
        });
        alignLeft(box);
        return box;
    }

    // Arrow keys, Enter and Escape move through or close the list; they shouldn't rebuild it.
    private boolean isTypingKey(int keyCode) {
        return keyCode != KeyEvent.VK_UP && keyCode != KeyEvent.VK_DOWN
                && keyCode != KeyEvent.VK_ENTER && keyCode != KeyEvent.VK_ESCAPE;
    }

    // Fills the drop-down with the saved names that start with what was typed ("ke" -> Kendra)
    // and opens it, so players can see they are continuing their old name. Nothing typed = no list.
    private void showSuggestions(JComboBox<String> box) {
        JTextField editor = (JTextField) box.getEditor().getEditorComponent();
        String typed = editor.getText();
        String start = typed.trim().toLowerCase();
        box.removeAllItems();
        for (String name : arcade.knownNames()) {
            String lower = name.toLowerCase();
            if (lower.startsWith(start) && !lower.equals(start)) {
                box.addItem(name);
            }
        }
        editor.setText(typed);   // changing the list can change the box's text, so put the typing back
        box.hidePopup();
        if (!start.equals("") && box.getItemCount() > 0) {
            box.showPopup();     // reopening makes the list the right size
        }
    }

    private JPanel nameButtons() {
        JButton back = Theme.makeButton("< Back");
        JButton start = Theme.makeButton("Start");
        JButton cancel = Theme.makeButton("Cancel");
        // BEYOND CSC110: each lambda is the code that runs when that button is clicked.
        back.addActionListener(e -> showStep(modeStep));
        start.addActionListener(e -> start());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = row();
        buttons.add(back);
        buttons.add(start);
        buttons.add(cancel);
        return buttons;
    }

    // ---------- What the buttons do ----------

    private void chooseMode(String chosenMode) {
        mode = chosenMode;
        modeLabel.setText("Mode: " + mode);
        catsBox.setSelectedItem("");
        dogsBox.setSelectedItem("");
        error.setText(" ");
        modeChanged();
        showStep(nameStep);
    }

    // In Vs Computer, the side the human didn't pick is locked to "Computer".
    private void modeChanged() {
        boolean vsComputer = mode.equals(Game.VS_COMPUTER);
        String humanSide = (String) sideBox.getSelectedItem();
        sideRow.setVisible(vsComputer);
        lockIfComputer(catsBox, vsComputer && !humanSide.equals(Game.CATS));
        lockIfComputer(dogsBox, vsComputer && !humanSide.equals(Game.DOGS));
        showLevelNote();
        pack();
    }

    private void lockIfComputer(JComboBox<String> box, boolean isComputerBox) {
        box.setEnabled(!isComputerBox);
        if (isComputerBox) {
            box.setSelectedItem(Game.COMPUTER_NAME);
        } else if (textOf(box).equals(Game.COMPUTER_NAME)) {
            box.setSelectedItem("");
        }
    }

    private String textOf(JComboBox<String> box) {
        return ((String) box.getEditor().getItem()).trim();
    }

    // e.g. "Kendra: Level 2 · Sam: Level 1" under the name boxes.
    private void showLevelNote() {
        String text = "";
        String[] names = {textOf(catsBox), textOf(dogsBox)};
        for (String name : names) {
            if (!name.equals("") && !name.equalsIgnoreCase(Game.COMPUTER_NAME)) {
                if (!text.equals("")) {
                    text = text + " · ";
                }
                text = text + name + ": " + levelText(arcade.calculateLevel(name));
            }
        }
        levelNote.setText("<html>" + text + "&nbsp;</html>");
    }

    private String levelText(PlayerLevel level) {
        if (level.getLevel() == PlayerLevel.MAX_LEVEL) {
            return "Level " + level.getLevel() + " (max)";
        }
        return "Level " + level.getLevel();
    }

    private void start() {
        String humanSide = (String) sideBox.getSelectedItem();
        String message = arcade.startNewGame(textOf(catsBox), textOf(dogsBox), mode, humanSide);
        if (message.equals("")) {
            gameStarted = true;
            dispose();
        } else {
            error.setText(message);
        }
    }

    private void resume() {
        arcade.resumeSavedGame();
        gameStarted = true;
        dispose();
    }

    private void goToStore() {
        storeWanted = true;
        dispose();
    }

    // Swaps which step is in the dialog, then resizes the dialog to fit it.
    private void showStep(JPanel step) {
        steps.removeAll();
        steps.add(step, BorderLayout.CENTER);
        pack();
        repaint();
    }

    // ---------- Read by MainWindow after the dialog closes ----------

    public boolean wasGameStarted() {
        return gameStarted;
    }

    public boolean wasStoreWanted() {
        return storeWanted;
    }
}
