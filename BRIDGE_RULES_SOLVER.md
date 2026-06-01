# Bridge Rules — Solver Scope

A compacted subset of [`BRIDGE_RULES.md`](BRIDGE_RULES.md), restricted to what a **Double Dummy Solver** actually needs. The auction, scoring, and vulnerability are **out of scope**: the program is given the contract's strain (trump or NT) and a leader directly, not derived from bidding.

---

## 1. Players

- Four players: **N**, **E**, **S**, **W**, seated clockwise in that order.
- Two fixed partnerships: **N–S** vs. **E–W** (partners sit opposite).
- Play proceeds **clockwise**.

---

## 2. Cards

- Standard 52-card deck. Four suits: **♣ Clubs, ♦ Diamonds, ♥ Hearts, ♠ Spades**.
- Card rank within a suit, high to low:
  ```
  A, K, Q, J, T(10), 9, 8, 7, 6, 5, 4, 3, 2
  ```
- Every card is unique; the same card never appears in more than one hand.

---

## 3. Trump

- A deal has exactly one **strain**, supplied as input:
  - One of **♣, ♦, ♥, ♠** — that suit is **trump**.
  - **NT (No Trump)** — there is no trump suit.
- Trump cards outrank all non-trump cards regardless of suit-led; within trumps, the standard rank order applies.

---

## 4. The Play — Trick Mechanics

A **trick** consists of four cards, one per player, played clockwise.

1. The **leader** plays any card from their hand — this card defines the **suit led**.
2. Each subsequent player, in clockwise order, plays one card subject to:
   - **Must follow suit** if they hold any card of the suit led.
   - Otherwise, may play any card from any other suit (discard or trump).
3. **Winner of the trick**:
   - If any **trump** was played, the **highest trump** wins.
   - Otherwise, the **highest card of the suit led** wins.
4. The **winner of a trick leads to the next trick**.

The hand ends when all cards have been played. With full hands (13 each), there are 13 tricks. With partial hands of *k* cards each, there are *k* tricks remaining.

---

## 5. Solver Input

The solver accepts a **board state**:

| Field         | Description                                                                 |
|---------------|-----------------------------------------------------------------------------|
| `hands`       | The cards held by each of **N, E, S, W**. Equal counts across all four hands. |
| `trump`       | One of `♣`, `♦`, `♥`, `♠`, `NT`.                                            |
| `leader`      | One of `N`, `E`, `S`, `W` — the player to play the **next** card.           |
| `current_trick` *(optional)* | Cards already played to the trick in progress, in play order. Empty at the start of a fresh trick. |

### Constraints

- Every card appears in **at most one** hand.
- All four hands hold the **same number of cards** *if* `current_trick` is empty.
- If `current_trick` has *m* cards (1 ≤ *m* ≤ 3), then the *m* players who have already played to the current trick hold **one fewer card** than the *(4 − m)* players still to play.
- The first card of `current_trick` was played by `leader`'s counterpart — i.e., `current_trick[0]` was played by the player *m* seats counter-clockwise from `leader`.
- Trump and rank rules above apply unchanged.

### Nominal Case

- 13 cards in each hand, `current_trick` empty.
- Used to compute the full **double-dummy result** for the deal.

### Mid-Game Case

- *k* cards in each hand for any **1 ≤ k ≤ 13**, optionally with 1–3 cards already played to the current trick.
- Used to evaluate **continuation** from any reachable position (e.g., "7 tricks already played, 6 cards each left; how many of the remaining 6 tricks can N–S take?").

---

## 6. Solver Output

Given a board state, the solver returns:

- **Maximum tricks** the leader's side can win **out of the tricks remaining**, assuming both sides play optimally.
- Equivalently, the minimum tricks the opposing side can be held to.
- Optionally:
  - The **optimal card** for the player on lead (or for the player to play next, in mid-trick states).
  - The full table of `(declarer × strain)` results for nominal-case deals (4 declarers × 5 strains = 20 values).

The solver does **not** compute scores, doubling, vulnerability, or anything tied to the auction.

---

## 7. Game-Theoretic Summary

Double-dummy bridge is a **perfect-information, deterministic, zero-sum game**:

- All four hands are visible to the solver.
- Each side's "score" at a state is the number of remaining tricks its partnership will win under optimal play.
- One partnership maximizes; the other minimizes.
- Standard algorithm: **minimax with alpha-beta pruning**, plus transposition tables and equivalence-class compression (see [`BRIDGE_RULES.md` §7.4](BRIDGE_RULES.md) for the pruning techniques worth implementing).

---

## 8. Glossary (Minimal)

- **Trick** — one round of four cards, one from each player.
- **Suit led** — the suit of the first card played to a trick.
- **Follow suit** — play a card of the suit led; mandatory when possible.
- **Ruff / Trump** — play a trump card when void in the suit led.
- **Discard** — play a non-trump card when void in the suit led.
- **Void** — hold zero cards of a suit.
- **Leader** — the player to play the first card of a trick (or, in solver input, the next player to play).
- **Strain** — the trump suit, or NT.
