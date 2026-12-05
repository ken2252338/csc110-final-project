# Concept Map
<!-- Filled by /final-writeup (Part 1). Line numbers checked on 2026-12-04. Mark your top 3 with ⭐ for the slides. -->

Each row links a CSC110 concept to the best place it shows up in my code. Most examples come from the
**model classes** (`Arcade`, `Game`, `Board`, `GameRecord`, `PlayerLevel`, …) because those are plain
Java with no Swing.

## CSC110 concepts in my code
| Concept | Where (File:line → method) | How it's used here |
|---|---|---|
| Variables & types (`int`, `boolean`, `String`) | `Game.java:17` → fields of `Game` | A game is stored as `String` names, mode and result, plus an `ArrayList<Move>` and a `Board`. |
| | `Arcade.java:66` → `checkNames()` | `boolean twoPlayers`, `catsIsHuman`, `dogsIsHuman` store yes/no answers so the `if` below reads like a sentence. |
| Calculations & `%` | `Game.java:36` → `getWhoseTurn()` | `moves.size() % 2 == 0` means an even number of moves so far, so it's Cats' turn (Cats always go first). |
| | `Arcade.java:355` → `getCoins()` | Coins = wins × 5 + levels gained × 5, minus the price of everything the player bought. |
| Casting | `PlayPanel.java:261` → color blend helper | `(int)` turns a `double` color value back into a whole number. Only used in UI code; the model doesn't need casting. |
| Constructors & `this` | `Game.java:25` → `Game(...)` | Sets the names and mode from the parameters and starts with an empty move list, a new `Board` and result `"In progress"`. |
| | `Arcade.java:18` → `Arcade()` | The no-argument constructor calls the full one with `this(...)` and empty lists, so a brand-new arcade starts with no history. |
| Encapsulation (`private` + getters) | `PlayerTotals.java:4` → fields + `getWins()` | Wins/draws/losses are `private` and there are **no setters**: the only way to change them is `addResult()`, so they can't be set to nonsense. |
| `toString` | `PlayerTotals.java:44` → `toString()` | Builds text like `"Kendra: 3 W / 1 D / 2 L"` with string concatenation. |
| Objects holding other objects | `Game.java:20-21` → fields | A `Game` *has* a `Board` and a list of `Move` objects; `Arcade` has lists of `GameRecord`s and `PlayerProfile`s. |
| Methods: parameters & return values | `Game.java:50` → `tryMove(int square)` | Takes a square number and returns `""` if the move worked or an error message if it didn't, so the UI just shows whatever comes back. |
| Breaking a problem into methods | `ComputerPlayer.java:23` → `chooseSmartSquare()` | The computer's strategy is five small steps: win → block → center → corner → random, each using helper methods `findWinningSquare()` and `otherSide()`. |
| `if / else if / else` | `Game.java:67` → `updateResult()` | Checks for a Cats winner, else a Dogs winner, else a full board (draw). |
| | `PlayerLevel.java:17` → `addResult()` | Win adds progress (and levels up at 10); a loss takes 1 away but never below 0; a draw does nothing. |
| Boolean logic (`&&`, `\|\|`, `!`) & validation | `Arcade.java:57` → `checkNames()` | Rejects blank names, names with `\|`, a human named "Computer", and two players with the same name, returning a message for each. |
| | `Board.java:61` → `lineWinner()` | `!isEmpty(a) && a == b && b == c` checks whether three squares hold the same piece. |
| `for` loop (index) | `Board.java:27` → `isFull()` | Goes through squares 0–8; returns `false` as soon as one is empty. |
| | `GameRecord.java:53` → `boardAfter()` | Replays only the first `moveCount` moves onto a new board, which is how Review steps through a game. |
| Enhanced for-each | `Arcade.java:235` → `calculateTotals()` | Goes through every `GameRecord` and adds each player's win/draw/loss to their totals. |
| `while` loop | `GameStore.java:101` → `readLines()` | `while (in.hasNextLine())` reads a save file one line at a time. (The file reading is beyond CSC110; the loop is not.) |
| Accumulators & counters | `Arcade.java:349` → `getCoins()` | `wins++` counts wins in one loop; `spent += item.getPrice()` adds up money spent in another. |
| `ArrayList` (`add`, `get`, `size`, `contains`) | `ComputerPlayer.java:58` → `chooseRandomSquare()` | Builds a list of empty squares with `add`, then picks one with `get(random index < size())`. |
| | `PlayerProfile.java:25` → `owns()` | `ownedItemIds.contains(id)` checks whether the player bought an item. |
| Searching a list | `Arcade.java:322` → `findProfile()` | Loops through profiles looking for a name (capitals don't matter); if none is found, it makes a new one and adds it. |
| Filtering into a new list | `Arcade.java:222` → `filterRecords()` | Makes a new `ArrayList` and adds only the records whose player name and mode match. Powers the Statistics search box. |
| 1D arrays | `Board.java:4` → `squares` | The board is a `String[9]`: each square is `""`, `"Cats"` or `"Dogs"`. |
| 2D arrays | `Board.java:46` → `getWinningLine()` | `int[][] lines` lists the 8 ways to win (3 rows, 3 columns, 2 diagonals); a for-each loop checks each one. |
| `String` methods | `GameRecord.java:30` → `matches()` | `trim()`, `toLowerCase()` and `startsWith()` make the name filter ignore capitals and spaces. |
| | `Arcade.java:72` → `checkNames()` | `equalsIgnoreCase` stops "kendra" and "Kendra" from being the two players in the same game. |
| Input/output (`Scanner`, `println`) | `GameStore.java:100` → `readLines()` | `Scanner` reads the save files (pointed at a `File` instead of the keyboard). There's no `println` because the app talks to the user through windows, not the console. |
| Testing with JUnit | `test/GameTest.java:19` → `catsWinOnDiagonal()` | Plays moves that give Cats a diagonal, then asserts the result is `"Cats win"`. 22 tests in total check the model rules. |
| `do-while`, `break` | Not used | Every loop either knows its length (`for`) or ends with `return` inside the loop (for example `findProfile`), so `break` and `do-while` weren't needed. |

## Beyond CSC110 (Claude wrote these; I can describe what they do)
| Topic | Where | What it does |
|---|---|---|
| Swing windows & panels | `MainWindow.java:15`, `PlayPanel.java:20`, `SetupDialog.java:21`, `ReviewDialog.java:18`, … | `JFrame` is the main window, `JPanel`s are the pages (Play, Statistics, Store), and `JDialog`s are pop-ups (New Game setup, Review). |
| Layouts | `MainWindow.java:54` (CardLayout), `BoardPanel.java:26` (GridLayout), `PlayPanel.java:94` (BoxLayout) | Layouts decide where things go: CardLayout shows one tab at a time, GridLayout makes the 3×3 board, BoxLayout stacks things. |
| Drawing & animation | `TitlePanel.java:45` (paintComponent), `Overlay.java:16` (glass pane), `Pictures.java:13` (BufferedImage) | Draws the bouncing title, the win/lose animations and the cat/dog pictures with a `Graphics2D` "pen". |
| Timers | `MainWindow.java:40`, `PlayPanel.java:50`, `TitlePanel.java:32` | A Swing `Timer` runs code later or repeatedly: the computer "thinks" for half a second, Play Again pulses, the title bounces. |
| Event listeners & lambdas | `MainWindow.java:77`, `BoardPanel.java:49`, `StatisticsPanel.java:74` | A lambda is "the code to run when this button is clicked". Key and mouse listeners update the search list as you type and highlight squares on hover. |
| `extends` (inheritance) | Every `...Window`, `...Panel`, `...Dialog`, `Overlay` | `extends JPanel` means "a PlayPanel IS a Swing panel, plus our own code". This is the only inheritance in the project. |
| File I/O | `GameStore.java:61` (PrintWriter), `GameStore.java:98` (Scanner + File), `Pictures.java:26` (ImageIO) | Saves history, players and the current/saved game to `data/*.txt` (one record per line, fields split by `\|`), and loads the PNG pictures. |
| Exceptions (`try/catch`) | `GameStore.java:61`, `:98`, `:170` | Handles "file can't be written", "file isn't there yet" (start fresh instead of crashing) and "this line has bad data" (skip it). |
| Event thread | `Main.java:9` | `SwingUtilities.invokeLater` starts the window on Swing's own thread. |
| Constants and `Random` | `Game.java:6` (`static final` constants), `ComputerPlayer.java:7` (`java.util.Random`) | Constants like `Game.CATS` are named `String`s shared by all classes. `Random` picks the computer's random moves. |

## My top 3 ⭐ and why they matter (in my words)
<!-- Pick 3 rows from the first table. Write 1–2 sentences each in your own words. Claude only fixes grammar. -->
1. ⭐ **Arrays** (`Board.java:46` → `getWinningLine()`): The 2D array stores the possible winning combinations. This is important because the game needs to check whether a player has three cats or three dogs in a row.
2. ⭐ **If/else statements** (`Game.java:50` → `tryMove()`, `Game.java:67` → `updateResult()`): Conditional statements help the game make decisions, such as whether a move is allowed or whether a player has won. They are important because they make the game follow the correct rules.
3. ⭐ **Loops** (`Board.java:51` → the for-each in `getWinningLine()`): Loops let the program check every winning combination without writing the same code over and over. This makes the code shorter and more organized.
