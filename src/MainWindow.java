import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;

// The main window: the big title, the Play / Statistics / Store tabs and the Menu button.
// It passes clicks to the Arcade, saves after every change, and shows pop-ups. All rules live in the model.
// BEYOND CSC110: "extends JFrame" means a MainWindow IS a Swing window, with extra code of our own.
public class MainWindow extends JFrame {
    private Arcade arcade;
    private GameStore store;
    private JButton playTab;
    private JButton statisticsTab;
    private JButton storeTab;
    private JPanel pages;
    private PlayPanel playPanel;
    private StatisticsPanel statisticsPanel;
    private StorePanel storePanel;
    private Overlay overlay;
    private Timer computerTimer;
    private int catsLevelBefore;   // levels when the last move started, to spot a "Level Up!"
    private int dogsLevelBefore;

    public MainWindow(Arcade arcade, GameStore store) {
        super("Tic-Tac-Toe");
        this.arcade = arcade;
        this.store = store;
        this.playPanel = new PlayPanel(this);
        this.statisticsPanel = new StatisticsPanel(this, arcade);
        this.storePanel = new StorePanel(this, arcade);
        this.overlay = new Overlay();
        setGlassPane(overlay);
        // BEYOND CSC110: a one-time Timer: the computer "thinks" for half a second before it moves.
        this.computerTimer = new Timer(500, e -> computerMove());
        computerTimer.setRepeats(false);
        setContentPane(buildContent());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        showTab("play");
        if (arcade.isComputersTurn()) {
            computerTimer.start();
        }
    }

