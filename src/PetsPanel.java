import java.awt.FlowLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

// The sitting cat and dog in the corner of the Play and Statistics tabs.
// They wear the same avatars and hats as the current game's players.
// BEYOND CSC110: "extends JPanel" means a PetsPanel IS a Swing panel.
public class PetsPanel extends JPanel {
    private JLabel cat;
    private JLabel dog;

    public PetsPanel() {
        // BEYOND CSC110: FlowLayout puts things side by side; RIGHT pushes them to the right edge.
        setLayout(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        setOpaque(false);
        cat = new JLabel();
        dog = new JLabel();
        add(cat);
        add(dog);
        showPets(PlayerProfile.DEFAULT_CAT, "", PlayerProfile.DEFAULT_DOG, "");
    }

    public void showPets(String catAvatarId, String catHatId, String dogAvatarId, String dogHatId) {
        cat.setIcon(Pictures.sittingIcon(catAvatarId, catHatId, 82, 111));
        dog.setIcon(Pictures.sittingIcon(dogAvatarId, dogHatId, 82, 111));
    }
}
