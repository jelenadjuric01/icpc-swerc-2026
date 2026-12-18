# ICPC SWERC — two Kattis problems to play with

| Task | Statement | Code |
| --- | --- | --- |
| Last Christmas | https://open.kattis.com/problems/lastchristmas | `src/lastchristmas/LastChristmas.kt` |
| Arcade Crane | https://open.kattis.com/problems/arcadecrane | `src/arcadecrane/ArcadeCrane.kt` |

The code is written exactly as you would submit it to Kattis: read stdin, print to stdout.

**Your mission:** run the samples, look at the verdicts, and try your own inputs. Does the code hold up? If not — find out why and fix it.

## How to start

1. Clone the repo:
   ```
   git clone https://github.com/jelenadjuric01/icpc-swerc-2026.git
   ```
2. In a recent **IntelliJ IDEA**, choose **File → Open…** and select the cloned folder. Click **Trust Project** when asked.
3. If you see *"Project JDK is not defined"*, click **Setup SDK** and pick (or download) any **JDK 21**.
   The first open needs internet once, to download the Kotlin standard library.
4. Open the **Run ▸** dropdown (top right): all the configurations below are already there.
   Start with **1. Last Christmas — samples + custom** and press ▶.

## Run it (Run ▸ dropdown, top right in IntelliJ)

| Configuration | What it does |
| --- | --- |
| **1. Last Christmas — samples + custom** | Runs every `samples/lastchristmas/*.in`, shows input / expected / output and a verdict |
| **2. Last Christmas — type input** | Starts the program; type the input in the Run console |
| **3. Arcade Crane — samples + custom** | Same as 1, plus a step-by-step trace of the crane for n ≤ 15 |
| **4. Arcade Crane — type input** | Starts the program; type the input in the Run console |
| **5. Tests** | Samples, edge cases, every permutation for n = 5..7, and n = 1000 |

## See it

The **Visualize** folder in the Run dropdown runs the code **as it is right now** on one sample and opens an
interactive page in your browser. Change the code, run the same configuration again, and the page shows the new behaviour.

- **Arcade Crane** — replays every move the program printed: the crane lifts the three plushies, the row closes the
  gap, they drop at the new spot. Step through with ◀ ▶ (or the arrow keys), play it, jump to any move, and see
  whether the row ends up sorted.
- **Last Christmas** — shows what the program printed next to the expected answer from the sample's `.ans` file
  (none for `custom.in`), plus a table of how often each artist appears in total and at each position, and a
  colour-coded grid of the lists. Apply the rule yourself with the table — does your program agree?

Nothing is saved: the page is served from memory on `127.0.0.1` just long enough for the browser to load it.
To visualize your own input, edit `custom.in` and use
**Visualize LC custom.in** / **Visualize AC custom.in**.

## Debug it

The **Debug — Last Christmas** and **Debug — Arcade Crane** folders in the Run dropdown contain one configuration per
Kattis sample (plus `custom.in`). Each one feeds exactly that input to the program, so a breakpoint stops on a case you
know — and the verdict is printed when the program finishes.

1. Click in the gutter next to a line to set a breakpoint (red dot).
2. Pick e.g. **LC sample 1** and press the 🐞 **Debug** button (`⌃D` on macOS, `Shift+F9` on Windows/Linux).
3. When it stops, look at the **Variables** panel. Then:

| Key (macOS / Win+Linux) | Does |
| --- | --- |
| `F8` | Step over — run the current line |
| `F7` | Step into — enter the function called on this line |
| `⌥F8` / `Alt+F8` | Evaluate any expression, e.g. `counts`, `a.indexOf(1)` |
| `⌘F8` / `Ctrl+F8` | Toggle breakpoint |
| `⌥⌘R` / `F9` | Resume until the next breakpoint |

Right-click a breakpoint to add a **condition** (e.g. `i == 1`), so it only stops when that's true.

## Try your own input

1. Edit `samples/<task>/custom.in` (or add any new `something.in`).
2. Optionally add `something.ans` with the expected answer (Last Christmas only — Arcade Crane accepts *any* valid sequence of moves, so it's judged by simulating them).
3. Run configuration 1 or 3.

Stray whitespace (extra spaces, blank lines, Windows line endings) is cleaned up automatically — see `arcadecrane/messy.in`.
Inputs are then validated against the statement's limits, so a typo gives `INVALID INPUT: …` instead of a crash — see `lastchristmas/broken.in`.

The "type input" configurations feed what you type straight to the program: no cleanup, no verdict.

**Last Christmas** — `n` (1..100), then `n` lines of exactly 10 lowercase names:
```
2
mariah wham mariah elton bing mariah wham dean frank nat
wham mariah wham elton bing nat dean frank mariah wham
```

**Arcade Crane** — `n` (5..1000), then a permutation of `1..n`:
```
8
8 7 6 5 4 3 2 1
```

## Layout

```
src/lastchristmas/   the code + its judge (input validator)
src/arcadecrane/     the code + its judge (input validator, move checker/simulator)
src/harness/         feeds a String to the program's stdin and captures stdout
src/RunSamples.kt    the sample runner behind configurations 1 and 3
src/visualize/       runs the code and turns what it did into a page (Visualize configurations)
visualizer/          the page templates (HTML + JS, no internet needed)
samples/             official samples (1.in/1.ans …) and custom.in per task
test/                ContestSolutionsTest.kt
```
