import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.Timer;

// The Play tab: the status line, the board, and the side panel with a Level box per human player,
// the Game box (Play Again, Save Game), the Scoreboard and the sitting pets. It only shows what Arcade says;
// clicks go to the MainWindow.
// BEYOND CSC110: "extends JPanel" means a PlayPanel IS a Swing panel.
public class PlayPanel extends JPanel {
    private static final int SQUARE_SIZE = 130;

    private BoardPanel board;
    private JLabel status;
    private JLabel error;
    private JLabel savedNote;
    private JPanel levelBoxes;
    private JLabel gameInfo;
    private JLabel scoreboard;
    private JButton playAgain;
    private JButton saveButton;
    private PetsPanel pets;
    private Timer flashTimer;

    public PlayPanel(MainWindow window) {
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        status = Theme.makeLabel(" ", Font.BOLD, 20, Theme.DARK_GREEN);
        status.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        board = new BoardPanel(window, SQUARE_SIZE);
        error = Theme.makeLabel(" ", Font.BOLD, 14, Theme.ERROR);
        savedNote = Theme.makeLabel(" ", Font.PLAIN, 12, Theme.BUTTON_GREEN);
        playAgain = makeSideButton("Play Again");
        saveButton = makeSideButton("Save Game");
        // BEYOND CSC110: each lambda is the code that runs when that button is clicked.
        playAgain.addActionListener(e -> window.clickPlayAgain());
        saveButton.addActionListener(e -> window.clickSaveGame());
        // BEYOND CSC110: this Timer makes Play Again pulse gold while the game is over.
        flashTimer = new Timer(50, e -> flash());

        JPanel left = stack(Theme.PAGE);
        left.add(leftAligned(board));
        left.add(leftAligned(error));
        left.add(leftAligned(savedNote));
        add(status, BorderLayout.NORTH);
        add(left, BorderLayout.WEST);
        add(buildSide(), BorderLayout.CENTER);
    }

    private JButton makeSideButton(String text) {
        JButton button = Theme.makeButton(text);
        button.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return button;
    }

    private JPanel buildSide() {
        levelBoxes = stack(Theme.PAGE);
        gameInfo = Theme.makeLabel(" ", Font.PLAIN, 12, Theme.TEXT);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        buttons.setOpaque(false);
        buttons.add(playAgain);
        buttons.add(saveButton);
        JPanel gameContent = stack(Theme.LIGHT);
        gameContent.add(leftAligned(gameInfo));
        gameContent.add(leftAligned(buttons));
        JPanel gameBox = boxWith("Game", gameContent);
        scoreboard = Theme.makeLabel(" ", Font.PLAIN, 12, Theme.TEXT);

        JPanel boxes = stack(Theme.PAGE);
        boxes.add(leftAligned(levelBoxes));
        boxes.add(leftAligned(gameBox));
        boxes.add(leftAligned(boxWith("Scoreboard", scoreboard)));
        pets = new PetsPanel();
        JPanel side = new JPanel(new BorderLayout());
        side.setOpaque(false);
        side.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
        side.add(boxes, BorderLayout.NORTH);
        side.add(pets, BorderLayout.SOUTH);
        return side;
    }

