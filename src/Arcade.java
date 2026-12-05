import java.util.ArrayList;

// The manager: owns the current game, the saved (paused) game, the history of finished games,
// the players' Store profiles and the Store catalog. Every rule goes through here. The UI only talks to this class.
public class Arcade {
    public static final int COINS_PER_WIN = 5;
    public static final int LEVEL_UP_COINS = 5;
    public static final String ALL_MODES = "All";

    private Game currentGame;
    private Game savedGame;
    private ArrayList<GameRecord> records;
    private ArrayList<PlayerProfile> profiles;
    private ArrayList<ShopItem> catalog;
    private ComputerPlayer computer;

    // A brand-new arcade: no games yet.
    public Arcade() {
        this(null, null, new ArrayList<GameRecord>(), new ArrayList<PlayerProfile>());
    }

    // Used by GameStore.load to rebuild the arcade from the save files.
    public Arcade(Game currentGame, Game savedGame, ArrayList<GameRecord> records, ArrayList<PlayerProfile> profiles) {
        this.currentGame = currentGame;
        this.savedGame = savedGame;
        this.records = records;
        this.profiles = profiles;
        this.catalog = buildCatalog();
        this.computer = new ComputerPlayer();
    }

    // The 15 things in the Store. Price 0 = the free default everyone has.
    private ArrayList<ShopItem> buildCatalog() {
        ArrayList<ShopItem> items = new ArrayList<ShopItem>();
        items.add(new ShopItem("tabby", "Orange Tabby", ShopItem.AVATAR, Game.CATS, 0));
        items.add(new ShopItem("siamese", "Siamese", ShopItem.AVATAR, Game.CATS, 10));
        items.add(new ShopItem("blackcat", "Black Cat", ShopItem.AVATAR, Game.CATS, 10));
        items.add(new ShopItem("graytabby", "Gray Tabby", ShopItem.AVATAR, Game.CATS, 10));
        items.add(new ShopItem("snowcat", "Snow White Cat", ShopItem.AVATAR, Game.CATS, 10));
        items.add(new ShopItem("doberman", "Doberman", ShopItem.AVATAR, Game.DOGS, 0));
        items.add(new ShopItem("golden", "Golden Retriever", ShopItem.AVATAR, Game.DOGS, 10));
        items.add(new ShopItem("dalmatian", "Dalmatian", ShopItem.AVATAR, Game.DOGS, 10));
        items.add(new ShopItem("husky", "Husky", ShopItem.AVATAR, Game.DOGS, 10));
        items.add(new ShopItem("beagle", "Beagle", ShopItem.AVATAR, Game.DOGS, 10));
        items.add(new ShopItem("party", "Party Hat", ShopItem.HAT, ShopItem.ANY_SIDE, 5));
        items.add(new ShopItem("tophat", "Top Hat", ShopItem.HAT, ShopItem.ANY_SIDE, 5));
        items.add(new ShopItem("crown", "Crown", ShopItem.HAT, ShopItem.ANY_SIDE, 5));
        items.add(new ShopItem("flowers", "Flower Crown", ShopItem.HAT, ShopItem.ANY_SIDE, 5));
        items.add(new ShopItem("cowboy", "Cowboy Hat", ShopItem.HAT, ShopItem.ANY_SIDE, 5));
        return items;
    }

    // ---------- Names and starting games ----------

    // Returns "" if the names are OK, otherwise a message saying what is wrong.
    // In Vs Computer, humanSide says which box is the human's; the other box says "Computer".
    public String checkNames(String catsName, String dogsName, String mode, String humanSide) {
        String cats = catsName.trim();
        String dogs = dogsName.trim();
        if (cats.equals("") || dogs.equals("")) {
            return "Both players need a name.";
        }
        if (cats.contains("|") || dogs.contains("|")) {
            return "Names can't contain the | character.";
        }
        boolean twoPlayers = mode.equals(Game.TWO_PLAYERS);
        boolean catsIsHuman = twoPlayers || humanSide.equals(Game.CATS);
        boolean dogsIsHuman = twoPlayers || humanSide.equals(Game.DOGS);
        if ((catsIsHuman && isComputerName(cats)) || (dogsIsHuman && isComputerName(dogs))) {
            return "\"Computer\" is the computer player's name. Please pick a different name.";
        }
        if (cats.equalsIgnoreCase(dogs)) {
            return "The two players need different names.";
        }
        return "";
    }

