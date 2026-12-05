# Class Design (Data Design)
<!-- Filled with /class-design. Due Mon Nov 30. Keep this TRUE as the code changes: Claude reads it before every feature. -->

## Big picture
`Arcade` is the manager: it owns the **current game** (`Game`) and the history (`ArrayList<GameRecord>`), and every
rule goes through it. The **moves are the source of truth**: a `Board` can always be rebuilt by replaying a move list,
which is how save/load and Review both work. The Swing UI only calls `Arcade` methods; model methods that can fail
return a `String` message (`""` = OK) that the UI shows (D8). `GameStore` saves/loads the `Arcade` as `|` text files.

## Class diagram
```mermaid
classDiagram
    class Arcade {
        -Game currentGame
        -Game savedGame
        -ArrayList~GameRecord~ records
        -ArrayList~PlayerProfile~ profiles
        -ArrayList~ShopItem~ catalog
        -ComputerPlayer computer
        +startNewGame(String, String, String, String) String
        +playAgain() String
        +playMove(int) String
        +filterRecords(String, String) ArrayList~GameRecord~
        +calculateTotals(String) ArrayList~PlayerTotals~
        +calculateLevel(String) PlayerLevel
        +knownNames() ArrayList~String~
    }
    class PlayerLevel {
        -int level
        -int progress
        +addResult(String)
        +getWinsNeeded() int
    }
    class Game {
        -String catsName
        -String dogsName
        -String mode
        -ArrayList~Move~ moves
        -Board board
        -String result
        +tryMove(int) String
        +getWhoseTurn() String
        +toRecord() GameRecord
    }
    class Board {
        -String[] squares
        +place(int, String)
        +getWinner() String
        +isFull() boolean
    }
    class Move {
        -String side
        -int square
    }
    class GameRecord {
        -String catsName
        -String dogsName
        -String mode
        -String result
        -ArrayList~Move~ moves
        +matches(String, String) boolean
        +getResultFor(String) String
        +boardAfter(int) Board
    }
    class PlayerTotals {
        -String name
        -int wins
        -int draws
        -int losses
        +addResult(String)
    }
    class ComputerPlayer {
        +chooseSquare(Board, String, int) int
        +chooseSmartSquare(Board, String) int
    }
    class GameStore {
        +save(Arcade)
        +load() Arcade
    }
    class MainWindow
    Arcade "1" --> "0..1" Game : current game
    Arcade "1" --> "*" GameRecord : history
    Arcade --> ComputerPlayer
    Arcade ..> PlayerTotals : calculates
    Arcade ..> PlayerLevel : calculates
    Game "1" --> "1" Board
    Game "1" --> "*" Move
    GameRecord "1" --> "*" Move
    GameStore ..> Arcade : saves / loads
    MainWindow --> Arcade : calls methods
```

## Classes
Shared `String` constants live in `Game`: `CATS = "Cats"`, `DOGS = "Dogs"`, `TWO_PLAYERS = "Two Players"`,
`VS_COMPUTER = "Vs Computer"`, `CATS_WIN = "Cats win"`, `DOGS_WIN = "Dogs win"`, `DRAW = "Draw"`,
`IN_PROGRESS = "In progress"`, `COMPUTER_NAME = "Computer"`. Squares are numbered `0`–`8` (left to right, top to bottom);
the board shows no numbers, the Review move list shows 1–9 (D9, D18). All numbers are `int` (no money/decimals in this project).

### `Move` — model
**Responsibility:** One move: which side claimed which square. Never changes after it is made.

| Fields (all private) | Type | Meaning |
|---|---|---|
| side | String | `Game.CATS` or `Game.DOGS` |
| square | int | 0–8 |

| Method | Purpose |
|---|---|
| `Move(String side, int square)` constructor | |
| `getSide()`, `getSquare()` | getters (no setters) |
| `toString()` | e.g. `"Cats took square 5"` (shows square + 1) |

**CSC110 concepts shown:** class with private fields, constructor, getters, `toString`, immutable object.

### `Board` — model
**Responsibility:** The 9 squares. Places a piece and checks for a win (8 lines) or a full board. Doesn't know whose turn it is.

| Fields (all private) | Type | Meaning |
|---|---|---|
| squares | String[] (length 9) | each is `""` (empty), `Game.CATS` or `Game.DOGS` |

