# Study Guide: Model Classes

These are the 11 classes in `src/` that hold the game's **rules and data**. None of them import Swing,
so all of them can be tested without opening the window. (The UI classes are not covered here yet.)

**How to use this guide:** read one class, cover the answers, and say each answer out loud
before you open it. If you can explain a class without looking, you're ready for demo questions on it.

---

## The big picture in 60 seconds

> "My app is Cats vs Dogs tic-tac-toe. **`Arcade`** is the manager: the UI only ever talks to it.
> A **`Game`** is one game being played. It has a **`Board`** (9 squares) and an `ArrayList` of **`Move`**s.
> When a game ends, `Arcade` turns it into a **`GameRecord`** and adds it to the history list.
> Everything else is *calculated* from that history: **`PlayerTotals`** (wins/draws/losses),
> **`PlayerLevel`** (level 1–5), and coins. Coins buy **`ShopItem`**s, and what each player owns and wears
> is kept in their **`PlayerProfile`**. **`ComputerPlayer`** picks the computer's square and gets smarter
> as your level goes up. **`GameStore`** saves all of it to text files in `data/` and loads it back."

### Who owns what

```
Arcade (the manager)
 ├── currentGame : Game ──── board : Board
 │                      └─── moves : ArrayList<Move>
 ├── savedGame   : Game            (a paused game, or null)
 ├── records     : ArrayList<GameRecord>   ── each has ArrayList<Move>
 ├── profiles    : ArrayList<PlayerProfile>
 ├── catalog     : ArrayList<ShopItem>     (15 fixed items)
 └── computer    : ComputerPlayer

Made fresh when needed, never saved:  PlayerTotals, PlayerLevel
Separate helper that saves/loads Arcade:  GameStore
```

### Ideas that show up everywhere

| Idea | Where you see it | Why |
|---|---|---|
| **String constants** (`public static final String CATS = "Cats";`) | `Game`, `GameRecord`, `ShopItem`, `PlayerProfile`, `Arcade` | One spelling, used everywhere, so a typo becomes a compile error instead of a hidden bug. |
| **Return `""` for OK, or an error message** | `Game.tryMove`, `Arcade.checkNames`, `startNewGame`, `buy`, `wear`, `saveGame` | The model decides what's wrong; the UI just shows the message. |
| **Calculate, don't store** | totals, levels, coins | They're rebuilt from the records each time, so they can never get out of sync or count a game twice. |
| **Capitals don't matter** (`equalsIgnoreCase`) | names in `Arcade`, `GameRecord`, `PlayerProfile` | "kendra" and "Kendra" are the same player. |
| **`null` means "there isn't one"** | `savedGame`, `findItem`, `findTotals`, `getWinningLine`, `GameStore` line parsing | A quick way to say "nothing found". Always check for `null` before using it. |

---

## 1. `Move`

**Job:** One move: which side took which square. Never changes after it's made.

| Fields | Methods |
|---|---|
| `String side`, `int square` (0–8) | constructor, `getSide()`, `getSquare()`, `toString()` → `"Cats took square 5"` |

**Talks to:** Used by `Game`, `GameRecord`, `GameStore`.

**CSC110 concepts:** private fields, constructor, getters, `toString`.

**Note:** No setters. That's on purpose: a move that already happened shouldn't change. Squares are
stored 0–8 (like array indexes) but shown 1–9 for people (`square + 1`).

**Practice**
1. Why is there no `setSquare` method?
2. A Move has `square = 4`. What does `toString()` return if the side is Dogs?

<details><summary>Answers</summary>

