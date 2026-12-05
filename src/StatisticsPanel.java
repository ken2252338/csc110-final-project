import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

// The Statistics tab with two inner tabs. Game Results: the finished games, filtered by player name
// (as you type) and mode, with Review. Player Totals: wins/draws/losses per player, one table per mode.
// BEYOND CSC110: "extends JPanel" means a StatisticsPanel IS a Swing panel.
public class StatisticsPanel extends JPanel {
    private static final String[] RECORD_COLUMNS = {"#", "Cats", "Dogs", "Mode", "Result", "Moves"};
    private static final String[] TOTAL_COLUMNS = {"Player", "Wins", "Draws", "Losses"};

    private MainWindow window;
    private Arcade arcade;
    private JPanel cards;
    private JButton gamesTab;
    private JButton totalsTab;
    private JTextField nameFilter;
    private JComboBox<String> modeFilter;
    private JLabel gameCount;
    private JTable recordTable;
    private ArrayList<GameRecord> shownRecords;   // the games in the table, in the same order as the rows
    private JLabel error;
    private DefaultTableModel twoPlayersTotals;
    private DefaultTableModel vsComputerTotals;
    private PetsPanel pets;

    public StatisticsPanel(MainWindow window, Arcade arcade) {
        this.window = window;
        this.arcade = arcade;
        this.shownRecords = new ArrayList<GameRecord>();
        setLayout(new BorderLayout());
        setBackground(Theme.PAGE);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        gamesTab = Theme.makeTab("Game Results", 13);
        totalsTab = Theme.makeTab("Player Totals", 13);
        // BEYOND CSC110: each lambda is the code that runs when that button is clicked.
        gamesTab.addActionListener(e -> showSubTab("games"));
        totalsTab.addActionListener(e -> showSubTab("totals"));
        JPanel tabRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        tabRow.setOpaque(false);
        tabRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        tabRow.add(gamesTab);
        tabRow.add(totalsTab);
        // BEYOND CSC110: CardLayout shows one inner tab at a time.
        cards = new JPanel(new CardLayout());
        cards.setOpaque(false);
        cards.add(buildGamesPanel(), "games");
        cards.add(buildTotalsPanel(), "totals");
        pets = new PetsPanel();
        add(tabRow, BorderLayout.NORTH);
        add(cards, BorderLayout.CENTER);
        add(pets, BorderLayout.SOUTH);
        showSubTab("games");
    }

