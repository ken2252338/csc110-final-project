# Demo Script
<!-- Made with /demo-prep. About 4 minutes. Hits every major requirement + error cases + save/close/reopen. -->

**Reset before demo (do this every time you practice, and right before class):**
1. Close the game if it's open.
2. In Git Bash in the project folder, run `git restore data/`. This puts back the shipped sample data:
   23 games, no unfinished game, and Kendra's 2-player score at **6 W / 2 D / 2 L**.
3. Double-click `run.bat`. The **New Game** window pops up on top of the game. Start the timer.

| # | Click / do | Say (one sentence) | Requirement shown |
|---|---|---|---|
| 1 | In the New Game window, click **Two Players**. Leave the names blank, click **Start** → red message "Both players need a name." | "The game checks names before it starts, so a blank name gets a clear message." | Bad input rejected |
| 2 | Type **Kendra** for Cats and **kendra** for Dogs, click **Start** → "The two players need different names." | "It ignores capitals, so the same person can't play against themselves." | Bad input rejected |
| 3 | Change Dogs to **Sam**, click **Start**. | "Cats always go first, and the top line shows whose turn it is." | Visible game state |
| 4 | Kendra clicks the **top-left** square. Sam clicks the **center**. Kendra clicks the **center** too → "That square is taken. Pick an empty square." | "If you click a taken square, the move is refused and it's still the same player's turn." | Legal moves only, alternating turns |
| 5 | Kendra: **top-middle**. Sam: **bottom-right**. Kendra: **top-right** → **You Win!** with confetti, and the winning row is outlined in gold. | "Three cats in a row wins: the Board class checks all 8 possible lines after every move." | Row win, game state |
| 6 | Click any empty square → message that the game is over. | "After a game ends, the board doesn't accept more moves." | Legal moves only |
| 7 | Click the **Statistics** tab → **Game Results**. Point at the new game at the bottom of the list. | "Every finished game is saved once with the names, mode, result and moves." | Record of completed games |
| 8 | Type **Pri** in the name box, then pick **Vs Computer** in the mode dropdown. Then click **Clear**. | "I can filter by player name, by mode, or both at once." | Filter by player or mode |
| 9 | Click the game you just played, then **Review selected game**. Click **Next >** 5 times, **< Previous** once, then **Close**. | "Review replays a past game one move at a time." | Review a game's moves |
| 10 | Click **Player Totals**. Point at Kendra in Two Players: **7 W** (it was 6). | "Totals are calculated from the game records every time, so each game counts exactly once." | Calculated totals |
| 11 | Click **Menu** → **Vs Computer**, choose **You play as: Dogs**, name **Kendra**, click **Start**. Wait: the Computer (Cats) moves first. Click one square; the Computer answers half a second later. | "In computer mode the computer always picks a legal empty square, and it gets smarter as you level up." | Two modes, computer makes legal moves |
| 12 | Close the window with the **✕** in the middle of the game. Double-click `run.bat` again. The New Game window says "You have an unfinished game". Click **Cancel**. | "The game saves after every move, so when I reopen it, the same board, players and turn are back." | Save and reopen unfinished game + results |
| 13 | *(only if time)* Click **Store** after finishing the game: show Kendra's coins and **Wear** an item. | "Wins earn coins, which buy new looks in the Store." | Extra feature |

**After the demo:** run `git restore data/` again so the shipped sample data stays the same.

## Backup plan
- **Screenshots in the slides.** Put `docs/images/screenshot.png` on the title slide and add 2–3 more screenshots
  (Statistics list, Review window) on a backup slide. If the app won't start, walk through the screenshots instead.
- **If something looks wrong live:** say what you expected ("this should show…"), then move to the next step.
  Don't try to debug in front of the class.
- **If the computer doesn't move:** wait 1 second (it "thinks" for half a second). If still nothing, skip to step 12.
- **If the reset didn't happen** and the scores look different: that's fine, just say "the totals went up by one".
- Practice the whole script **once out loud with a timer** before Dec 9. Aim for 4 minutes so you have a buffer.
