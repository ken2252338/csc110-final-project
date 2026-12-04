import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

// Saves the Arcade to plain text files (fields split by |) and loads it back.
// records.txt = finished games, current.txt = the game on the board, saved.txt = the paused game,
// players.txt = Store profiles. Missing files just mean "nothing saved yet". Never shows anything on screen.
public class GameStore {
    private String folder;

    // folder is "data" for the real app; tests use a different folder so they never touch real saves.
    public GameStore(String folder) {
        this.folder = folder;
    }

    // ---------- Saving ----------

    public void save(Arcade arcade) {
        ArrayList<String> recordLines = new ArrayList<String>();
        for (GameRecord record : arcade.getRecords()) {
            recordLines.add(record.getCatsName() + "|" + record.getDogsName() + "|" + record.getMode() + "|"
                    + record.getResult() + "|" + movesToText(record.getMoves()));
        }
        writeLines("records.txt", recordLines);
        writeLines("current.txt", unfinishedGameLines(arcade.getCurrentGame()));
        writeLines("saved.txt", unfinishedGameLines(arcade.getSavedGame()));
        ArrayList<String> playerLines = new ArrayList<String>();
        for (PlayerProfile profile : arcade.getProfiles()) {
            playerLines.add(profile.getName() + "|" + String.join(",", profile.getOwnedItemIds()) + "|"
                    + profile.getCatAvatarId() + "|" + profile.getDogAvatarId() + "|" + profile.getHatId());
        }
        writeLines("players.txt", playerLines);
    }

    // One line for an unfinished game, or no lines (finished games are already in records.txt).
    private ArrayList<String> unfinishedGameLines(Game game) {
        ArrayList<String> lines = new ArrayList<String>();
        if (game != null && !game.isOver()) {
            lines.add(game.getCatsName() + "|" + game.getDogsName() + "|" + game.getMode() + "|"
                    + movesToText(game.getMoves()));
        }
        return lines;
    }

    // "4,0,8": only the squares; sides alternate starting with Cats.
    private String movesToText(ArrayList<Move> moves) {
        String text = "";
        for (int i = 0; i < moves.size(); i++) {
            if (i > 0) {
                text = text + ",";
            }
            text = text + moves.get(i).getSquare();
        }
        return text;
    }

    private void writeLines(String fileName, ArrayList<String> lines) {
        new File(folder).mkdirs();
        // BEYOND CSC110: PrintWriter writes text to a file; try/catch handles "the file can't be written".
        try {
            PrintWriter out = new PrintWriter(new File(folder, fileName));
            for (String line : lines) {
                out.println(line);
            }
            out.close();
        } catch (FileNotFoundException e) {
            System.out.println("Could not save " + fileName + ": " + e.getMessage());
        }
    }

    // ---------- Loading ----------

    public Arcade load() {
        ArrayList<GameRecord> records = new ArrayList<GameRecord>();
        for (String line : readLines("records.txt")) {
            GameRecord record = lineToRecord(line);
            if (record != null) {
                records.add(record);
            }
        }
        Game current = firstGame(readLines("current.txt"));
        Game saved = firstGame(readLines("saved.txt"));
        ArrayList<PlayerProfile> profiles = new ArrayList<PlayerProfile>();
        for (String line : readLines("players.txt")) {
            PlayerProfile profile = lineToProfile(line);
            if (profile != null) {
                profiles.add(profile);
            }
        }
        return new Arcade(current, saved, records, profiles);
    }

    // A missing file gives an empty list, so the app starts fresh instead of crashing.
    private ArrayList<String> readLines(String fileName) {
        ArrayList<String> lines = new ArrayList<String>();
        // BEYOND CSC110: Scanner can read a File; try/catch handles "the file isn't there".
        try {
            Scanner in = new Scanner(new File(folder, fileName));
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (!line.equals("")) {
                    lines.add(line);
                }
            }
            in.close();
        } catch (FileNotFoundException e) {
            // no file yet: nothing saved
        }
        return lines;
    }

    // catsName|dogsName|mode|result|moves, or null if the line is broken.
    private GameRecord lineToRecord(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 5) {
            return null;
        }
        ArrayList<Move> moves = textToMoves(parts[4]);
        if (moves == null) {
            return null;
        }
        return new GameRecord(parts[0], parts[1], parts[2], parts[3], moves);
    }

    // The first good game line, or null.
    private Game firstGame(ArrayList<String> lines) {
        for (String line : lines) {
            Game game = lineToGame(line);
            if (game != null) {
                return game;
            }
        }
        return null;
    }

    // catsName|dogsName|mode|moves. The moves are REPLAYED with tryMove,
    // so the board, the turn and the result are rebuilt by the same rules as normal play.
    private Game lineToGame(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 4) {
            return null;
        }
        ArrayList<Move> moves = textToMoves(parts[3]);
        if (moves == null) {
            return null;
        }
        Game game = new Game(parts[0], parts[1], parts[2]);
        for (Move move : moves) {
            if (!game.tryMove(move.getSquare()).equals("")) {
                return null;
            }
        }
        return game;
    }

    // "4,0,8" -> moves (Cats, Dogs, Cats...). null if a number is broken or not 0-8.
    private ArrayList<Move> textToMoves(String text) {
        ArrayList<Move> moves = new ArrayList<Move>();
        if (text.trim().equals("")) {
            return moves;
        }
        String[] squares = text.split(",");
        for (int i = 0; i < squares.length; i++) {
            String side = Game.CATS;
            if (i % 2 == 1) {
                side = Game.DOGS;
            }
            // BEYOND CSC110: parseInt "throws" an error for text like "x"; catch turns that into "skip this line".
            try {
                int square = Integer.parseInt(squares[i].trim());
                if (square < 0 || square > 8) {
                    return null;
                }
                moves.add(new Move(side, square));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return moves;
    }

    // name|ownedIds|catAvatar|dogAvatar|hat
    private PlayerProfile lineToProfile(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 5) {
            return null;
        }
        PlayerProfile profile = new PlayerProfile(parts[0]);
        if (!parts[1].equals("")) {
            String[] owned = parts[1].split(",");
            for (String itemId : owned) {
                profile.addItem(itemId);
            }
        }
        profile.setLook(parts[2], parts[3], parts[4]);
        return profile;
    }
}