    private boolean isComputerName(String name) {
        return name.trim().equalsIgnoreCase(Game.COMPUTER_NAME);
    }

    // Starts a new game and returns "", or returns an error and keeps the old game.
    // In Vs Computer the side the human didn't pick is named "Computer".
    // An unfinished game is thrown away and NOT recorded (the UI asks "Are you sure?" first).
    public String startNewGame(String catsName, String dogsName, String mode, String humanSide) {
        String cats = catsName.trim();
        String dogs = dogsName.trim();
        if (mode.equals(Game.VS_COMPUTER)) {
            if (humanSide.equals(Game.CATS)) {
                dogs = Game.COMPUTER_NAME;
            } else {
                cats = Game.COMPUTER_NAME;
            }
        }
        String problem = checkNames(cats, dogs, mode, humanSide);
        if (!problem.equals("")) {
            return problem;
        }
        currentGame = new Game(savedSpelling(cats), savedSpelling(dogs), mode);
        return "";
    }

    // Play Again: same names, same sides, same mode.
    public String playAgain() {
        if (currentGame == null) {
            return "Start a game first: click Menu.";
        }
        currentGame = new Game(currentGame.getCatsName(), currentGame.getDogsName(), currentGame.getMode());
        return "";
    }

    // "kendra" becomes "Kendra" if Kendra already played, so one person's games stay together.
    private String savedSpelling(String typed) {
        for (String name : knownNames()) {
            if (name.equalsIgnoreCase(typed)) {
                return name;
            }
        }
        return typed;
    }

    // ---------- Playing ----------

    // The human's move. Returns "" or a message (taken square, game over...).
    // If this move ends the game, the game is recorded (once).
    public String playMove(int square) {
        if (currentGame == null) {
            return "Click Menu to start a game.";
        }
        if (isComputersTurn()) {
            return "Wait for the computer's move.";
        }
        return moveAndRecord(square);
    }

    // True in Vs Computer when the game isn't over and it is the computer's side's turn.
    public boolean isComputersTurn() {
        if (currentGame == null || currentGame.isOver()) {
            return false;
        }
        return currentGame.getWhoseTurn().equals(getComputerSide());
    }

    // The computer picks a square (smarter at higher levels) and plays it.
    public void playComputerMove() {
        if (!isComputersTurn()) {
            return;
        }
        int level = calculateLevel(getHumanName()).getLevel();
        int square = computer.chooseSquare(currentGame.getBoard(), getComputerSide(), level);
        moveAndRecord(square);
    }

    // tryMove refuses moves once the game is over, so finishGame runs only once per game.
    private String moveAndRecord(int square) {
        String message = currentGame.tryMove(square);
        if (message.equals("") && currentGame.isOver()) {
            records.add(currentGame.toRecord());
        }
        return message;
    }

    // Cats or Dogs for whichever side is named "Computer" in Vs Computer, else "".
    private String getComputerSide() {
        if (currentGame == null || !currentGame.getMode().equals(Game.VS_COMPUTER)) {
            return "";
        }
        if (currentGame.getCatsName().equals(Game.COMPUTER_NAME)) {
            return Game.CATS;
        }
        return Game.DOGS;
    }

    private String getHumanName() {
        if (currentGame.getCatsName().equals(Game.COMPUTER_NAME)) {
            return currentGame.getDogsName();
        }
        return currentGame.getCatsName();
    }

    // A game is on the board and not over yet.
    public boolean isGameInProgress() {
        return currentGame != null && !currentGame.isOver();
    }

    // In progress AND at least one move made (only then do we ask "Are you sure?").
    public boolean hasUnfinishedGame() {
        return isGameInProgress() && currentGame.getMoves().size() > 0;
    }

    // ---------- Save Game / Resume ----------

    // Pauses the current game so it can be resumed later. Only one saved game at a time.
    public String saveGame() {
        if (!isGameInProgress() || currentGame.getMoves().size() == 0) {
            return "Make a move first, then you can save the game.";
        }
        if (isComputersTurn()) {
            return "Wait for the computer's move, then save.";
        }
        savedGame = currentGame;
        currentGame = null;
        return "";
    }

    public String resumeSavedGame() {
        if (savedGame == null) {
            return "There is no saved game.";
        }
        currentGame = savedGame;
        savedGame = null;
        return "";
    }

