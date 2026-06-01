# Bridge Rules (Contract Bridge)

This document summarizes the rules of Contract Bridge, focused on the information needed to build a **Double Dummy Solver**. A Double Dummy Solver computes the maximum number of tricks each side can take in the play phase, assuming all four hands are visible to all players and that everyone plays optimally.

---

## 1. Players, Partnerships, and Seating

- **4 players** arranged at a table, identified by compass directions: **North (N)**, **East (E)**, **South (S)**, **West (W)**.
- Two fixed partnerships, sitting opposite each other:
  - **N–S** (North–South)
  - **E–W** (East–West)
- Partners cooperate to win tricks and (during bidding) communicate via legal calls.

---

## 2. The Deck

- A standard **52-card** deck, no jokers.
- **4 suits**, each with 13 cards.
- Card rank within a suit, from highest to lowest:
  ```
  A, K, Q, J, T(10), 9, 8, 7, 6, 5, 4, 3, 2
  ```
- **Suit ranking** in *bidding* (low → high):
  1. ♣ Clubs
  2. ♦ Diamonds
  3. ♥ Hearts
  4. ♠ Spades
  5. **NT** (No Trump) — highest in bidding only
- In the **play**, suits are equal except for the **trump suit** (determined by the final contract).

---

## 3. The Deal

- The dealer deals all 52 cards clockwise, one at a time, so each player holds **13 cards**.
- The dealer position rotates clockwise each hand.
- After the deal, the **auction (bidding)** begins, then the **play**.

---

## 4. The Auction (Bidding)

The auction determines the **contract**: a level, a strain (suit or NT), the **declarer**, and whether it is **doubled / redoubled**.

### 4.1 Calls

A *call* is any of:
- **Bid** — a level (1–7) plus a strain (♣, ♦, ♥, ♠, or NT). Example: `1♠`, `3NT`, `7♣`.
- **Pass**
- **Double (X)** — applied to the opponents' most recent bid.
- **Redouble (XX)** — applied to the opponents' last double of one of your side's bids.

### 4.2 Bid Order

- Bids must be **strictly increasing**. A new bid must either:
  - Be at a **higher level**, or
  - Be at the **same level** in a **higher-ranking strain** (using the suit ranking ♣ < ♦ < ♥ < ♠ < NT).
- Examples of legal sequences: `1♣ → 1♦ → 1NT → 2♣ → 2♠ → 3NT → 7♠`.

### 4.3 End of the Auction

- Bidding starts with the dealer and proceeds clockwise.
- After any bid, the auction continues until **three consecutive passes**.
- If all four players pass on the first round, the hand is "passed out" (no play, scored as 0).
- Otherwise, the **last bid** becomes the **final contract**.

### 4.4 Levels and Tricks

- A **level** of N means the partnership contracts to win **N + 6 tricks** (the "book" of 6 + the level).
  - `1X` → 7 tricks
  - `3NT` → 9 tricks
  - `7X` → 13 tricks ("**grand slam**")
  - `6X` → 12 tricks ("**small slam**")

### 4.5 Declarer, Dummy, Defenders

- The **declaring side** is the partnership that made the final contract's bid.
- The **declarer** is the player on that side who **first named the strain** of the final contract.
- The declarer's partner is the **dummy**.
- The other two players are the **defenders**.

---

## 5. The Play

### 5.1 Opening Lead

- The defender to the **left of the declarer** leads first (plays the first card face up to trick 1).
- After the opening lead, **dummy's 13 cards are placed face up** on the table, organized by suit.
- The declarer plays both their own hand and the dummy's hand.

### 5.2 Tricks

A **trick** consists of one card from each of the four players, played clockwise in turn. There are **13 tricks per deal**.

- Players must **follow suit** if they hold any card of the suit led.
- If unable to follow, a player may play any card — either **discarding** (any non-trump off-suit card) or **trumping/ruffing** (playing a card of the trump suit, if one exists).
- The trick is won by:
  - The **highest trump** played, if any trump was played; otherwise
  - The **highest card of the suit led**.
- The winner of a trick leads to the next trick.

### 5.3 No Trump vs. Trump Contracts

- In a **No Trump** contract, no suit is trump; the highest card of the suit led always wins.
- In a **suit contract**, the named suit is the **trump suit** for the entire play.

---

## 6. Scoring (Summary)

Scoring matters for a play engine only if it must choose between equally-tricked alternatives by score, but a **pure double-dummy solver** typically returns **trick counts** rather than scores. Summary kept brief.

### 6.1 Trick Values (per trick over book)

| Strain      | First trick | Each subsequent trick |
|-------------|-------------|------------------------|
| ♣ / ♦ (minor) | 20         | 20                     |
| ♥ / ♠ (major) | 30         | 30                     |
| NT          | 40 (first), then 30 each |              |

### 6.2 Game, Part-score, Slam

- **Game**: contract trick score ≥ 100 (e.g., `3NT`, `4♥`, `4♠`, `5♣`, `5♦`).
- **Part-score**: contract trick score < 100.
- **Small slam (level 6)** bonus: 500 (not vulnerable) / 750 (vulnerable).
- **Grand slam (level 7)** bonus: 1000 / 1500.
- **Game bonus**: 300 (NV) / 500 (V); part-score bonus: 50.

