import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// The Store tab: pick who is shopping, see their coins and how they look as Cats and as Dogs,
// and buy / wear / take off avatars and hats. All rules (coins, owning) are in Arcade.
// BEYOND CSC110: "extends JPanel" means a StorePanel IS a Swing panel.
public class StorePanel extends JPanel {
    private MainWindow window;
    private Arcade arcade;
    private String shopper;          // the name the Store is showing right now
    private String notEnoughCoinsId; // the item the shopper just couldn't afford, or ""
    private boolean updating;        // true while refresh() refills the name list (ignore those events)
    private JComboBox<String> shopperBox;
    private JLabel coins;
    private JLabel coinNote;
    private JLabel previewCat;
    private JLabel previewDog;
    private JLabel error;
    private JLabel message;
    private JPanel dogCards;
    private JPanel catCards;
    private JPanel hatCards;

    public StorePanel(MainWindow window, Arcade arcade) {
        this.window = window;
        this.arcade = arcade;
        this.shopper = "";
        this.notEnoughCoinsId = "";
        this.updating = false;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.PAGE);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        error = Theme.makeLabel("", Font.BOLD, 14, Theme.ERROR);
        message = Theme.makeLabel("", Font.PLAIN, 12, Theme.BUTTON_GREEN);
        error.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        dogCards = cardRow();
        catCards = cardRow();
        hatCards = cardRow();
        add(left(buildShopBar()));
        add(left(error));
        add(left(message));
        add(left(heading("Dogs")));
        add(left(dogCards));
        add(left(heading("Cats")));
        add(left(catCards));
        add(left(heading("Hats")));
        add(left(hatCards));
    }

    private JPanel buildShopBar() {
        shopperBox = new JComboBox<String>();
        shopperBox.setEditable(true);   // type a new name, or click the arrow to pick one
        shopperBox.setFont(Theme.font(Font.BOLD, 22));
        shopperBox.setForeground(Theme.DARK_GREEN);
        shopperBox.setPreferredSize(new Dimension(170, 40));
        // BEYOND CSC110: this lambda runs when a shopper is picked from the list.
        shopperBox.addActionListener(e -> shopperChosen());
        coins = Theme.makeLabel(" ", Font.BOLD, 22, Theme.COIN);
        coinNote = Theme.makeLabel("Win a game: +" + Arcade.COINS_PER_WIN + " coins", Font.PLAIN, 12, Theme.GRAY_NOTE);
        JPanel coinBox = new JPanel(new BorderLayout());
        coinBox.setOpaque(false);
        coinBox.add(coins, BorderLayout.NORTH);
        coinBox.add(coinNote, BorderLayout.SOUTH);
        previewCat = new JLabel();
        previewDog = new JLabel();
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        bar.setBackground(Theme.TAB_BAR);
        bar.setBorder(BorderFactory.createLineBorder(Theme.BUTTON_GREEN, 2));
        bar.add(Theme.makeLabel("Who's shopping?", Font.BOLD, 24, Theme.DARK_GREEN));
        bar.add(shopperBox);
        bar.add(coinBox);
        bar.add(captioned(previewCat, "As Cats"));
        bar.add(captioned(previewDog, "As Dogs"));
        return bar;
    }

    private JPanel captioned(JLabel picture, String caption) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(picture, BorderLayout.CENTER);
        JLabel text = Theme.makeLabel(caption, Font.PLAIN, 11, Theme.TEXT);
        text.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(text, BorderLayout.SOUTH);
        return panel;
    }

    private JLabel heading(String text) {
        JLabel label = Theme.makeLabel(text, Font.BOLD, 18, Theme.TITLE_GREEN);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(12, 0, 6, 0),
                BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.LIGHT_BORDER)));
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return label;
    }

    // BEYOND CSC110: GridLayout(1, 5) puts the 5 cards of a section side by side, all the same width.
    private JPanel cardRow() {
        JPanel row = new JPanel(new GridLayout(1, 5, 8, 0));
        row.setOpaque(false);
        return row;
    }

    private JComponent left(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }

    // ---------- Showing ----------

    public void refresh() {
        ArrayList<String> names = arcade.shopperNames();
        if (shopper.equals("")) {
            shopper = names.get(0);
            if (names.size() > 1) {
                shopper = names.get(1);   // a real player first, if there is one
            }
        }
        updating = true;
        shopperBox.removeAllItems();
        for (String name : names) {
            shopperBox.addItem(name);
        }
        shopperBox.setSelectedItem(shopper);
        updating = false;
        showShopper();
    }

    private void showShopper() {
        boolean isComputer = shopper.equalsIgnoreCase(Game.COMPUTER_NAME);
        coinNote.setVisible(!isComputer);
        if (isComputer) {
            coins.setText("Free");
        } else {
            coins.setText(arcade.getCoins(shopper) + " coins");
        }
        PlayerProfile profile = arcade.findProfile(shopper);
        previewCat.setIcon(Pictures.onTile(Pictures.avatar(profile.getCatAvatarId(), profile.getHatId(), 50), 50, 12));
        previewDog.setIcon(Pictures.onTile(Pictures.avatar(profile.getDogAvatarId(), profile.getHatId(), 50), 50, 12));
        fillCards(dogCards, arcade.itemsOf(ShopItem.AVATAR, Game.DOGS));
        fillCards(catCards, arcade.itemsOf(ShopItem.AVATAR, Game.CATS));
        fillCards(hatCards, arcade.itemsOf(ShopItem.HAT, ShopItem.ANY_SIDE));
        revalidate();
        repaint();
    }

    private void fillCards(JPanel row, ArrayList<ShopItem> items) {
        row.removeAll();
        for (ShopItem item : items) {
            row.add(makeCard(item));
        }
    }

    // One card: picture, name, then either price + Buy, or what the player can do with it.
    private JPanel makeCard(ShopItem item) {
        boolean owned = arcade.owns(shopper, item);
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.LIGHT);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LIGHT_BORDER, 2), BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        if (owned) {
            card.setBackground(Theme.HOVER_SQUARE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.BUTTON_GREEN, 2), BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        }
        card.add(centered(new JLabel(itemPicture(item))));
        card.add(centered(Theme.makeLabel(item.getName(), Font.BOLD, 13, Theme.TEXT)));
        if (!owned) {
            card.add(centered(Theme.makeLabel(item.getPrice() + " coins", Font.BOLD, 13, Theme.COIN)));
            card.add(centered(cardButton("Buy", "buy", item)));
            if (item.getId().equals(notEnoughCoinsId)) {
                card.add(centered(Theme.makeLabel("Not Enough Coins", Font.PLAIN, 11, Theme.ERROR)));
            }
        } else {
            addOwnedPart(card, item);
        }
        return card;
    }

    private void addOwnedPart(JPanel card, ShopItem item) {
        String label = "Already Purchased";
        if (shopper.equalsIgnoreCase(Game.COMPUTER_NAME)) {
            label = "Free";
        } else if (item.getPrice() == 0) {
            label = "Free (included)";
        }
        card.add(centered(doneLabel(label)));
        boolean wearing = arcade.findProfile(shopper).isWearing(item);
        if (!wearing) {
            card.add(centered(cardButton("Wear", "wear", item)));
        } else {
            card.add(centered(doneLabel("Wearing ✓")));
            if (item.getPrice() > 0) {   // the free default can't be taken off
                card.add(centered(cardButton("Take off", "off", item)));
            }
        }
    }

    private ImageIcon itemPicture(ShopItem item) {
        if (item.getType().equals(ShopItem.HAT)) {
            return Pictures.onTile(Pictures.hatCloseUp(item.getId()), 76, 16);
        }
        return Pictures.onTile(Pictures.avatar(item.getId(), "", 76), 76, 16);
    }

    private JLabel doneLabel(String text) {
        JLabel label = Theme.makeLabel(text, Font.BOLD, 12, Theme.TITLE_GREEN);
        label.setFont(new Font("Dialog", Font.BOLD, 12));   // the "Dialog" font has the check mark
        return label;
    }

    private JButton cardButton(String text, String action, ShopItem item) {
        JButton button = Theme.makeButton(text);
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        // BEYOND CSC110: this lambda is the code that runs when the Buy / Wear / Take off button is clicked.
        button.addActionListener(e -> clickStore(action, item));
        return button;
    }

    private JComponent centered(JComponent component) {
        component.setAlignmentX(Component.CENTER_ALIGNMENT);
        return component;
    }

    // ---------- Clicks ----------

    // The player picked a name from the list or typed one and pressed Enter.
    private void shopperChosen() {
        if (updating) {
            return;
        }
        String typed = ((String) shopperBox.getEditor().getItem()).trim();
        String problem = "";
        if (typed.equals("")) {
            problem = "Type a name, or click ▼ to pick one.";
        } else if (typed.contains("|")) {
            problem = "Names can't contain the | character.";
        }
        if (!problem.equals("")) {
            showError(problem);
            shopperBox.getEditor().setItem(shopper);
            return;
        }
        if (!typed.equalsIgnoreCase(shopper)) {
            shopper = savedSpelling(typed);   // a brand-new name starts with 0 coins
            clearMessages();
            refresh();
        }
    }

    // "kendra" -> "Kendra" if that name is already known.
    private String savedSpelling(String typed) {
        for (String name : arcade.shopperNames()) {
            if (name.equalsIgnoreCase(typed)) {
                return name;
            }
        }
        return typed;
    }

    private void clickStore(String action, ShopItem item) {
        String problem = "";
        if (action.equals("buy")) {
            problem = arcade.buy(shopper, item.getId());
        } else if (action.equals("wear")) {
            problem = arcade.wear(shopper, item.getId());
        } else {
            arcade.takeOff(shopper, item.getId());
        }
        clearMessages();
        if (action.equals("buy") && arcade.getCoins(shopper) < item.getPrice()) {
            notEnoughCoinsId = item.getId();   // shown in small red text on that item's card
        } else if (!problem.equals("")) {
            showError(problem);
        } else if (action.equals("buy")) {
            message.setText("Bought the " + item.getName() + "!");
            message.setVisible(true);
        }
        window.saveAll();
        showShopper();
    }

    // Empty messages are hidden, so they leave no gap (like the prototype).
    public void clearMessages() {
        error.setVisible(false);
        message.setVisible(false);
        notEnoughCoinsId = "";
    }

    private void showError(String text) {
        error.setText(text);
        error.setVisible(true);
    }
}
