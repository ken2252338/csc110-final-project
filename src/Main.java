import javax.swing.SwingUtilities;

// Entry point: loads the saved games from data/, opens the main window,
// and pops up the New Game dialog (Cancel keeps an unfinished saved game).
public class Main {
    public static void main(String[] args) {
        GameStore store = new GameStore("data");
        Arcade arcade = store.load();
        // BEYOND CSC110: Swing windows must be created on the "event thread"; invokeLater does that.
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow(arcade, store);
            window.setVisible(true);
            window.openSetup();
        });
    }
}