### 6.3 Doubled / Redoubled

- Doubling multiplies trick scores by 2; redoubling by 4.
- Also affects overtrick and undertrick scoring (significantly).
- Bonus of **50 for making a doubled contract** ("for the insult"), 100 if redoubled.

### 6.4 Overtricks / Undertricks

- **Overtricks**: extra tricks beyond contract — scored separately, value depends on doubled/redoubled and vulnerability.
- **Undertricks**: failing to make contract — penalty scored to the defenders. Standard penalties:
  - Not vulnerable, undoubled: 50 per undertrick.
  - Vulnerable, undoubled: 100 per undertrick.
  - Doubled penalties escalate: NV 100/300/300/300…, V 200/300/300…
  - Redoubled doubles the doubled penalties.

### 6.5 Vulnerability

- Each side is either **vulnerable** or **non-vulnerable** for the deal (set by the deal context in tournament play).
- Vulnerability changes slam bonuses, game bonuses, and undertrick penalties.

---

## 7. Double Dummy Specifics

A **Double Dummy Solver** answers: *given all 52 cards visible and perfect play by all four players, how many tricks can each side win?*

### 7.1 Inputs

A solver typically takes:
1. The **four hands** (which cards each player holds).
2. The **trump suit** (one of ♣, ♦, ♥, ♠, or NT).
3. The **player to lead** (the player who plays the first card of the trick — initially the defender to the declarer's left, but in solver problems any player can be set as opening leader).
4. Optionally: cards already played in the current trick, the running trick count, and the cards already won.

### 7.2 Outputs

Typical outputs:
- **Maximum tricks declarer's side can take** (assuming optimal defense).
- Equivalently, minimum tricks the defending side can take.
- Often the solver also returns the **optimal next card** to play.
- Some solvers compute the matrix of *tricks-by-declarer × tricks-by-strain* (the standard **double dummy table** of 4 declarers × 5 strains = 20 values).

### 7.3 Key Game-Theoretic Properties

- Bridge play (with all hands visible) is a **perfect-information, deterministic, zero-sum game**.
- Optimal play is well-defined; **minimax** with **alpha-beta pruning** is the standard algorithmic approach.
- The **score** of a position is the number of tricks the side-to-move's partnership can still win.
- The two partnerships alternate maximizing/minimizing depending on whose turn it is to play within the trick.

### 7.4 Useful Equivalences and Pruning

These observations dramatically shrink the search space and are essential in efficient solvers:

- **Card equivalence**: Adjacent cards held within one hand (no card of equivalent rank held by anyone else between them) are interchangeable. E.g., if a hand holds Q and J of spades and no one else has anything between them, playing the Q or the J is equivalent. Solvers compress these into "equivalent classes".
- **Suit symmetry within a trick**: Suits that are not led and not trump play equivalent roles in trick-taking calculations.
- **Transposition tables**: Many sequences of plays lead to identical residual positions. Hashing the position (remaining cards per hand + trump + leader + current trick state) enables strong reuse.
- **Quick tricks / sure tricks lower bounds**: Counting top cards in long suits gives a fast lower bound usable for alpha-beta cutoffs.
- **Partition Search (Ginsberg, 1996)**: Generalizes transposition tables by recognizing that the *specific* small cards in a suit often do not matter — only the *shape* and *honors*. Two positions belonging to the same partition share the same trick-count value.

### 7.5 Standard Notation

- A deal can be encoded as **PBN (Portable Bridge Notation)** for interoperability.
- A common compact representation lists each hand as four suits separated by `.`:
  - `AKQ.JT9.876.5432` means A K Q of spades, J T 9 of hearts, 8 7 6 of diamonds, 5 4 3 2 of clubs.
- PBN deal example:
  ```
  N:AKQ.JT9.876.5432 .... .... ....
  ```

---

## 8. Glossary (Solver-Relevant Terms)

- **Trick** — one round of four cards, one from each player.
- **Trump suit** — the suit named in the contract (or "none" in NT) whose cards outrank all others.
- **Following suit** — playing a card of the suit led, when held; mandatory.
- **Ruffing / Trumping** — playing a trump card when void in the suit led.
- **Discarding** — playing a non-trump card when void in the suit led.
- **Honor** — A, K, Q, J, T.
- **Spot card** — non-honor (2 through 9).
- **Void** — holding zero cards in a suit.
- **Singleton / Doubleton** — holding exactly 1 / 2 cards in a suit.
- **Length** — number of cards a player holds in a suit.
- **Finesse** — a tactical play to capture a higher card with a lower one by exploiting position (relevant to play algorithms, not rules).
- **Endplay / Squeeze** — advanced techniques solvers reproduce automatically by exhaustive search.
- **Par result** — the optimal outcome a deal can achieve with perfect play by both sides; a double-dummy solver computes this.
- **DDS** — common abbreviation for "Double Dummy Solver"; also the name of Bo Haglund's open-source library (de facto reference).

---

## 9. References

- The Laws of Duplicate Bridge (WBF) — authoritative rules.
- Ginsberg, M. L. (1996). *Partition Search.* AAAI.
- Haglund, B. *Double Dummy Solver (DDS)* — reference implementation.
- ACBL Bridge rules summary — accessible English-language summary.