    private JPanel buildGamesPanel() {
        nameFilter = new JTextField(12);
        modeFilter = new JComboBox<String>(new String[] {Arcade.ALL_MODES, Game.TWO_PLAYERS, Game.VS_COMPUTER});
        // BEYOND CSC110: an object whose keyReleased method runs after each key, so the list updates as you type.
        nameFilter.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                refresh();
            }
        });
        // BEYOND CSC110: each lambda runs when the mode dropdown changes or Clear is clicked.
        modeFilter.addActionListener(e -> refresh());
        JButton clear = Theme.makeButton("Clear");
        clear.addActionListener(e -> clearFilter());
        JPanel filterRow = row();
        filterRow.add(Theme.makeLabel("Player name: ", Font.PLAIN, 14, Theme.TEXT));
        filterRow.add(nameFilter);
        filterRow.add(Theme.makeLabel("  Mode: ", Font.PLAIN, 14, Theme.TEXT));
        filterRow.add(modeFilter);
        filterRow.add(clear);

        recordTable = makeTable(new DefaultTableModel(RECORD_COLUMNS, 0));
        recordTable.getColumnModel().getColumn(0).setMaxWidth(36);
        JScrollPane scroll = new JScrollPane(recordTable);
        scroll.getViewport().setBackground(Theme.PAGE);
        scroll.setPreferredSize(new Dimension(640, 240));
        gameCount = Theme.makeLabel("Games", Font.BOLD, 14, Theme.TEXT);
        gameCount.setBorder(BorderFactory.createEmptyBorder(10, 0, 4, 0));
        return gamesLayout(filterRow, scroll);
    }

    private JPanel gamesLayout(JPanel filterRow, JScrollPane scroll) {
        JButton review = Theme.makeButton("Review selected game");
        JButton samples = Theme.makeButton("Load sample games (for testing)");
        // BEYOND CSC110: each lambda is the code that runs when that button is clicked.
        review.addActionListener(e -> openReview());
        samples.addActionListener(e -> loadSamples());
        JPanel buttons = row();
        buttons.add(review);
        buttons.add(samples);
        error = Theme.makeLabel(" ", Font.BOLD, 14, Theme.ERROR);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(filterRow, BorderLayout.NORTH);
        top.add(gameCount, BorderLayout.SOUTH);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(error, BorderLayout.SOUTH);
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTotalsPanel() {
        twoPlayersTotals = new DefaultTableModel(TOTAL_COLUMNS, 0);
        vsComputerTotals = new DefaultTableModel(TOTAL_COLUMNS, 0);
        JPanel both = new JPanel(new GridLayout(1, 2, 16, 0));
        both.setOpaque(false);
        both.add(totalsColumn("Two Players totals", twoPlayersTotals));
        both.add(totalsColumn("Vs Computer totals", vsComputerTotals));
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(both, BorderLayout.NORTH);
        return panel;
    }

    private JPanel totalsColumn(String title, DefaultTableModel model) {
        JLabel heading = Theme.makeLabel(title, Font.BOLD, 14, Theme.TEXT);
        heading.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));
        JTable table = makeTable(model);
        table.setRowSelectionAllowed(false);
        JPanel column = new JPanel(new BorderLayout());
        column.setOpaque(false);
        column.add(heading, BorderLayout.NORTH);
        column.add(table.getTableHeader(), BorderLayout.CENTER);
        column.add(table, BorderLayout.SOUTH);
        return column;
    }

    // A read-only table in the prototype's colors.
    private JTable makeTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);   // cells can't be typed into
        table.setBackground(Theme.LIGHT);
        table.setGridColor(Theme.TABLE_LINE);
        table.setSelectionBackground(Theme.SELECTED_ROW);
        table.setSelectionForeground(Theme.TEXT);
        table.setRowHeight(22);
        table.getTableHeader().setBackground(Theme.TITLE_GREEN);
        table.getTableHeader().setForeground(Theme.CREAM);
        table.getTableHeader().setFont(Theme.font(Font.BOLD, 13));
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    private JPanel row() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        row.setOpaque(false);
        return row;
    }

    private void showSubTab(String name) {
        CardLayout layout = (CardLayout) cards.getLayout();
        layout.show(cards, name);
        Theme.setTabActive(gamesTab, name.equals("games"));
        Theme.setTabActive(totalsTab, name.equals("totals"));
        error.setText(" ");
    }

    private void clearFilter() {
        nameFilter.setText("");
        modeFilter.setSelectedItem(Arcade.ALL_MODES);
        refresh();
    }

    // Rebuilds both inner tabs from the Arcade.
    public void refresh() {
        String mode = (String) modeFilter.getSelectedItem();
        shownRecords = arcade.filterRecords(nameFilter.getText(), mode);
        DefaultTableModel model = (DefaultTableModel) recordTable.getModel();
        model.setRowCount(0);
        ArrayList<GameRecord> all = arcade.getRecords();
        for (GameRecord record : shownRecords) {
            model.addRow(new Object[] {all.indexOf(record) + 1, record.getCatsName(), record.getDogsName(),
                record.getMode(), record.getResult(), record.getMoves().size()});
        }
        if (shownRecords.size() == 0 && all.size() == 0) {
            model.addRow(new Object[] {"", "No games played yet. Finish a game and it shows up here."});
        } else if (shownRecords.size() == 0) {
            model.addRow(new Object[] {"", "No games match this filter."});
        }
        gameCount.setText("Games (" + shownRecords.size() + " of " + all.size() + ")");
        fillTotals(twoPlayersTotals, Game.TWO_PLAYERS);
        fillTotals(vsComputerTotals, Game.VS_COMPUTER);
        error.setText(" ");
    }

    private void fillTotals(DefaultTableModel model, String mode) {
        model.setRowCount(0);
        for (PlayerTotals totals : arcade.calculateTotals(mode)) {
            model.addRow(new Object[] {totals.getName(), totals.getWins(), totals.getDraws(), totals.getLosses()});
        }
        if (model.getRowCount() == 0) {
            model.addRow(new Object[] {"No games yet"});
        }
    }

    public void showPets(String catAvatarId, String catHatId, String dogAvatarId, String dogHatId) {
        pets.showPets(catAvatarId, catHatId, dogAvatarId, dogHatId);
    }

    private void openReview() {
        int row = recordTable.getSelectedRow();
        if (row < 0 || row >= shownRecords.size()) {
            error.setText("Pick a game in the list first.");
            return;
        }
        error.setText(" ");
        ReviewDialog dialog = new ReviewDialog(window, arcade, shownRecords.get(row));
        dialog.setVisible(true);
    }

    private void loadSamples() {
        String message = arcade.addSampleRecords();
        window.saveAll();
        refresh();
        if (!message.equals("")) {
            error.setText(message);
        }
    }
}