    public boolean hasSavedGame() {
        return savedGame != null;
    }

    // ---------- History: filters, totals, levels, names ----------

    // Games where a player's name starts with nameStart (blank = everyone) AND the mode matches ("All" = any).
    public ArrayList<GameRecord> filterRecords(String nameStart, String mode) {
        ArrayList<GameRecord> matching = new ArrayList<GameRecord>();
        for (GameRecord record : records) {
            if (record.matches(nameStart, mode)) {
                matching.add(record);
            }
        }
        return matching;
    }

    // Wins/draws/losses for every player, counting only games of this mode.
    public ArrayList<PlayerTotals> calculateTotals(String mode) {
        ArrayList<PlayerTotals> totals = new ArrayList<PlayerTotals>();
        for (GameRecord record : records) {
            if (record.getMode().equals(mode)) {
                addTotal(totals, record, record.getCatsName());
                addTotal(totals, record, record.getDogsName());
            }
        }
        return totals;
    }

    private void addTotal(ArrayList<PlayerTotals> totals, GameRecord record, String name) {
        PlayerTotals playerTotals = findTotals(totals, name);
        if (playerTotals == null) {
            playerTotals = new PlayerTotals(name);
            totals.add(playerTotals);
        }
        playerTotals.addResult(record.getResultFor(name));
    }

    // The entry for this name (capitals don't matter), or null if there isn't one.
    public PlayerTotals findTotals(ArrayList<PlayerTotals> totals, String name) {
        for (PlayerTotals playerTotals : totals) {
            if (playerTotals.getName().equalsIgnoreCase(name.trim())) {
                return playerTotals;
            }
        }
        return null;
    }

    // Replays every game this player was in (both modes), oldest first.
    public PlayerLevel calculateLevel(String name) {
        PlayerLevel level = new PlayerLevel();
        for (GameRecord record : records) {
            if (record.hasPlayer(name)) {
                level.addResult(record.getResultFor(name));
            }
        }
        return level;
    }

    // Every human name in the history once (first spelling), for the name suggestions.
    public ArrayList<String> knownNames() {
        ArrayList<String> names = new ArrayList<String>();
        for (GameRecord record : records) {
            addNameOnce(names, record.getCatsName());
            addNameOnce(names, record.getDogsName());
        }
        return names;
    }

    private void addNameOnce(ArrayList<String> names, String name) {
        if (isComputerName(name)) {
            return;
        }
        for (String known : names) {
            if (known.equalsIgnoreCase(name)) {
                return;
            }
        }
        names.add(name);
    }

    // For the "Load sample games" button on the Statistics tab (handy for testing).
    // A sample game already in the history is skipped, so clicking twice never counts a game twice.
    // Returns "", or a message if every sample game was already there.
    public String addSampleRecords() {
        ArrayList<GameRecord> samples = new ArrayList<GameRecord>();
        samples.add(sample("Kendra", "Sam", Game.TWO_PLAYERS, Game.CATS_WIN, new int[] {0, 4, 1, 8, 2}));
        samples.add(sample("Sam", "Computer", Game.VS_COMPUTER, Game.DOGS_WIN, new int[] {0, 4, 8, 2, 1, 6}));
        samples.add(sample("Kendra", "Sam", Game.TWO_PLAYERS, Game.DRAW, new int[] {4, 0, 8, 2, 1, 7, 6, 3, 5}));
        samples.add(sample("Priya", "Kendra", Game.TWO_PLAYERS, Game.DOGS_WIN, new int[] {0, 4, 1, 2, 8, 6}));
        samples.add(sample("Kendra", "Computer", Game.VS_COMPUTER, Game.CATS_WIN, new int[] {4, 0, 2, 6, 3, 8, 5}));
        samples.add(sample("Marcus", "Priya", Game.TWO_PLAYERS, Game.CATS_WIN, new int[] {6, 0, 7, 1, 8}));
        samples.add(sample("Priya", "Computer", Game.VS_COMPUTER, Game.DRAW, new int[] {4, 0, 2, 6, 3, 5, 1, 7, 8}));
        int added = 0;
        for (GameRecord sample : samples) {
            if (!hasRecord(sample)) {
                records.add(sample);
                added++;
            }
        }
        if (added == 0) {
            return "The sample games are already loaded.";
        }
        return "";
    }

