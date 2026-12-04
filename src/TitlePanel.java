import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.Timer;

// The big title at the top: "Tic", paw, "Tac", paw, "Toe", then a ball that drops in and bounces
// lower each time, drawing a dotted trail behind it. Then it starts again (every 3 seconds).
// BEYOND CSC110: "extends JPanel" + paintComponent lets us draw our own picture on the panel.
public class TitlePanel extends JPanel {
    // Points along the ball's path (from the prototype's bounce path), in a 160 x 60 box.
    private static final int[] BALL_X = {4, 8, 11, 13, 14, 16, 17, 19, 20, 21, 22, 23, 24, 25, 26, 28, 30, 32, 34,
        38, 42, 44, 46, 48, 50, 51, 52, 54, 55, 57, 60, 63, 67, 70, 72, 74, 75, 77, 79, 81, 85, 89, 92, 94, 96, 98,
        101, 105, 109, 112, 114, 118, 122, 126, 130, 134, 139, 143, 147, 152, 156};
    private static final int[] BALL_Y = {6, 8, 11, 15, 19, 23, 27, 31, 35, 39, 43, 48, 52, 48, 44, 40, 36, 32, 29,
        27, 29, 32, 36, 40, 44, 48, 52, 48, 44, 40, 36, 34, 35, 38, 42, 46, 50, 50, 46, 43, 40, 41, 44, 48, 52, 49,
        46, 45, 48, 51, 50, 49, 50, 52, 52, 52, 52, 52, 52, 52, 52};

    private int step;   // which point the ball is at right now
    private Image paw;

    public TitlePanel() {
        this.step = 0;
        this.paw = Pictures.scaled("paw", 20, 20);
        setBackground(Theme.TITLE_GREEN);
        setPreferredSize(new Dimension(680, 70));
        // BEYOND CSC110: a Swing Timer runs the lambda every 50 ms (60 points x 50 ms = 3 seconds per bounce).
        Timer timer = new Timer(50, e -> moveBall());
        timer.start();
    }

    private void moveBall() {
        step++;
        if (step >= BALL_X.length) {
            step = 0;
        }
        repaint();
    }

    // BEYOND CSC110: Swing calls paintComponent whenever the panel needs drawing; g is the "pen".
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D pen = (Graphics2D) g;
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        pen.setFont(Theme.font(Font.BOLD, 44));
        pen.setColor(Theme.CREAM);
        int x = 14;
        int baseline = 54;
        x = drawWord(pen, "Tic", x, baseline);
        pen.drawImage(paw, x + 4, baseline - 26, null);
        x = drawWord(pen, "Tac", x + 28, baseline);
        pen.drawImage(paw, x + 4, baseline - 26, null);
        x = drawWord(pen, "Toe", x + 28, baseline);
        drawBall(pen, x + 18, 7);
    }

    // Draws a word and returns the x where the next thing should go.
    private int drawWord(Graphics2D pen, String word, int x, int baseline) {
        pen.drawString(word, x, baseline);
        return x + pen.getFontMetrics().stringWidth(word);
    }

    private void drawBall(Graphics2D pen, int left, int top) {
        pen.setColor(new Color(0xf6, 0xf3, 0xe8, 204));   // cream, 80% see-through
        float[] dots = {2, 5};
        pen.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, dots, 0));
        for (int i = 1; i <= step; i++) {
            pen.drawLine(left + BALL_X[i - 1], top + BALL_Y[i - 1], left + BALL_X[i], top + BALL_Y[i]);
        }
        int ballX = left + BALL_X[step] - 6;
        int ballY = top + BALL_Y[step] - 6;
        pen.setColor(Theme.GOLD);
        pen.fillOval(ballX, ballY, 12, 12);
        pen.setColor(Theme.COIN);
        pen.setStroke(new BasicStroke(1.5f));
        pen.drawOval(ballX, ballY, 12, 12);
    }
}
