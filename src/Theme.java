import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;

// The look of the app: the prototype's colors and font, plus helpers that make
// buttons, labels and boxes in that style. Only UI classes use this; the model never does.
public class Theme {
    public static final Color PAGE = new Color(0xe2d9c2);
    public static final Color TITLE_GREEN = new Color(0x3d6b45);
    public static final Color BUTTON_GREEN = new Color(0x5b8c5a);
    public static final Color DARK_GREEN = new Color(0x2f4f33);
    public static final Color TEXT = new Color(0x2b3a2e);
    public static final Color CREAM = new Color(0xf6f3e8);
    public static final Color TAB_BAR = new Color(0xcfd9bd);
    public static final Color TAB = new Color(0xbccfa9);
    public static final Color LIGHT = new Color(0xfbfaf3);
    public static final Color LIGHT_BORDER = new Color(0x9fbf94);
    public static final Color HOVER_SQUARE = new Color(0xeef4e4);
    public static final Color CATS_SQUARE = new Color(0xf3dfbf);
    public static final Color DOGS_SQUARE = new Color(0xd6e4d0);
    public static final Color GOLD = new Color(0xd9a441);
    public static final Color COIN = new Color(0xa87a1f);
    public static final Color ERROR = new Color(0xa8432c);
    public static final Color NOTE_RED = new Color(0xb3261e);
    public static final Color NOTE_BACKGROUND = new Color(0xfff4f0);
    public static final Color PREVIEW = new Color(0x5f7d68);
    public static final Color SELECTED_ROW = new Color(0xf3e6c4);
    public static final Color TABLE_LINE = new Color(0xcfdcc4);
    public static final Color BAR_BACKGROUND = new Color(0xe3ead8);
    public static final Color GRAY_NOTE = new Color(0x666666);
    public static final String FONT_NAME = "Segoe UI";

    public static Font font(int style, int size) {
        return new Font(FONT_NAME, style, size);
    }

    // A flat green button with white bold text that darkens when the mouse is over it.
    public static JButton makeButton(String text) {
        JButton button = new JButton(text);
        button.setFont(font(Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(BUTTON_GREEN);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        // BEYOND CSC110: a MouseAdapter is an object whose methods run when the mouse enters/leaves the button.
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(TITLE_GREEN);
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(BUTTON_GREEN);
            }
        });
        return button;
    }

    public static JLabel makeLabel(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }

    // A tab like the prototype's: green outline on three sides, no bottom line.
    public static JButton makeTab(String text, int size) {
        JButton tab = new JButton(text);
        tab.setFont(font(Font.PLAIN, size));
        tab.setForeground(DARK_GREEN);
        tab.setFocusPainted(false);
        tab.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 2, 0, 2, BUTTON_GREEN),
                BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        setTabActive(tab, false);
        return tab;
    }

    // The open tab is the page color and bold; the others are darker sage.
    public static void setTabActive(JButton tab, boolean active) {
        if (active) {
            tab.setBackground(PAGE);
            tab.setFont(tab.getFont().deriveFont(Font.BOLD));
        } else {
            tab.setBackground(TAB);
            tab.setFont(tab.getFont().deriveFont(Font.PLAIN));
        }
        tab.revalidate();
    }

    // A light box with a green title on its border (like the prototype's "Level", "Game", "Scoreboard" boxes).
    public static JPanel makeBox(String title) {
        JPanel box = new JPanel();
        box.setBackground(LIGHT);
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(LIGHT_BORDER, 2), title);
        border.setTitleColor(TITLE_GREEN);
        border.setTitleFont(font(Font.BOLD, 12));
        box.setBorder(BorderFactory.createCompoundBorder(border, BorderFactory.createEmptyBorder(0, 6, 6, 6)));
        return box;
    }
}