    // True if the history already has this exact game.
    private boolean hasRecord(GameRecord game) {
        for (GameRecord record : records) {
            if (record.isSameGameAs(game)) {
                return true;
            }
        }
        return false;
    }

    private GameRecord sample(String cats, String dogs, String mode, String result, int[] squares) {
        ArrayList<Move> moves = new ArrayList<Move>();
        for (int i = 0; i < squares.length; i++) {
            String side = Game.CATS;
            if (i % 2 == 1) {
                side = Game.DOGS;
            }
            moves.add(new Move(side, squares[i]));
        }
        return new GameRecord(cats, dogs, mode, result, moves);
    }

    // ---------- Store: profiles, coins, buying and wearing ----------

    // Finds this player's profile (capitals don't matter), or makes a new one.
    public PlayerProfile findProfile(String name) {
        for (PlayerProfile profile : profiles) {
            if (profile.getName().equalsIgnoreCase(name.trim())) {
                return profile;
            }
        }
        PlayerProfile profile = new PlayerProfile(name.trim());
        profiles.add(profile);
        return profile;
    }

    public ShopItem findItem(String itemId) {
        for (ShopItem item : catalog) {
            if (item.getId().equals(itemId)) {
                return item;
            }
        }
        return null;
    }

    // The computer owns everything for free, so players can change its look.
    public boolean owns(String name, ShopItem item) {
        return isComputerName(name) || findProfile(name).owns(item);
    }

    // 5 per win (any mode) + 5 per level gained, minus what the player has spent.
    public int getCoins(String name) {
        int wins = 0;
        for (GameRecord record : records) {
            if (record.hasPlayer(name) && record.getResultFor(name).equals(GameRecord.WIN)) {
                wins++;
            }
        }
        int earned = wins * COINS_PER_WIN + (calculateLevel(name).getLevel() - 1) * LEVEL_UP_COINS;
        int spent = 0;
        for (String itemId : findProfile(name).getOwnedItemIds()) {
            ShopItem item = findItem(itemId);
            if (item != null) {
                spent += item.getPrice();
            }
        }
        return earned - spent;
    }

    public String buy(String name, String itemId) {
        ShopItem item = findItem(itemId);
        if (item == null) {
            return "That item doesn't exist.";
        }
        if (isComputerName(name)) {
            return "The computer can't shop.";
        }
        PlayerProfile profile = findProfile(name);
        if (owns(name, item)) {
            return profile.getName() + " already owns the " + item.getName() + ".";
        }
        int coins = getCoins(name);
        if (coins < item.getPrice()) {
            return "Not enough coins. The " + item.getName() + " costs " + item.getPrice() + "; "
                    + profile.getName() + " has " + coins + ".";
        }
        profile.addItem(itemId);
        return "";
    }

    public String wear(String name, String itemId) {
        ShopItem item = findItem(itemId);
        if (!owns(name, item)) {
            return findProfile(name).getName() + " doesn't own the " + item.getName() + " yet.";
        }
        findProfile(name).wear(item);
        return "";
    }

    public void takeOff(String name, String itemId) {
        findProfile(name).takeOff(findItem(itemId));
    }

    // Names for the Store's "Who's shopping?" list: Computer first, then the current players, then everyone else.
    public ArrayList<String> shopperNames() {
        ArrayList<String> names = new ArrayList<String>();
        names.add(Game.COMPUTER_NAME);
        if (currentGame != null) {
            addNameOnce(names, currentGame.getCatsName());
            addNameOnce(names, currentGame.getDogsName());
        }
        for (String name : knownNames()) {
            addNameOnce(names, name);
        }
        for (PlayerProfile profile : profiles) {
            addNameOnce(names, profile.getName());
        }
        return names;
    }

    // ---------- Getters ----------

    public Game getCurrentGame() {
        return currentGame;
    }

    public Game getSavedGame() {
        return savedGame;
    }

    public ArrayList<GameRecord> getRecords() {
        return records;
    }

    public ArrayList<PlayerProfile> getProfiles() {
        return profiles;
    }

    // Items of one type and side, e.g. (AVATAR, DOGS) or (HAT, ANY_SIDE), in catalog order.
    public ArrayList<ShopItem> itemsOf(String type, String side) {
        ArrayList<ShopItem> items = new ArrayList<ShopItem>();
        for (ShopItem item : catalog) {
            if (item.getType().equals(type) && item.getSide().equals(side)) {
                items.add(item);
            }
        }
        return items;
    }
}
