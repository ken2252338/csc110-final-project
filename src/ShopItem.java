// One thing for sale in the Store: a cat avatar, a dog avatar, or a hat. Never changes.
// The full catalog is a fixed list made by Arcade.
public class ShopItem {
    public static final String AVATAR = "Avatar";
    public static final String HAT = "Hat";
    public static final String ANY_SIDE = "Any";

    private String id;
    private String name;
    private String type;
    private String side;
    private int price;

    public ShopItem(String id, String name, String type, String side, int price) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.side = side;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getSide() {
        return side;
    }

    public int getPrice() {
        return price;
    }
}
