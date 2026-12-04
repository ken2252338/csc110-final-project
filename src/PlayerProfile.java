import java.util.ArrayList;

// What one player has bought in the Store and is wearing. One profile per name (capitals don't matter).
// Coins are NOT stored here: Arcade calculates them from the game records.
public class PlayerProfile {
    public static final String DEFAULT_CAT = "tabby";
    public static final String DEFAULT_DOG = "doberman";

    private String name;
    private ArrayList<String> ownedItemIds;
    private String catAvatarId;
    private String dogAvatarId;
    private String hatId;   // "" = no hat

    public PlayerProfile(String name) {
        this.name = name;
        this.ownedItemIds = new ArrayList<String>();
        this.catAvatarId = DEFAULT_CAT;
        this.dogAvatarId = DEFAULT_DOG;
        this.hatId = "";
    }

    // Free items (price 0) belong to everyone.
    public boolean owns(ShopItem item) {
        return item.getPrice() == 0 || ownedItemIds.contains(item.getId());
    }

    public void addItem(String itemId) {
        ownedItemIds.add(itemId);
    }

    public boolean isWearing(ShopItem item) {
        if (item.getType().equals(ShopItem.HAT)) {
            return hatId.equals(item.getId());
        } else if (item.getSide().equals(Game.CATS)) {
            return catAvatarId.equals(item.getId());
        }
        return dogAvatarId.equals(item.getId());
    }

    public void wear(ShopItem item) {
        if (item.getType().equals(ShopItem.HAT)) {
            hatId = item.getId();
        } else if (item.getSide().equals(Game.CATS)) {
            catAvatarId = item.getId();
        } else {
            dogAvatarId = item.getId();
        }
    }

    // Hats come off; avatars go back to the free default.
    public void takeOff(ShopItem item) {
        if (!isWearing(item)) {
            return;
        }
        if (item.getType().equals(ShopItem.HAT)) {
            hatId = "";
        } else if (item.getSide().equals(Game.CATS)) {
            catAvatarId = DEFAULT_CAT;
        } else {
            dogAvatarId = DEFAULT_DOG;
        }
    }

    // The avatar this player shows when playing the given side.
    public String getAvatarFor(String side) {
        if (side.equals(Game.CATS)) {
            return catAvatarId;
        }
        return dogAvatarId;
    }

    // Used only by GameStore when loading players.txt.
    public void setLook(String catAvatarId, String dogAvatarId, String hatId) {
        this.catAvatarId = catAvatarId;
        this.dogAvatarId = dogAvatarId;
        this.hatId = hatId;
    }

    public String getName() {
        return name;
    }

    public ArrayList<String> getOwnedItemIds() {
        return ownedItemIds;
    }

    public String getCatAvatarId() {
        return catAvatarId;
    }

    public String getDogAvatarId() {
        return dogAvatarId;
    }

    public String getHatId() {
        return hatId;
    }
}