    // BEYOND CSC110: BoxLayout stacks things top to bottom.
    private JPanel stack(Color background) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(background);
        return panel;
    }

    private JComponent leftAligned(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }

    private JPanel boxWith(String title, JComponent content) {
        JPanel box = Theme.makeBox(title);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(leftAligned(content));
        JPanel spaced = stack(Theme.PAGE);
        spaced.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        spaced.add(leftAligned(box));
        return spaced;
    }

    public void showError(String message) {
        if (message.equals("")) {
            message = " ";
        }
        error.setText(message);
    }

    public void showSaved() {
        savedNote.setText("Saved automatically");
    }

    // Redraws everything on this tab from the Arcade.
    public void refresh(Arcade arcade) {
        Game game = arcade.getCurrentGame();
        setFlashing(game != null && game.isOver());
        if (arcade.hasSavedGame() && !arcade.isGameInProgress()) {
            saveButton.setText("Resume Game");
        } else {
            saveButton.setText("Save Game");
        }
        if (game == null) {
            showNoGame(arcade);
            return;
        }
        PlayerProfile cats = arcade.findProfile(game.getCatsName());
        PlayerProfile dogs = arcade.findProfile(game.getDogsName());
        int size = board.getPictureSize();
        board.showBoard(game.getBoard(), game.getBoard().getWinningLine(),
                Pictures.avatarIcon(cats, Game.CATS, size), Pictures.avatarIcon(dogs, Game.DOGS, size));
        status.setText(statusText(game));
        gameInfo.setText("<html><b>Mode:</b> " + game.getMode() + "<br><b>Cats:</b> " + game.getCatsName()
                + "<br><b>Dogs:</b> " + game.getDogsName() + "<br><b>Moves:</b> " + game.getMoves().size() + "</html>");
        showLevelBoxes(arcade, game);
        scoreboard.setText(scoreboardText(arcade, game));
        pets.showPets(cats.getCatAvatarId(), cats.getHatId(), dogs.getDogAvatarId(), dogs.getHatId());
        revalidate();
        repaint();
    }

    private void showNoGame(Arcade arcade) {
        board.showBoard(new Board(), null, null, null);
        if (arcade.hasSavedGame()) {
            status.setText("Game saved. Click Menu to resume it.");
        } else {
            status.setText("Click Menu to start");
        }
        gameInfo.setText(" ");
        scoreboard.setText(" ");
        levelBoxes.removeAll();
        pets.showPets(PlayerProfile.DEFAULT_CAT, "", PlayerProfile.DEFAULT_DOG, "");
        revalidate();
        repaint();
    }

    // e.g. "Cats turn: Kendra", "Cats win! Kendra wins." or "It's a draw!"
    private String statusText(Game game) {
        String result = game.getResult();
        if (result.equals(Game.IN_PROGRESS)) {
            return game.getWhoseTurn() + " turn: " + game.getCurrentPlayerName();
        } else if (result.equals(Game.DRAW)) {
            return "It's a draw!";
        } else if (result.equals(Game.CATS_WIN)) {
            return "Cats win! " + game.getCatsName() + " wins.";
        }
        return "Dogs win! " + game.getDogsName() + " wins.";
    }

    // One Level box for each human player (Vs Computer: just one).
    private void showLevelBoxes(Arcade arcade, Game game) {
        levelBoxes.removeAll();
        String[] names = {game.getCatsName(), game.getDogsName()};
        for (String name : names) {
            if (!name.equals(Game.COMPUTER_NAME)) {
                levelBoxes.add(leftAligned(makeLevelBox(name, arcade.calculateLevel(name))));
            }
        }
    }

    private JPanel makeLevelBox(String name, PlayerLevel level) {
        String levelText = "Level " + level.getLevel();
        JProgressBar bar = new JProgressBar(0, 1);
        bar.setValue(1);   // a full bar at max level
        bar.setToolTipText("Max level");
        if (level.getLevel() == PlayerLevel.MAX_LEVEL) {
            levelText = levelText + " (max)";
        } else {
            bar.setMaximum(level.getWinsNeeded());
            bar.setValue(level.getProgress());
            bar.setToolTipText("Progress to level " + (level.getLevel() + 1));
        }
        bar.setForeground(Theme.BUTTON_GREEN);
        bar.setBackground(Theme.BAR_BACKGROUND);
        bar.setBorder(BorderFactory.createLineBorder(Theme.LIGHT_BORDER));
        bar.setPreferredSize(new Dimension(150, 14));
        JLabel label = Theme.makeLabel("<html><b>" + name + "</b>: " + levelText + "</html>", Font.PLAIN, 12, Theme.TEXT);
        JPanel content = stack(Theme.LIGHT);
        content.add(leftAligned(label));
        content.add(Box.createVerticalStrut(6));
        content.add(leftAligned(bar));
        return boxWith("Level", content);
    }

    private String scoreboardText(Arcade arcade, Game game) {
        String mode = game.getMode();
        String text = "<html><i>" + mode + " games only</i><br>"
                + game.getCatsName() + ": " + totalsText(arcade, game.getCatsName(), mode) + "<br>"
                + game.getDogsName() + ": " + totalsText(arcade, game.getDogsName(), mode)
                + "<br><b><font color='#a87a1f'>Coins</font></b>";
        String[] names = {game.getCatsName(), game.getDogsName()};
        for (String name : names) {
            if (!name.equals(Game.COMPUTER_NAME)) {
                text = text + "<br>" + name + ": " + arcade.getCoins(name) + " coins";
            }
        }
        return text + "</html>";
    }

    private String totalsText(Arcade arcade, String name, String mode) {
        PlayerTotals totals = arcade.findTotals(arcade.calculateTotals(mode), name);
        if (totals == null) {
            return "no games yet";
        }
        return totals.getWins() + " W / " + totals.getDraws() + " D / " + totals.getLosses() + " L";
    }

    private void setFlashing(boolean on) {
        if (on) {
            flashTimer.start();
        } else {
            flashTimer.stop();
            playAgain.setBackground(Theme.BUTTON_GREEN);
        }
    }

    // Slides the color green -> gold -> green every 1.4 seconds.
    private void flash() {
        double phase = (System.currentTimeMillis() % 1400) / 700.0;
        if (phase > 1) {
            phase = 2 - phase;
        }
        playAgain.setBackground(mix(Theme.BUTTON_GREEN, Theme.GOLD, phase));
    }

    private Color mix(Color from, Color to, double amount) {
        int red = (int) (from.getRed() + (to.getRed() - from.getRed()) * amount);
        int green = (int) (from.getGreen() + (to.getGreen() - from.getGreen()) * amount);
        int blue = (int) (from.getBlue() + (to.getBlue() - from.getBlue()) * amount);
        return new Color(red, green, blue);
    }
}