| Method | Purpose |
|---|---|
| `Board()` constructor | all 9 squares empty |
| `getSquare(int square)` | what is in a square |
| `isEmpty(int square)` | true if nobody has taken it |
| `place(int square, String side)` | puts a side on a square (`Game` checks legality first) |
| `isFull()` | loop: true if no square is empty |
| `getWinner()` | `Game.CATS`, `Game.DOGS`, or `""`: the side on the winning line from `getWinningLine()` |
| `private lineWinner(int a, int b, int c)` | the side if all three squares match and aren't empty, else `""` |
| `getWinningLine()` | loops over the 8 lines (3 rows, 3 columns, 2 diagonals) with `lineWinner`; the 3 winning square numbers, or `null`. Also used for highlighting |
| `copy()` | a new `Board` with the same squares (lets the computer "try" a move without changing the real board) |

**CSC110 concepts shown:** arrays, `for` loops, helper methods with parameters/return values, `String.equals`.

### `Game` — model (the current game)
**Responsibility:** One game being played: the players, the mode, the moves so far and the board. Decides whose turn
it is, rejects illegal moves, and notices when the game is won or drawn.

| Fields (all private) | Type | Meaning |
|---|---|---|
| catsName | String | Cats player's name |
| dogsName | String | Dogs player's name (`"Computer"` in Vs Computer) |
| mode | String | `TWO_PLAYERS` or `VS_COMPUTER` |
| moves | ArrayList&lt;Move&gt; | move history, in order |
| board | Board | the squares right now |
| result | String | `IN_PROGRESS`, `CATS_WIN`, `DOGS_WIN` or `DRAW` |

| Method | Purpose |
|---|---|
| `Game(String catsName, String dogsName, String mode)` constructor | empty board, no moves, `IN_PROGRESS` (names already checked by `Arcade`) |
| `getWhoseTurn()` | `CATS` if the number of moves is even, else `DOGS` (Cats first, D1) |
| `getCurrentPlayerName()` | name of the player whose turn it is (for "Cats turn: Kendra") |
| `tryMove(int square)` | returns `""` and makes the move, or an error: game over / square not 0–8 / square taken. Then updates `result` |
| `private updateResult()` | winner → `CATS_WIN`/`DOGS_WIN`; else full board → `DRAW` |
| `isOver()` | `result` is not `IN_PROGRESS` |
| `toRecord()` | makes a `GameRecord` from this finished game (added with F6) |
| getters | `getCatsName`, `getDogsName`, `getMode`, `getMoves`, `getBoard`, `getResult` |

**CSC110 concepts shown:** `ArrayList` of objects, object holding other objects, `static final` constants, `if/else`, `%` (even/odd).

### `GameRecord` — model
**Responsibility:** A finished game in the history: names, mode, result and full move list. Answers questions for
filtering, totals and review. Never changes after it is made.

| Fields (all private) | Type | Meaning |
|---|---|---|
| catsName, dogsName | String | the two players |
| mode | String | `TWO_PLAYERS` or `VS_COMPUTER` |
| result | String | `CATS_WIN`, `DOGS_WIN` or `DRAW` |
| moves | ArrayList&lt;Move&gt; | every move, in order |

| Method | Purpose |
|---|---|
| `GameRecord(String catsName, String dogsName, String mode, String result, ArrayList<Move> moves)` | |
| `hasPlayer(String name)` | true if either name matches, ignoring capitals (D5) |
| `matches(String name, String mode)` | filter test: either player's name **starts with** `name` ignoring capitals (blank = any player), `"All"` = any mode (D6) |
| `getResultFor(String name)` | `"Win"`, `"Draw"` or `"Loss"` for that player |
| `boardAfter(int moveCount)` | a new `Board` with the first `moveCount` moves replayed (for Review, D7) |
| getters | no setters |

**CSC110 concepts shown:** `equalsIgnoreCase`, `for` loop over an `ArrayList`, methods that return objects.

### `PlayerTotals` — model
**Responsibility:** One player's wins, draws and losses. Always built fresh from the records by `Arcade`, never saved,
so it can't drift or double-count.

| Fields (all private) | Type | Meaning |
|---|---|---|
| name | String | first spelling seen in the records (D10) |
| wins, draws, losses | int | counts |

| Method | Purpose |
|---|---|
| `PlayerTotals(String name)` constructor | all counts 0 |
| `addResult(String outcome)` | adds 1 to wins/draws/losses for `"Win"`/`"Draw"`/`"Loss"` |
| getters, `toString()` | e.g. `"Kendra: 3 W / 1 D / 2 L"` |

