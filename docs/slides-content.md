# Slide Content (draft for my deck)
<!-- Made with /demo-prep from docs/reference/slide-deck-outline.md. Build the deck in Google Slides / PowerPoint / Canva,
     then export it as PDF to docs/slides.pdf AND upload it to Canvas. Short bullets on the slides; I explain out loud.
     Slides + demo ≈ 5 minutes, then ~3 minutes of Q&A. -->

## 1. Title
- **Cats vs Dogs Tic-Tac-Toe**
- Tic-tac-toe with saved history and stats
- Kendra Collins · CSC110 Final Project
- 🖼 `docs/images/screenshot.png` (big, right side)

## 2. The problem & the user
- Two friends, one laptop
- Or one player vs the computer
- Wants: who's winning overall?
- Wants: replay old games
- Wants: finish a game later
- 🖼 none needed, or a small cat and dog picture from `images/`

## 3. Demo roadmap
1. Play a game (and break the rules)
2. Statistics: filter, review, totals
3. Play the computer
4. Close, reopen, keep playing

*(Switch to the app now; follow `docs/demo-script.md`.)*

## 4. Architecture
- Model classes: data and rules
- UI classes: show and click
- `Arcade` manages everything
- `GameStore` saves to text files
- One sentence to say: *"Model classes hold the data and rules; the UI only calls them."*
- 🖼 A simplified diagram. Draw boxes and arrows like this (no need for every field):
  ```
  MainWindow (UI) ──calls──▶ Arcade ──has──▶ Game ──has──▶ Board
                               │               └──has──▶ Move (list)
                               ├──has──▶ GameRecord (list) ──has──▶ Move (list)
                               ├──has──▶ PlayerProfile (list)
                               └──uses─▶ ComputerPlayer
  GameStore ──saves/loads──▶ Arcade  ⇄  data/*.txt
  ```

## 5. A rule I'm proud of: no illegal moves
- Game over? Refused.
- Not on the board? Refused.
- Square taken? Refused.
- Otherwise: place, record, check winner
- 🖼 Code snippet from `src/Game.java` (`tryMove`), big font, highlight the `isEmpty` line:
  ```java
  public String tryMove(int square) {
      if (isOver()) {
          return "The game is over. ...";
      }
      if (square < 0 || square > 8) {
          return "That isn't a square on the board.";
      }
      if (!board.isEmpty(square)) {
          return "That square is taken. Pick an empty square.";
      }
      ...place the piece, add the Move, updateResult()
      return "";
  }
  ```
- To say: it returns `""` when the move worked, or a message the window shows in red.

## 6. Save & reopen
- Saves after every move
- One game per line
- Fields split by `|`
- Loading replays the moves
- 🖼 Example lines from `data/records.txt` (names | mode | result | squares 0–8):
  ```
  Kendra|Sam|Two Players|Cats win|0,4,1,8,2
  Sam|Computer|Vs Computer|Dogs win|0,4,8,2,1,6
  Kendra|Sam|Two Players|Draw|4,0,8,2,1,7,6,3,5
  ```
- To say: an unfinished game in `current.txt` is rebuilt by replaying each square with `tryMove`, so the same rules
  rebuild the board and whose turn it is. Totals and coins aren't saved; they're calculated from the records.

## 7. CSC110 concepts in my code (my ⭐ top 3)
| Concept | Where | Why it matters |
|---|---|---|
| 2D array | `Board.getWinningLine()` | Stores all 8 winning lines |
| if / else | `Game.tryMove()`, `updateResult()` | Enforces the rules |
| Loops | for-each in `getWinningLine()` | Checks every line, no repeats |
- 🖼 Small snippet of the `int[][] lines = {...}` array from `src/Board.java:46`

## 8. How I steered Claude
<!-- Use the moments you pick for write-up section 8. Short bullets only; tell the story out loud. Real options: -->
- Kept **my own art**, not replacements
- Rejected the **bright color scheme**
- **One shared level** per player, my choice
- Found and **fixed the duplicate sample games**
- 🖼 Optional: a before/after prototype screenshot (`docs/images/prototype-play.png` vs the real game)

## 9. What I learned / what's next
<!-- Fill from your write-up sections 9 and 10, in your own words. -->
- Programming lesson:
- Working-with-AI lesson:
- Next feature:

## 10. Testing (optional)
- 24 JUnit tests on model rules
- 16-step manual checklist passed
- Test caught a real bug
- 🖼 The test that proved the bug: `ArcadeTest.sampleGamesAreOnlyAddedOnce` (click twice → still 7 games, same coins)

## Backup slide (after slide 10, only if the app breaks live)
- 🖼 Screenshots: Play tab (`docs/images/screenshot.png`), Statistics → Game Results, the Review window.
  Take the last two the same way: Windows + Shift + S while the game is open.