1. A move is history. Leaving out setters makes the object *immutable* (it can't change), so nothing can accidentally rewrite a game.
2. `"Dogs took square 5"`, because it adds 1 so people see 1–9.
</details>

---

## 2. `Board`

**Job:** The 9 squares. Places pieces and checks for a winner or a full board. It does **not** know whose turn it is (that's `Game`'s job).

| Fields | Key methods |
|---|---|
| `String[] squares` (each is `""`, `"Cats"` or `"Dogs"`) | `isEmpty(i)`, `place(i, side)`, `isFull()`, `getWinner()`, `getWinningLine()`, `copy()` |

**How the win check works:** `getWinningLine()` has a 2D array of the 8 possible lines
(3 rows, 3 columns, 2 diagonals). It loops over them, and for each line `lineWinner(a, b, c)` checks
"is square `a` not empty, and are all three the same?" The first line that passes is returned. If none pass, it returns `null`.
`getWinner()` then returns the side sitting in that line, or `""`.

**`copy()`:** makes a new Board with the same pieces. `ComputerPlayer` uses it to try a move without
changing the real board.

**CSC110 concepts:** arrays, `for` loop filling an array, for-each loop, `if`, `boolean` methods, `private` helper method, returning `null`.
**Slightly beyond:** `int[][]` (a 2D array, which is an array of arrays).

**Practice**
1. Why does the constructor loop and set every square to `""` instead of leaving them alone?
2. In `lineWinner`, why check `!isEmpty(a)` first?
3. Why does `Board` not check whose turn it is?

<details><summary>Answers</summary>

1. A new `String[]` is full of `null`. Calling `.equals` on `null` would crash, so every square starts as `""` (empty).
2. Otherwise three *empty* squares would all be equal (`"" == "" == ""`) and count as a "win".
3. Separation of jobs: `Board` just stores pieces and checks lines. `Game` handles turns and legal moves. Smaller classes are easier to test and explain.
</details>

---

## 3. `Game`

**Job:** One game being played. Decides whose turn it is, rejects illegal moves, and notices when the game is won or drawn.

| Fields | Key methods |
|---|---|
| `catsName`, `dogsName`, `mode`, `ArrayList<Move> moves`, `Board board`, `String result` | `getWhoseTurn()`, `tryMove(square)`, `isOver()`, `toRecord()` |

**Constants:** `CATS`, `DOGS`, `TWO_PLAYERS`, `VS_COMPUTER`, `CATS_WIN`, `DOGS_WIN`, `DRAW`, `IN_PROGRESS`, `COMPUTER_NAME`.

**Whose turn:** Cats always go first, so `moves.size() % 2 == 0` means Cats. No separate "turn" variable is needed.

**`tryMove(square)`: the most important rule method.** It checks in order:
1. Is the game already over? → error message
2. Is the square outside 0–8? → error message
3. Is the square taken? → error message
4. Otherwise: place the piece, add a `Move`, call `updateResult()`, return `""`.

If any check fails, **nothing changes**. `updateResult()` sets `result` to a win, a draw (board full), or leaves it `IN_PROGRESS`.

**`toRecord()`:** makes a `GameRecord` with a **copy** of the move list (`new ArrayList<Move>(moves)`), so the record can't change later.

**CSC110 concepts:** `ArrayList`, `%` (modulus), `if/else if`, early `return`, String constants, objects inside objects (a Game *has a* Board).

**Practice**
1. After 5 moves, whose turn is it? How does the code know?
2. Why does `tryMove` return a `String` instead of `void`?
3. What would go wrong if `toRecord()` passed `moves` directly instead of a copy?

<details><summary>Answers</summary>

1. Dogs. `5 % 2` is 1 (not 0), so `getWhoseTurn()` returns `DOGS`.
2. So the UI can show *why* a move was refused. `""` means it worked.
3. The record and the game would share the same list. Any change to one would also change the other, so the history could change after the game ended.
</details>

---

## 4. `ComputerPlayer`

**Job:** Chooses the computer's square. At level 1 it's random; each higher level plays smart more often.

| Fields | Key methods |
|---|---|
| `Random random` | `chooseSquare(board, side, level)`, `chooseSmartSquare(board, side)` |

**How often it's smart:** `random.nextInt(4)` gives 0, 1, 2 or 3. It plays smart if that number is `< level - 1`.
- Level 1 → `< 0` → never smart (0%)
- Level 2 → `< 1` → 25%
- Level 3 → 50%, Level 4 → 75%
- Level 5 → `< 4` → always (100%)

**Smart move order:** 1) win if it can, 2) block your win, 3) take the center (square 4), 4) take a corner, 5) random.

**`findWinningSquare`:** for each empty square, it makes a `board.copy()`, places a piece there, and checks `getWinner()`.
"Block" is the same method called with the *other* side.

**CSC110 concepts:** methods with parameters and return values, loops, `ArrayList<Integer>`, using `-1` to mean "not found".
**Beyond CSC110:** `java.util.Random`.

**Practice**
1. At level 3, how often does the computer make a smart move?
2. How does the computer "block" without a separate block method?
3. Why use `board.copy()` instead of placing on the real board?

