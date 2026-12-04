import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

// Loads the pictures in images/ (made from the prototype's drawings) and puts them together:
// an avatar's face with its hat on top, a sitting pet (body + head), and pictures on rounded tiles.
// BEYOND CSC110: BufferedImage is a picture in memory; Graphics2D is the "pen" that draws onto it.
public class Pictures {
    // Pictures already loaded, so each file is read from disk only once (two lists kept in step).
    private static ArrayList<String> loadedNames = new ArrayList<String>();
    private static ArrayList<BufferedImage> loadedImages = new ArrayList<BufferedImage>();

    // e.g. load("face_tabby") reads images/face_tabby.png. Returns null if the file is missing.
    public static BufferedImage load(String name) {
        int index = loadedNames.indexOf(name);
        if (index != -1) {
            return loadedImages.get(index);
        }
        BufferedImage image = null;
        // BEYOND CSC110: ImageIO reads a PNG file; try/catch handles a missing or broken file.
        try {
            image = ImageIO.read(new File("images/" + name + ".png"));
        } catch (IOException e) {
            System.out.println("Missing picture: images/" + name + ".png");
        }
        loadedNames.add(name);
        loadedImages.add(image);
        return image;
    }

    // A blank see-through picture plus a smooth-drawing pen for it.
    private static BufferedImage blank(int width, int height) {
        return new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    }

    private static Graphics2D smoothPen(BufferedImage image) {
        Graphics2D pen = image.createGraphics();
        pen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        pen.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return pen;
    }

    // Draws a face; with a hat, the face shrinks a little and moves down so the hat fits (same as the prototype).
    public static void drawAvatar(Graphics2D pen, String avatarId, String hatId, int x, int y, int size) {
        if (hatId.equals("")) {
            pen.drawImage(load("face_" + avatarId), x, y, size, size, null);
            return;
        }
        int faceX = x + size * 10 / 100;
        int faceY = y + size * 18 / 100;
        pen.drawImage(load("face_" + avatarId), faceX, faceY, size * 80 / 100, size * 80 / 100, null);
        pen.drawImage(load("hat_" + hatId), x, y, size, size, null);
    }

    public static BufferedImage avatar(String avatarId, String hatId, int size) {
        BufferedImage image = blank(size, size);
        Graphics2D pen = smoothPen(image);
        drawAvatar(pen, avatarId, hatId, 0, 0, size);
        pen.dispose();
        return image;
    }

    // The picture a player shows when playing this side: their avatar for that side, plus their hat.
    public static ImageIcon avatarIcon(PlayerProfile profile, String side, int size) {
        return new ImageIcon(avatar(profile.getAvatarFor(side), profile.getHatId(), size));
    }

    // A full sitting pet: the body, then the same head (and hat) as on the board on top.
    public static ImageIcon sittingIcon(String avatarId, String hatId, int width, int height) {
        BufferedImage image = blank(width, height);
        Graphics2D pen = smoothPen(image);
        pen.drawImage(load("body_" + avatarId), 0, 0, width, height, null);
        drawAvatar(pen, avatarId, hatId, 0, 0, width);
        pen.dispose();
        return new ImageIcon(image);
    }

    // Only the hat part of a hat picture (the prototype's Store shows the hat zoomed in).
    public static BufferedImage hatCloseUp(String hatId) {
        BufferedImage hat = load("hat_" + hatId);
        return hat.getSubimage(40, 0, 120, 76);
    }

    // A picture centered on a rounded deep-sage tile (Store cards and previews).
    public static ImageIcon onTile(BufferedImage picture, int size, int corner) {
        BufferedImage image = blank(size, size);
        Graphics2D pen = smoothPen(image);
        pen.setColor(Theme.PREVIEW);
        pen.fillRoundRect(0, 0, size, size, corner, corner);
        int width = size;
        int height = size * picture.getHeight() / picture.getWidth();
        pen.drawImage(picture, 0, (size - height) / 2, width, height, null);
        pen.dispose();
        return new ImageIcon(image);
    }

    // Any picture from images/ at a chosen size.
    public static Image scaled(String name, int width, int height) {
        BufferedImage image = blank(width, height);
        Graphics2D pen = smoothPen(image);
        pen.drawImage(load(name), 0, 0, width, height, null);
        pen.dispose();
        return image;
    }
}