**CSC110 concepts shown:** counters, `if/else if`, small focused class.

### `PlayerLevel` — model *(Should feature F12, D15, D22)*
**Responsibility:** One player's level (1–5, from games in **both** modes) and their progress toward the next level. The same level sets how smart the computer plays. Built fresh by
`Arcade.calculateLevel` from the records, never saved, just like `PlayerTotals`.

| Fields / constants | Type | Meaning |
|---|---|---|
| `MAX_LEVEL` | static final int | 5 |
| `WINS_NEEDED` | static final int[] | `{0, 10, 10, 10, 10}`: `WINS_NEEDED[level]` = progress needed to leave that level |
| level | int | starts at 1, never goes down |
| progress | int | wins − losses since the last level-up, never below 0 |

| Method | Purpose |
|---|---|
| `PlayerLevel()` constructor | level 1, progress 0 |
| `addResult(String outcome)` | at `MAX_LEVEL`: nothing. `"Win"` → progress + 1, and if it reaches `WINS_NEEDED[level]` → level + 1, progress = 0. `"Loss"` → progress − 1 if above 0. `"Draw"` → nothing |
| `getWinsNeeded()` | `WINS_NEEDED[level]`, or 0 at max level (the progress bar's maximum) |
| `getLevel()`, `getProgress()` | getters |

**CSC110 concepts shown:** counters, `static final` array constant, `if/else if`, array indexing.

### `ShopItem` — model *(Could feature F16, D21)*
**Responsibility:** One thing for sale in the store. Never changes. The catalog is a fixed `ArrayList<ShopItem>` made in `Arcade`'s constructor.

| Fields (all private) | Type | Meaning |
|---|---|---|
| id | String | e.g. `"siamese"`, `"tophat"` (what gets saved) |
| name | String | e.g. `"Siamese"` |
| type | String | `ShopItem.AVATAR` or `ShopItem.HAT` |
| side | String | `Game.CATS` / `Game.DOGS` for avatars, `"Any"` for hats |
| price | int | 0 = free default everyone owns; avatars 10, hats 5 |
| imageFile | String | e.g. `"images/siamese.png"` |

**CSC110 concepts shown:** class with private fields, constructor, getters, `static final` constants.

### `PlayerProfile` — model *(Could feature F16, D21)*
**Responsibility:** What one player has bought and is wearing. One per name (ignoring capitals). Does **not** store coins.

| Fields (all private) | Type | Meaning |
|---|---|---|
| name | String | first spelling seen |
| ownedItemIds | ArrayList&lt;String&gt; | ids of items bought (free defaults not listed) |
| catAvatarId, dogAvatarId | String | worn when playing Cats / Dogs (defaults `"tabby"`, `"doberman"`) |
| hatId | String | `""` = no hat |

| Method | Purpose |
|---|---|
| `PlayerProfile(String name)` | nothing bought, default avatars, no hat |
| `owns(ShopItem item)` | price 0, or its id is in `ownedItemIds` |
| `addItem(String id)`, `wear(ShopItem item)`, `takeOff(ShopItem item)` | change only this profile (`Arcade` checks the rules first) |
| getters | |

**CSC110 concepts shown:** `ArrayList<String>`, `contains`, `if/else` on the item type.

### `ComputerPlayer` — model
**Responsibility:** Chooses the computer's move. At level 1 it's a random empty square; each higher level makes a smart move more often (D15).

| Fields (all private) | Type | Meaning |
|---|---|---|
| random | Random | random number maker |

| Method | Purpose |
|---|---|
| `ComputerPlayer()` constructor | |
| `chooseSquare(Board board, String side, int level)` | smart move if `random.nextInt(4) < level - 1` (level 1 = never, level 5 = always), else `chooseRandomSquare` |
| `chooseSmartSquare(Board board, String side)` | 1. a square that wins for `side`, else 2. a square that blocks the other side's win, else 3. center (4), else 4. a corner, else random. Public so it can be tested without randomness |
| `private findWinningSquare(Board board, String side)` | for each empty square: `board.copy()`, place `side`, `getWinner()` equals `side`? → return it; else -1 |
| `private chooseRandomSquare(Board board)` | builds an `ArrayList<Integer>` of empty squares and returns a random one |

**CSC110 concepts shown:** `ArrayList<Integer>`, `Random`, loop + `if`, methods calling helper methods, returning -1 for "not found".

### `Arcade` — manager
**Responsibility:** Owns the current game, the saved (paused) game, the list of game records, the players' Store profiles
and the Store catalog, and enforces the app-wide rules: valid names, starting/restarting, the computer's reply, adding each
finished game to the history exactly once, filters, totals, levels, coins and buying.

| Fields (all private) | Type | Meaning |
|---|---|---|
| currentGame | Game | the game on screen; `null` before the first game |
| savedGame | Game | the one paused game from **Save Game** (D23), or `null` |
| records | ArrayList&lt;GameRecord&gt; | all finished games, oldest first |
| profiles | ArrayList&lt;PlayerProfile&gt; | one Store profile per player name (D21) |
| catalog | ArrayList&lt;ShopItem&gt; | every Store item; built in code by `buildCatalog()`, never saved |
| computer | ComputerPlayer | picks moves in Vs Computer |

| Method | Purpose |
|---|---|
| `Arcade()` constructor | no current game, empty history |
| `Arcade(Game currentGame, Game savedGame, ArrayList<GameRecord> records, ArrayList<PlayerProfile> profiles)` | used by `GameStore.load` |
| `checkNames(String cats, String dogs, String mode, String humanSide)` | `""` or an error: blank, same name, a human named "Computer", contains `\|` (D5, D11). `humanSide` only matters in Vs Computer |
| `startNewGame(String cats, String dogs, String mode, String humanSide)` | trims names, checks them, makes a new `Game`. In Vs Computer the side the human didn't pick is named "Computer" (D12); if that is Cats, the computer makes the first move right away. Throws away an unfinished game (D2); the UI asks "Are you sure?" first |
| `private getComputerSide()` | `CATS` or `DOGS` for whichever side is named "Computer" in Vs Computer, else `""`. Used by `playMove` and `startNewGame` |
| `playAgain()` | starts a new game with the current game's names, mode and sides (D14). Returns an error if there is no current game |
| `saveGame()` | `""` or an error: no game in progress / no moves yet / computer's turn. Moves `currentGame` into `savedGame` (replacing any older one) and sets `currentGame` to `null` (D23) |
| `resumeSavedGame()` | `""` or "no saved game". Moves `savedGame` back to `currentGame` with the same players and moves |
| `hasSavedGame()` | true if `savedGame` isn't `null` (the Menu dialog shows Resume; the Store stays locked) |
| `hasUnfinishedGame()` | true if there is a current game that isn't over **and has at least one move** (UI uses it to decide whether to ask "Are you sure?") |
| `isGameInProgress()` | a game is on the board and not over (the Store is locked then) |
| `playMove(int square)` | the human's move: refused while it's the computer's turn; otherwise `moveAndRecord`. Returns the message (D25) |
| `isComputersTurn()` / `playComputerMove()` | in Vs Computer: is it the computer side's turn? Then `computer.chooseSquare(board, computerSide, calculateLevel(humanName).getLevel())` and `moveAndRecord` it. `MainWindow` calls this 0.5 s after the human's move (D25) |
| `private getHumanName()` | in Vs Computer, the name that isn't "Computer" |
| `private moveAndRecord(int square)` | `tryMove`; if that move ended the game, `records.add(currentGame.toRecord())`. `tryMove` refuses moves after the end, so each game is recorded **once** |
| `addSampleRecords()` | adds the 7 prototype sample games (the "Load sample games" button), skipping any already in the history (`GameRecord.isSameGameAs`). Returns `""` or "already loaded" (D27) |
| `shopperNames()`, `itemsOf(type, side)`, `findItem(id)`, `owns(name, item)` | Store helpers |
| `filterRecords(String name, String mode)` | new list of records where `record.matches(name, mode)` |
| `calculateTotals(String mode)` | loop over records **of that mode only** (D16), for both players: find or create their `PlayerTotals`, `addResult` |
| `calculateLevel(String name)` | new `PlayerLevel`; loop over records in order, for each record (any mode, D22) that `hasPlayer(name)`: `addResult(record.getResultFor(name))` |
| `findProfile(String name)` | find-or-create the `PlayerProfile` for that name (ignoring capitals). "Computer" has one too: it owns everything for free, so players can change its look (D21) |
| `getCoins(String name)` | `5 × wins` (from records, any mode) `+ 5 × (calculateLevel(name).getLevel() − 1)` − prices of that profile's items |
| `buy(String name, String itemId)` | `""` or an error: no such item, the computer, already owned, not enough coins. Then adds the item to **that** profile only |
| `wear(String name, String itemId)` / `takeOff(...)` | `""` or "doesn't own it yet". Taking off an avatar goes back to the free default |
| `knownNames()` | every player name in the records once (first spelling, ignoring capitals), not "Computer". For the name suggestions (D19) |
| `findTotals(ArrayList<PlayerTotals> list, String name)` | the matching entry (ignoring capitals) or `null`. Public because the Play tab's scoreboard uses it |
| `getCurrentGame()`, `getRecords()` | getters |

**CSC110 concepts shown:** the "manager" pattern, `ArrayList` of objects, building a new filtered list, find-or-create loop, `null` checks, `private` helper methods.

### `GameStore` — file store
**Responsibility:** Saves the `Arcade` to four text files (`records.txt`, `current.txt`, `saved.txt`, `players.txt`) and loads it back. Never shows anything on screen.

| Fields (all private) | Type | Meaning |
|---|---|---|
| folder | String | `"data"` in the app; tests use a folder inside `out/` so they never touch real saves (D26) |

| Method | Purpose |
|---|---|
| `GameStore(String folder)` | |
| `save(Arcade arcade)` | rewrites the files. `current.txt` gets one line if the game is unfinished, otherwise it is left empty; `saved.txt` the same for the saved game (D23) |
| `load()` | returns an `Arcade`. Missing or empty files → empty history / no current game (no crash). Bad lines are skipped |
| `private lineToRecord(String line)` / `lineToProfile(String line)` | one line → a record / a Store profile (`null` if the line is broken) |
| `private movesToText(ArrayList<Move> moves)` / `textToMoves(String text)` | `"4,0,8"` ↔ moves (sides alternate starting with Cats) |
| `private lineToGame(String line)` | makes a `Game` and **replays** each saved square with `tryMove`, so the board, turn and result are rebuilt by the same rules (used for `current.txt` and `saved.txt`) |

**CSC110 concepts shown:** `String.split`, `Integer.parseInt`, string building in a loop. *BEYOND CSC110:* file reading/writing and `try/catch`, kept in this one class.

### UI classes (Swing) — UI
Confirmed by the prototype (`docs/04-ui-prototype.md`). Each one only calls `Arcade` (or reads what `Arcade` returns); `MainWindow.saveAll()` calls `GameStore.save` after every change (D4). Theme colors are `Color` constants in one UI class (`Theme`), never in the model.

| Class | Job |
|---|---|
| `Main` | entry point: `GameStore.load()`, then opens `MainWindow` and pops up the New Game dialog (Cancel keeps a saved unfinished game) |
| `MainWindow` (extends JFrame) | title, our own Play / Statistics / Store tab buttons (a `CardLayout` shows one page), **Menu** button top right. Store lock + fading note, "Are you sure?" (`JOptionPane`), computer move after a 0.5 s `Timer` (D25), game-over pop-ups and "Level Up!", saving |
| `PlayPanel` (extends JPanel) | the Play tab: status line, board, error line, a **Level** box per human player (`JProgressBar`, D22), Game box with **Play Again** (flashes while the game is over) and **Save Game / Resume Game** (D23), Scoreboard + coins, sitting pets |
| `BoardPanel` (extends JPanel) | the 3×3 board of `JButton`s showing each side's avatar (with hat) from `Pictures`; gold outline on the winning line. Clickable on Play; disabled (but in full color) in Review |
| `SetupDialog` (extends JDialog) | "unfinished game" note; step 1: Resume saved game, Two Players / Vs Computer, Go to Store, Cancel. Step 2: "You play as", names as editable `JComboBox`es filled from `knownNames()` (computer's box locks to "Computer"), level note, `checkNames` messages, < Back / Start / Cancel |
| `StatisticsPanel` (extends JPanel) | inner tabs: **Game Results** (name box filters as you type + mode dropdown + Clear, table, Review selected game, Load sample games) and **Player Totals** (one table per mode from `calculateTotals(mode)`), sitting pets |
| `StorePanel` (extends JPanel) | the Store tab: "Who's shopping?", coins, As Cats / As Dogs previews, Dogs / Cats / Hats cards with Buy / Wear / Take off |
| `TitlePanel` (extends JPanel) | "Tic-Tac-Toe" with paw pictures for the hyphens and the bouncing ball (a `Timer`) |
| `PetsPanel` (extends JPanel) | the sitting cat and dog wearing the current players' looks |
| `Overlay` (extends JComponent) | the window's glass pane: "You Win!" + confetti, "Draw!", "You Lose!" + rain cloud (gone after 3 s), and red notes that fade after 4.5 s |
| `Theme` | the prototype's colors and font, and helpers for styled buttons, tabs and boxes |
| `Pictures` | loads `images/*.png` (made from the prototype's drawings, D24) and builds avatar + hat, sitting pet, and tile pictures |
| `ReviewDialog` (extends JDialog) | `BoardPanel` (not clickable) + Previous / Next using `record.boardAfter(n)`, the text move list, Close. The window ✕ does nothing (`DO_NOTHING_ON_CLOSE`) |

## Where the rules live
| Rule | Class.method |
|---|---|
| Move only on an empty square, 0–8, while the game isn't over | `Game.tryMove` |
| Cats first, then sides alternate | `Game.getWhoseTurn` |
| Win = 3 in a row/column/diagonal | `Board.getWinner` / `Board.lineWinner` |
| Draw = board full and no winner | `Game.updateResult` (uses `Board.isFull`) |
| Names: trimmed, not blank, not the same, human not "Computer", no `\|` | `Arcade.checkNames` |
| Vs Computer: human picks a side, the other side is "Computer" | `Arcade.startNewGame` |
| Computer: random at level 1, smart (win, block, center, corner) more often at each level | `ComputerPlayer.chooseSquare` / `chooseSmartSquare` |
| Level: win +1, loss −1 (not below 0), draw 0, games in both modes count (D22); 10 per level to level up; never drops | `PlayerLevel.addResult`, `Arcade.calculateLevel` |
| Play Again keeps the same names, sides and mode | `Arcade.playAgain` |
| Name suggestions: saved names, once each, not "Computer" | `Arcade.knownNames` |
| Computer moves first if it is Cats | `Arcade.startNewGame` |
| Computer replies right after the human's move | `Arcade.playComputerMove` (MainWindow calls it 0.5 s later) |
| A finished game is recorded exactly once; abandoned games are never recorded | `Arcade.moveAndRecord` (records only on the move that ends the game) |
| Filter by player name AND mode | `GameRecord.matches`, `Arcade.filterRecords` |
| Totals calculated from records, per mode, names matched ignoring capitals | `Arcade.calculateTotals(mode)`, `GameRecord.getResultFor` |
| Missing save file → start fresh | `GameStore.load` |

## Save file format
Two files in `data/` (D11). Squares are `0`–`8`, separated by commas. Sides aren't written down because Cats always move first.

`data/records.txt`: one finished game per line, `catsName|dogsName|mode|result|moves`
```
Kendra|Sam|Two Players|Cats win|0,4,1,8,2
Sam|Computer|Vs Computer|Dogs win|0,4,8,2,1,6
Kendra|Sam|Two Players|Draw|4,0,8,2,1,7,6,3,5
```

`data/current.txt`: the unfinished game (or empty), `catsName|dogsName|mode|moves`
```
Kendra|Computer|Vs Computer|4,0
```
`data/saved.txt` *(D23)*: the one game paused with **Save Game** (or empty), same format as `current.txt`. It is loaded by
replaying the moves, just like `current.txt`. Looks come from `players.txt`, and the Store is locked while a game is saved, so they can't change in between.

A sample `records.txt` ships in the repo so the instructor sees history right away.
Computer levels and totals are **not** saved: both are recalculated from `records.txt` (D15, D16), so the format is unchanged.
Pictures: `images/face_<id>.png`, `hat_<id>.png`, `body_<id>.png`, `paw.png`, `cloud.png`, made from the prototype's drawings (D18, D24).

`data/players.txt` *(Could F16, D21)*: one profile per line, `name|ownedItemIds|catAvatarId|dogAvatarId|hatId`. Coins are not saved (calculated). A player with no line gets the defaults, so older saves load fine.
```
Kendra|siamese,tophat|siamese|doberman|tophat
Sam||tabby|doberman|
```

## Changes from the original design
Checked against the code on Dec 4 for the final write-up. The Store (F16) and Save Game (F17) were added late
(D21, D23, D26), and `Arcade`'s entry above hadn't caught up. Updated:
- `Arcade` has three more fields: `savedGame`, `profiles` and `catalog` (also added to the class diagram).
- The loading constructor now also takes the saved game and the profiles: `Arcade(currentGame, savedGame, records, profiles)`.
- `findTotals` is `public`, not `private`, because the scoreboard in `PlayPanel` looks up one player's totals.

Everything else (class names, which class owns each rule, the save file format) matches the code.