<details><summary>Answers</summary>

1. 50%. `nextInt(4) < 2` is true for 0 and 1, which is 2 out of 4.
2. It calls `findWinningSquare` for the *other* side. If you could win there next turn, it takes that square.
3. Trying a move on the real board would actually play it. The copy is a scratch board.
</details>

---

## 5. `GameRecord`

**Job:** A finished game in the history. It answers questions for filters, totals and the Review replay. Never changes.

| Fields | Key methods |
|---|---|
| `catsName`, `dogsName`, `mode`, `result`, `ArrayList<Move> moves` | `hasPlayer(name)`, `matches(nameStart, mode)`, `getResultFor(name)`, `boardAfter(moveCount)` |

**Constants:** `WIN`, `DRAW`, `LOSS`, which are results *for one player*. (`Game.CATS_WIN` etc. are results for the *game*.)

- **`matches`**: used by the Statistics filter. A name starts with what you typed **and** the mode matches (or is `"All"`).
- **`getResultFor(name)`**: turns "Cats win" into "Win"/"Loss" for a person. The tricky line is
  `if (isCats == catsWon)`. Comparing two booleans with `==` means "both true **or** both false".
  You were Cats and Cats won → Win. You were Dogs and Cats didn't win → also Win.
- **`boardAfter(n)`**: builds a fresh Board with only the first `n` moves. This is how Review steps through a game.

**CSC110 concepts:** `boolean` logic (`&&`, `||`), String methods (`trim`, `toLowerCase`, `startsWith`, `equalsIgnoreCase`), loops with two conditions.

**Practice**
1. Kendra played Dogs and the result is `"Cats win"`. Walk through `getResultFor("Kendra")`.
2. Why does `boardAfter` loop with `i < moveCount && i < moves.size()`?

<details><summary>Answers</summary>

