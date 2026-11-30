# Steering Log
<!-- How YOU directed Claude. /checkpoint drafts an entry at the end of each task and asks you to correct it.
Be honest and specific. The best entries show a moment you changed Claude's direction.
You'll use these in your write-up and slides. Template:

## <date> — <task>
- **Goal:**
- **What I asked for:**
- **How I steered / corrected Claude:** (rejected an idea, caught a bug, asked for simpler code, gave an example...)
- **What I learned:**
- **Next:**
-->

## 2026-11-29 — Setup + proposal
- **Goal:** Get my computer and GitHub repo set up, and write my project proposal.
- **What I asked for:** Install Java, Git, and the GitHub CLI and check that the app runs. Then `/setup-repo` to publish my repo, and `/proposal` to pick my project.
- **How I steered / corrected Claude:** I chose tic-tac-toe out of the six ideas. In the proposal questions I picked the "two friends at one laptop" demo, a custom-symbol theme, and the smart-computer stretch goal. For my worry I combined two answers (understanding Swing and explaining my code in Q&A) instead of picking one. I didn't reject or correct any of Claude's work this time.
- **What I learned:** What Git, GitHub, and a commit are. The 3-command save loop (`git add .` → `git commit -m` → `git push`). Tic-tac-toe needs *both* modes: two players and vs computer.
- **Next:** Check the proposal's placeholder theme and name ("Cats vs Dogs"), which Claude filled in. Then `/project-plan`, which is due Mon Nov 30 with the class design and UI prototype.

## 2026-11-29 — Project plan
- **Goal:** Turn my proposal into a project plan (`docs/02-project-plan.md`) that covers every official requirement.
- **What I asked for:** `/project-plan`. Claude drafted 11 features and asked me two rounds of questions about the rules.
- **How I steered / corrected Claude:** I decided the open rules: Cats always go first, an abandoned game isn't recorded, in Vs Computer mode the human is Cats against "Computer", the app auto-saves after every move, names ignore spaces and capitals, the filters for name and mode work together, and you review a game with Previous/Next. I also approved the Must/Should/Could priorities. Each time I chose Claude's recommended option and didn't change any of its suggestions.
- **What I learned:** Every requirement has to map to a feature. Rules the requirements leave open have to be decided and written down (`docs/decisions.md`). Calculating totals from the records, instead of storing a separate count, means a game can't be counted twice.
- **Next:** `/class-design`, then `/ui-prototype`. Both are due Mon Nov 30.
