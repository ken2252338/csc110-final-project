import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.Timer;

// Draws on top of the whole window: the game-over message ("You Win!" with confetti, "Draw!",
// "You Lose!" with a rain cloud) that fades away after 3 seconds, and red notes that fade after 4.5 seconds.
// Clicks go straight through it to the window underneath.
// BEYOND CSC110: this is the window's "glass pane", a see-through layer; "extends JComponent" lets us draw on it.
public class Overlay extends JComponent {
    public static final String WIN = "win";
    public static final String DRAW = "draw";
    public static final String LOSE = "lose";
    private static final int POPUP_MS = 3000;
    private static final int NOTE_MS = 4500;
    private static final Color[] CONFETTI_COLORS = {new Color(0x5b8c5a), new Color(0xd9a441),
        new Color(0xf28c28), new Color(0xef476f), new Color(0x118ab2), new Color(0xa8c69f)};

    private String popupKind;   // WIN, DRAW, LOSE, or "" when no popup is showing
    private String popupText;
    private String popupSmallLine;
    private long popupStart;
    private String noteText;    // "" when no note is showing
    private long noteStart;
    private double[] pieceX;    // confetti: where across (0-1), how long the fall takes, when it starts
    private double[] pieceSeconds;
    private double[] pieceDelay;
    private double[] dropX;     // rain drops: where across (0-1) and when each starts
    private double[] dropDelay;
    private Random random;
    private Image cloud;
    private Timer timer;

    public Overlay() {
        this.popupKind = "";
        this.noteText = "";
        this.random = new Random();
        this.cloud = Pictures.scaled("cloud", 260, 120);
        // BEYOND CSC110: a Swing Timer runs the lambda about 30 times a second to animate.
        this.timer = new Timer(33, e -> tick());
    }

    // kind is WIN, DRAW or LOSE; smallLine is a gold line under the text ("" for none).
    public void showPopup(String kind, String text, String smallLine) {
        popupKind = kind;
        popupText = text;
        popupSmallLine = smallLine;
        popupStart = System.currentTimeMillis();
        makeConfettiAndRain();
        start();
    }

    public void showNote(String text) {
        noteText = text;
        noteStart = System.currentTimeMillis();
        start();
    }

    private void start() {
        setVisible(true);
        timer.start();
        repaint();
    }

    private void makeConfettiAndRain() {
        pieceX = new double[120];
        pieceSeconds = new double[120];
        pieceDelay = new double[120];
        for (int i = 0; i < 120; i++) {
            pieceX[i] = random.nextDouble();
            pieceSeconds[i] = 2 + random.nextDouble() * 2;
            pieceDelay[i] = random.nextDouble() * 0.8;
        }
        dropX = new double[40];
        dropDelay = new double[40];
        for (int i = 0; i < 40; i++) {
            dropX[i] = random.nextDouble();
            dropDelay[i] = random.nextDouble() * 0.7;
        }
    }

    // Stops a popup or note when its time is up; hides the layer when nothing is left.
    private void tick() {
        long now = System.currentTimeMillis();
        if (!popupKind.equals("") && now - popupStart > POPUP_MS) {
            popupKind = "";
        }
        if (!noteText.equals("") && now - noteStart > NOTE_MS) {
            noteText = "";
        }
        if (popupKind.equals("") && noteText.equals("")) {
            timer.stop();
            setVisible(false);
        }
        repaint();
    }

    protected void paintComponent(Graphics g) {
        Graphics2D pen = (Graphics2D) g.create();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (!popupKind.equals("")) {
            paintPopup(pen, System.currentTimeMillis() - popupStart);
        }
        if (!noteText.equals("")) {
            paintNote(pen, System.currentTimeMillis() - noteStart);
        }
        pen.dispose();
    }

    // Fades in and grows (first 15%), stays (to 70%), then fades out.
    private void paintPopup(Graphics2D pen, long ms) {
        float opacity = 1;
        double grow = 1;
        if (ms < 450) {
            opacity = ms / 450f;
            grow = 0.8 + 0.2 * ms / 450;
        } else if (ms > 2100) {
            opacity = Math.max(0, (POPUP_MS - ms) / 900f);
        }
        // BEYOND CSC110: AlphaComposite makes everything drawn after it partly see-through.
        pen.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
        if (popupKind.equals(WIN)) {
            paintConfetti(pen, ms / 1000.0);
        }
        Graphics2D grown = (Graphics2D) pen.create();
        grown.translate(getWidth() / 2, getHeight() / 2);
        grown.scale(grow, grow);
        paintPopupBox(grown, ms / 1000.0);
        grown.dispose();
    }