1. Not a draw. `isCats` is false (she's Dogs) and `catsWon` is true. `false == true` is false, so it returns `LOSS`.
2. So asking for more moves than the game had doesn't go past the end of the list and crash.
</details>

---

## 6. `PlayerTotals`

**Job:** One player's wins, draws and losses. Always built fresh by `Arcade` from the records and never saved.

| Fields | Key methods |
|---|---|
| `name`, `wins`, `draws`, `losses` | `addResult(outcome)`, getters, `toString()` → `"Kendra: 3 W / 1 D / 2 L"` |

**CSC110 concepts:** counters (`++`), `if/else if`, `toString`.

**Practice:** Why rebuild totals from the records every time instead of saving them in a file?

<details><summary>Answer</summary>
The records are the single source of truth. If totals were saved separately, a bug or crash could leave them disagreeing with the history. Recalculating means they're always right.
</details>

---

## 7. `PlayerLevel`

**Job:** One player's level (1–5) and progress toward the next level. The same level controls how smart the computer plays. Built fresh, never saved.

| Fields | Key methods |
|---|---|
| `level`, `progress` | `addResult(outcome)`, `getWinsNeeded()` |

**Constants:** `MAX_LEVEL = 5`, `WINS_NEEDED = {0, 10, 10, 10, 10}` (index = level; index 0 isn't used).

**Rules in `addResult`:**
- Already level 5 → nothing changes.
- **Win** → progress +1. When progress reaches `WINS_NEEDED[level]`, level goes up and progress resets to 0.
- **Loss** → progress −1, but never below 0 (`&& progress > 0`).
- **Draw** → nothing.

**CSC110 concepts:** arrays used as a lookup table, constants, `if/else if`, `++`/`--`.

**Practice**
1. A level 2 player has progress 9 and wins. What are the level and progress now?
2. Why is `WINS_NEEDED[0]` there if it's never used?

<details><summary>Answers</summary>

1. Progress becomes 10, which is `>= WINS_NEEDED[2]` (10), so the player goes to level 3 with progress 0.
2. So the index matches the level number: `WINS_NEEDED[level]` reads naturally without writing `level - 1`.
</details>

---

## 8. `ShopItem`

**Job:** One thing for sale (cat avatar, dog avatar, or hat). Never changes. `Arcade` builds the fixed list of 15.

| Fields | Methods |
|---|---|
| `id`, `name`, `type`, `side`, `price` | constructor + getters only |

**Constants:** `AVATAR`, `HAT`, `ANY_SIDE`. Price `0` means a free default (`tabby`, `doberman`).

**Practice:** What's the difference between `id` and `name`?

<details><summary>Answer</summary>
`id` (like `"snowcat"`) is the short code saved in files and used to look items up. `name` (like `"Snow White Cat"`) is what people see. Keeping them separate means you could rename an item on screen without breaking save files.
</details>

---

## 9. `PlayerProfile`

**Job:** What one player bought in the Store and is wearing. Coins are **not** stored here; `Arcade` calculates them.

| Fields | Key methods |
|---|---|
| `name`, `ArrayList<String> ownedItemIds`, `catAvatarId`, `dogAvatarId`, `hatId` (`""` = no hat) | `owns(item)`, `addItem(id)`, `isWearing(item)`, `wear(item)`, `takeOff(item)`, `getAvatarFor(side)` |

- **`owns`**: price 0 **or** in the owned list.
- **`wear` / `isWearing` / `takeOff`**: all use the same 3-way `if`: is it a hat, a cat avatar, or a dog avatar?
- **`takeOff`**: a hat goes back to `""`, and an avatar goes back to the free default.

**CSC110 concepts:** `ArrayList<String>` with `.contains` and `.add`, `if/else if/else`, constants.

**Practice:** Why does a player own the Orange Tabby even if it's not in `ownedItemIds`?

<details><summary>Answer</summary>
`owns` returns true for any item with price 0. Free defaults belong to everyone without having to be added to each list.
</details>

---

## 10. `Arcade` (the manager)

**Job:** Owns everything (current game, saved game, history, profiles, catalog, computer player) and enforces every rule. **The UI only talks to this class.**

| Fields |
|---|
| `Game currentGame`, `Game savedGame`, `ArrayList<GameRecord> records`, `ArrayList<PlayerProfile> profiles`, `ArrayList<ShopItem> catalog`, `ComputerPlayer computer` |

**Constants:** `COINS_PER_WIN = 5`, `LEVEL_UP_COINS = 5`, `ALL_MODES = "All"`.

**Two constructors:** `Arcade()` for a brand-new arcade, and `Arcade(current, saved, records, profiles)`
which `GameStore.load` uses. The empty one calls the full one with `this(...)` so the setup code is written once.
*(Calling one constructor from another is a little beyond CSC110.)*

### Its jobs, by section

**Names and starting games**
- `checkNames`: both names filled in, no `|` (it would break the save file), a human can't be called "Computer", and the names must be different. Returns `""` or a message.
- `startNewGame`: in Vs Computer, fills in "Computer" for the other side, checks names, then makes a new `Game`.
- `savedSpelling`: if "Kendra" already played, typing "kendra" uses "Kendra", so one person's games stay together.
- `playAgain`: a new Game with the same names and mode.

**Playing**
- `playMove(square)`: refuses if there's no game or it's the computer's turn, then calls `moveAndRecord`.
- `playComputerMove()`: gets the human's level, asks `ComputerPlayer` for a square, and plays it.
- `moveAndRecord`: calls `tryMove`. If the move worked **and** ended the game, it adds `toRecord()` to `records`.
  This happens only once per game, because `tryMove` refuses any move after the game is over.

**Save Game / Resume**
- `saveGame`: you need at least one move, and it can't be the computer's turn. Moves `currentGame` → `savedGame`.
- `resumeSavedGame`: moves it back. Only one saved game at a time.

**History**
- `filterRecords`: loops the records and keeps the ones where `record.matches(...)` is true.
- `calculateTotals(mode)`: builds a list of `PlayerTotals`, using `findTotals` to find or add each player.
- `calculateLevel(name)`: replays every game the player was in, oldest first, through a new `PlayerLevel`.
- `knownNames`: every human name once, for the name suggestions.

**Store**
- `getCoins(name)` = `wins × 5` + `(level − 1) × 5` − the price of everything owned. Calculated, never stored.
- `buy`: the item must exist, the shopper can't be the computer, the player can't already own it, and they need enough coins. Then it calls `profile.addItem`.
- `wear` / `takeOff`: pass through to the profile after checking ownership.
- `findProfile(name)`: finds the profile, or **creates** one if it's missing (so every name always has one).

**CSC110 concepts:** this is where most of your `ArrayList` + for-each loops live, the "find in a list" pattern (loop, `if` match → `return`, after the loop → `return null`), and the "build a filtered list" pattern.

**Practice**
1. Why does the UI call `arcade.playMove(4)` instead of `game.tryMove(4)` directly?
2. How does Arcade make sure a finished game is added to the history only once?
3. Kendra has 4 wins, is level 1, and bought a hat (5 coins). How many coins does she have?
4. Why can't a name contain `|`?

<details><summary>Answers</summary>

1. Arcade adds rules that `Game` doesn't know about: no game started, the computer's turn, and recording the finished game. Keeping every rule in the manager means the UI can't skip one.
2. A game is recorded only right after the move that ends it. After that, `tryMove` refuses all moves ("The game is over"), so `moveAndRecord` can't reach the `records.add` line again for that game.
3. `4 × 5 + (1 − 1) × 5 − 5 = 15`.
4. `GameStore` uses `|` to separate fields in the save files. A `|` inside a name would split it into the wrong fields when loading.
</details>

---

## 11. `GameStore` (save / load)

**Job:** Saves an `Arcade` to plain text files in `data/` and loads it back. Never shows anything on screen.

| File | One line looks like |
|---|---|
| `records.txt` | `Kendra\|Sam\|Two Players\|Cats win\|0,4,1,8,2` |
| `current.txt` | `Kendra\|Computer\|Vs Computer\|4,0` (the unfinished game on the board, or empty) |
| `saved.txt` | same format (the paused game, or empty) |
| `players.txt` | `Kendra\|party,siamese\|siamese\|doberman\|party` (name, owned, cat, dog, hat) |

**Moves are saved as just the squares**, like `4,0,8`. Sides aren't saved because they always alternate Cats, Dogs, Cats.

**Loading an unfinished game *replays* the moves through `tryMove`.** The board, the turn and the result
are rebuilt by the same rules as normal play, and a bad file can't create an impossible board.

**Broken lines are skipped:** wrong number of parts, a square that isn't a number, or a number outside 0–8 → the method returns `null` and the line is ignored.
A missing file → empty list → the app starts fresh instead of crashing.

**Constructor takes a folder:** `"data"` for the real app, and a different folder in tests, so tests never overwrite your real saves.

**CSC110 concepts:** `ArrayList<String>`, String building with `+`, `split`, loops, `Scanner` (you know it for the keyboard; here it reads a file).
**Beyond CSC110 (marked in the code):** `PrintWriter` and `File` for writing files, `try/catch` for a missing file or a bad number, `Integer.parseInt`.
Also: `split("\\|", -1)`. The `\\` is needed because `|` has a special meaning in split patterns, and `-1` keeps empty fields at the end (like an empty hat `""`).

**Practice**
1. Why don't the save files store the board or whose turn it is?
2. What happens if someone deletes `players.txt`?
3. Why does the constructor take a folder name?

<details><summary>Answers</summary>

1. Both can be rebuilt by replaying the moves with `tryMove`. Storing less means the file can't disagree with itself.
2. `readLines` catches the missing file and returns an empty list. Everyone loses their Store items, but the app still opens and the game history is fine.
3. So tests can save and load in a throwaway folder without touching the real `data/` files.
</details>

---

## Quick self-test (no peeking)

1. Name the manager class and say why the UI only talks to it.
2. Which three things are **calculated** instead of saved?
3. Trace a human clicking square 5 in Vs Computer, from `Arcade.playMove` down to `Board.place`.
4. Which classes never change after they're made, and why is that useful?
5. Where would you add a rule "names must be 12 characters or less"? Which test file would test it?

<details><summary>Answers</summary>

1. `Arcade`. It's the one place every rule is enforced, so the UI can't break a rule, and the rules can be tested without the window.
2. Totals (`PlayerTotals`), levels (`PlayerLevel`), and coins (`Arcade.getCoins`).
3. `Arcade.playMove(4)` (square 5 on screen is index 4) → not the computer's turn → `moveAndRecord(4)` → `Game.tryMove(4)` → checks over / in range / empty → `Board.place(4, side)` → `moves.add(new Move(...))` → `updateResult()` → back in Arcade, if the game is over, the game is recorded.
4. `Move`, `GameRecord`, `ShopItem`. They're history or a fixed catalog, so nothing can accidentally change them later.
5. In `Arcade.checkNames`, tested in `test/ArcadeTest.java`.
</details>