    private JPanel buildContent() {
        // BEYOND CSC110: CardLayout shows one page (tab) at a time.
        pages = new JPanel(new CardLayout());
        pages.add(playPanel, "play");
        pages.add(statisticsPanel, "statistics");
        JScrollPane storeScroll = new JScrollPane(storePanel);
        storeScroll.setBorder(BorderFactory.createEmptyBorder());
        storeScroll.getVerticalScrollBar().setUnitIncrement(16);
        storeScroll.setPreferredSize(new Dimension(700, 400));
        pages.add(storeScroll, "store");
        JPanel header = new JPanel(new BorderLayout());
        header.add(new TitlePanel(), BorderLayout.NORTH);
        header.add(buildTabBar(), BorderLayout.SOUTH);
        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createLineBorder(Theme.TITLE_GREEN, 2));
        content.add(header, BorderLayout.NORTH);
        content.add(pages, BorderLayout.CENTER);
        return content;
    }

    private JPanel buildTabBar() {
        playTab = Theme.makeTab("Play", 14);
        statisticsTab = Theme.makeTab("Statistics", 14);
        storeTab = Theme.makeTab("Store", 14);
        // BEYOND CSC110: each lambda is the code that runs when that button is clicked.
        playTab.addActionListener(e -> showTab("play"));
        statisticsTab.addActionListener(e -> showTab("statistics"));
        storeTab.addActionListener(e -> showTab("store"));
        JButton menu = Theme.makeButton("Menu");
        menu.addActionListener(e -> clickMenu());
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        tabs.setOpaque(false);
        tabs.add(playTab);
        tabs.add(statisticsTab);
        tabs.add(storeTab);
        JPanel menuHolder = new JPanel(new BorderLayout());
        menuHolder.setOpaque(false);
        menuHolder.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        menuHolder.add(menu, BorderLayout.CENTER);
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.TAB_BAR);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.BUTTON_GREEN),
                BorderFactory.createEmptyBorder(8, 4, 0, 8)));
        bar.add(tabs, BorderLayout.WEST);
        bar.add(menuHolder, BorderLayout.EAST);
        return bar;
    }

    // ---------- Tabs ----------

    // The Store is closed during a game and while a game is saved (prices could change mid-game).
    public void showTab(String name) {
        if (name.equals("store") && arcade.isGameInProgress()) {
            overlay.showNote("You can't access the Store until you finish this game.");
            return;
        }
        if (name.equals("store") && arcade.hasSavedGame()) {
            overlay.showNote("You can't access the Store until you finish your saved game.");
            return;
        }
        CardLayout layout = (CardLayout) pages.getLayout();
        layout.show(pages, name);
        Theme.setTabActive(playTab, name.equals("play"));
        Theme.setTabActive(statisticsTab, name.equals("statistics"));
        Theme.setTabActive(storeTab, name.equals("store"));
        storePanel.clearMessages();
        if (name.equals("store")) {
            storePanel.refresh();
        }
        refreshAll();
    }

    // Redraws the Play and Statistics tabs (the pets wear the current players' looks on both).
    private void refreshAll() {
        playPanel.refresh(arcade);
        statisticsPanel.refresh();
        Game game = arcade.getCurrentGame();
        if (game == null) {
            statisticsPanel.showPets(PlayerProfile.DEFAULT_CAT, "", PlayerProfile.DEFAULT_DOG, "");
        } else {
            PlayerProfile cats = arcade.findProfile(game.getCatsName());
            PlayerProfile dogs = arcade.findProfile(game.getDogsName());
            statisticsPanel.showPets(cats.getCatAvatarId(), cats.getHatId(), dogs.getDogAvatarId(), dogs.getHatId());
        }
    }

    public void saveAll() {
        store.save(arcade);
        playPanel.showSaved();
    }

    // ---------- Menu, Play Again, Save Game ----------

    public void clickMenu() {
        if (confirmThrowAway()) {
            openSetup();
        }
    }

    // True if there is no unfinished game, or the player says "Yes" to throwing it away.
    private boolean confirmThrowAway() {
        if (!arcade.hasUnfinishedGame()) {
            return true;
        }
        String[] choices = {"Yes, start new game", "No, keep playing"};
        int answer = JOptionPane.showOptionDialog(this,
                "<html>This game isn't finished. Start a new game?<br>"
                + "The current game will be thrown away and <b>not</b> recorded.</html>",
                "Are you sure?", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, choices, choices[1]);
        return answer == 0;
    }

    // Shows the New Game dialog; it waits here until the dialog closes.
    public void openSetup() {
        SetupDialog dialog = new SetupDialog(this, arcade);
        dialog.setVisible(true);
        if (dialog.wasGameStarted()) {
            gameStarted();
        } else if (dialog.wasStoreWanted()) {
            showTab("store");
        } else {
            refreshAll();
        }
    }

    public void clickPlayAgain() {
        if (arcade.getCurrentGame() == null) {
            openSetup();   // no game yet: ask what kind of game to play
            return;
        }
        if (confirmThrowAway()) {
            arcade.playAgain();
            gameStarted();
        }
    }

    // While a game is saved and nothing else is being played, this button says "Resume Game".
    public void clickSaveGame() {
        if (arcade.hasSavedGame() && !arcade.isGameInProgress()) {
            openSetup();
            return;
        }
        boolean replacing = arcade.hasSavedGame();
        String message = arcade.saveGame();
        if (!message.equals("")) {
            overlay.showNote(message);
            return;
        }
        playPanel.showError("");
        saveAll();
        refreshAll();
        if (replacing) {
            overlay.showNote("Game saved. It replaced your older saved game.");
        }
    }

    private void gameStarted() {
        computerTimer.stop();
        playPanel.showError("");
        saveAll();
        showTab("play");
        if (arcade.isComputersTurn()) {
            computerTimer.restart();   // the computer is Cats, so it moves first
        }
    }

    // ---------- Moves ----------

    // Called by BoardPanel when a square is clicked.
    public void squareClicked(int square) {
        rememberLevels();
        String message = arcade.playMove(square);
        playPanel.showError(message);
        if (message.equals("")) {
            afterMove();
        }
    }

    private void computerMove() {
        rememberLevels();
        arcade.playComputerMove();
        afterMove();
    }

    private void afterMove() {
        saveAll();
        refreshAll();
        Game game = arcade.getCurrentGame();
        if (game.isOver()) {
            showGameOver(game);
        } else if (arcade.isComputersTurn()) {
            computerTimer.restart();
        }
    }

    private void rememberLevels() {
        Game game = arcade.getCurrentGame();
        if (game != null) {
            catsLevelBefore = arcade.calculateLevel(game.getCatsName()).getLevel();
            dogsLevelBefore = arcade.calculateLevel(game.getDogsName()).getLevel();
        }
    }

    // "Draw!" (both modes), "You Lose!" (beaten by the computer), or "You Win!" plus a "Level Up!" after it.
    private void showGameOver(Game game) {
        if (game.getResult().equals(Game.DRAW)) {
            overlay.showPopup(Overlay.DRAW, "Draw!", "");
            return;
        }
        String winner = game.getDogsName();
        int levelBefore = dogsLevelBefore;
        if (game.getResult().equals(Game.CATS_WIN)) {
            winner = game.getCatsName();
            levelBefore = catsLevelBefore;
        }
        if (winner.equals(Game.COMPUTER_NAME)) {
            overlay.showPopup(Overlay.LOSE, "You Lose!", "");
            return;
        }
        String text = winner + ", You Win!";
        if (game.getMode().equals(Game.VS_COMPUTER)) {
            text = "You Win!";
        }
        overlay.showPopup(Overlay.WIN, text, "+" + Arcade.COINS_PER_WIN + " coins");
        int levelNow = arcade.calculateLevel(winner).getLevel();
        if (levelNow > levelBefore) {
            showLevelUpLater(winner, levelNow);
        }
    }

    // After the win message fades, the same kind of message for the new level.
    private void showLevelUpLater(String winner, int level) {
        // BEYOND CSC110: a one-time Timer runs this lambda 3.1 seconds later, after the win message fades.
        Timer later = new Timer(3100, e -> overlay.showPopup(Overlay.WIN, winner + ", Level Up!",
                "Level " + level + " · +" + Arcade.LEVEL_UP_COINS + " bonus coins"));
        later.setRepeats(false);
        later.start();
    }
}