    // The cloud + rain (lose), the big text and the small gold line, centered on (0, 0).
    private void paintPopupBox(Graphics2D pen, double seconds) {
        int textTop = -45;
        if (popupKind.equals(LOSE)) {
            textTop = 5;
            paintRain(pen, -110, -5, seconds);
            pen.drawImage(cloud, -130, -95, null);
        }
        pen.setFont(Theme.font(Font.BOLD, 64));
        paintGlowText(pen, popupText, textTop + 60, textColor());
        if (!popupSmallLine.equals("")) {
            pen.setFont(Theme.font(Font.BOLD, 28));
            paintGlowText(pen, popupSmallLine, textTop + 100, Theme.COIN);
        }
    }

    private Color textColor() {
        if (popupKind.equals(DRAW)) {
            return new Color(0x6b6256);   // neutral gray-brown
        } else if (popupKind.equals(LOSE)) {
            return new Color(0x3f5873);   // rainy slate blue
        }
        return Theme.TITLE_GREEN;
    }

    // Text centered on x = 0 with a soft white glow behind it, so it shows up on any background.
    private void paintGlowText(Graphics2D pen, String text, int baseline, Color color) {
        int x = -pen.getFontMetrics().stringWidth(text) / 2;
        pen.setColor(new Color(255, 255, 255, 110));
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                pen.drawString(text, x + dx, baseline + dy);
            }
        }
        pen.setColor(color);
        pen.drawString(text, x, baseline);
    }

    // 120 pieces fall from the top and spin; each starts a little later than the last.
    private void paintConfetti(Graphics2D pen, double seconds) {
        for (int i = 0; i < pieceX.length; i++) {
            double fallen = (seconds - pieceDelay[i]) / pieceSeconds[i];
            if (fallen < 0 || fallen > 1) {
                continue;
            }
            Graphics2D piece = (Graphics2D) pen.create();
            piece.translate(pieceX[i] * getWidth(), -16 + fallen * getHeight() * 1.1);
            piece.rotate(Math.toRadians(720 * fallen));
            piece.setColor(CONFETTI_COLORS[i % CONFETTI_COLORS.length]);
            piece.fillRect(-5, -7, 10, 14);
            piece.dispose();
        }
    }

    // 40 drops falling in a 220 x 200 area under the cloud, over and over.
    private void paintRain(Graphics2D pen, int left, int top, double seconds) {
        pen.setColor(new Color(0x5a7fa8));
        Graphics2D rain = (Graphics2D) pen.create();
        rain.clipRect(left, top, 220, 200);
        for (int i = 0; i < dropX.length; i++) {
            double t = seconds - dropDelay[i];
            if (t < 0) {
                continue;
            }
            double cycle = (t % 0.7) / 0.7;
            int y = top - 20 + (int) (cycle * 230);
            rain.fillRoundRect(left + (int) (dropX[i] * 217), y, 3, 16, 3, 3);
        }
        rain.dispose();
    }

    // Red note near the top: fades in (first 8%), stays, fades out (last 22%).
    private void paintNote(Graphics2D pen, long ms) {
        float opacity = 1;
        if (ms < 360) {
            opacity = ms / 360f;
        } else if (ms > 3510) {
            opacity = Math.max(0, (NOTE_MS - ms) / 990f);
        }
        pen.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
        pen.setFont(Theme.font(Font.BOLD, 16));
        int width = pen.getFontMetrics().stringWidth(noteText) + 36;
        int x = (getWidth() - width) / 2;
        pen.setColor(Theme.NOTE_BACKGROUND);
        pen.fillRect(x, 150, width, 42);
        pen.setColor(Theme.NOTE_RED);
        pen.setStroke(new BasicStroke(2));
        pen.drawRect(x, 150, width, 42);
        pen.drawString(noteText, x + 18, 177);
    }
}
