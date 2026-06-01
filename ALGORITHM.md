# Double Dummy Solver — Algorithm

This document specifies how the solver computes the answer demanded by [`BRIDGE_RULES_SOLVER.md`](BRIDGE_RULES_SOLVER.md): for a given board state, the maximum number of tricks each side can win under optimal play, plus the supporting per-card decision tables. It assumes familiarity with the input/output contract and the play rules defined there.

---

## 1. Overview

The algorithm is a **recursive minimax search** over board states, with two optimizations that make it tractable on commodity hardware:

1. **Card-equivalence groups (within one hand).** Adjacent ranks held by a single player — including ranks separated only by ranks already played — are interchangeable for trick-taking. The search branches once per group rather than once per card.

2. **Transposition table.** Different orderings of plays frequently lead to identical residual states. A cache, keyed on a canonical form of the state, ensures each distinct state is solved at most once.

The recursion advances **one trick at a time**: a call operates on a *trick-start state* (no cards on the table), branches over all 4-card trick outcomes reachable through legal play, and recurses on the resulting trick-start state for the next trick.

At every player decision-point — the leader's choice at trick-start, and each of the three follower choices within the trick — the algorithm exposes a per-card-group table. This gives downstream consumers a complete record of "if player X plays group G at this decision-point, the declarer side ends with N tricks".

---

## 2. Terms

- **Player** — one of N, E, S, W. Clockwise order: N → E → S → W → N. `next(p)` denotes the player to *p*'s left.
- **DeclarerSide** — the partnership whose trick count the solver maximizes. **Fixed for the duration of one top-level call**: it is the partnership of the player named `leader` in the solver's input (matching the framing of BRIDGE_RULES_SOLVER.md §6, "Maximum tricks the **leader's side** can win"). The *trick* leader changes from trick to trick as winners take the lead, but `DeclarerSide` and `DefenderSide` do not.
- **Trump** — one of ♣, ♦, ♥, ♠, NT.
- **State** — `(hand[N], hand[E], hand[S], hand[W], leader, trump)`. Each hand is a set of cards. `tricks_remaining := |hand[N]|` (all four hands hold the same number of cards at a trick-start state). A state is **terminal** when `tricks_remaining == 0`.
- **CardGroup** — a maximal subset of one hand's cards in one suit that is *equivalent* in the sense of §3.
- **TrickOutcome** — the 4-tuple of cards played to a trick, in play order starting from `leader`.

The algorithm operates only on trick-start states. Partial-trick inputs (`current_trick` non-empty per BRIDGE_RULES_SOLVER.md §5) are handled by the top-level driver in §8, which completes the partial trick before invoking the recursion.

---

## 3. Card-Equivalence Groups

### 3.1 Definition

Within a given state, two cards `X`, `Y` held by the same player are **equivalent** iff:
- They belong to the same suit, and
- No rank strictly between `X.rank` and `Y.rank` is held by any other player.

Cards already played, and cards in the same hand, do not count as "between". Only cards still held by **another** player split an equivalence group.

Equivalence is reflexive, symmetric, and transitive within a hand and suit. The equivalence classes partition each player's holdings in each suit into one or more **groups**.

### 3.2 Examples

| Hand (this suit) | Outstanding in other hands | Played out | Resulting groups |
|---|---|---|---|
| Q J T | — | — | one group `{Q,J,T}` |
| Q T   | — | J | one group `{Q,T}` (J no longer splits) |
| Q T   | J held by an opponent | — | two groups `{Q}`, `{T}` |
| A K 5 4 | Q held; J,T,9,8,7,6 played | — | two groups `{A,K}`, `{5,4}` (Q still splits K from 5) |
| A K 5 4 | nothing | Q,J,T,9,8,7,6 | one group `{A,K,5,4}` |

### 3.3 Group representative

When the algorithm "plays the group", it removes one specific card from the hand. By convention it removes the **lowest-ranked card** in the group. This is purely a tie-breaking rule for state identity: the trick-taking outcome is the same for any card in the group by definition, but choosing consistently means two recursion paths that differ only in within-group choices converge on the same successor state. This maximizes transposition-table hits without any further canonicalization.

---

## 4. Within-Trick Mechanics (Non-Recursive)

These rules are pure functions of a trick's cards and the state's trump. They are not recursive but are used by the recursion.

### 4.1 Legal cards for a follower

Given a partial trick `played_so_far` (1, 2, or 3 cards) and the next follower `f`:

- Let `suit_led := played_so_far[0].suit`.
- If `f`'s hand contains at least one card of `suit_led`, then `f` must follow suit. The legal moves are the equivalence groups in `hand[f]` restricted to `suit_led`.
- Otherwise, `f` may play any card. The legal moves are all equivalence groups across all four suits of `hand[f]`.

### 4.2 Trick winner

Given a complete `TrickOutcome` of four cards `(c1, c2, c3, c4)` played by `(leader, next(leader), next²(leader), next³(leader))` and the state's `trump`:

- If any `ci` is a trump card, the winner is the player who played the **highest-ranked trump** among them.
- Otherwise, the winner is the player who played the **highest-ranked card of `c1.suit`** among those that followed suit (a player who failed to follow suit cannot win a non-trump trick).

### 4.3 Successor state

Given a state `S` and a `TrickOutcome` whose winner is `w`:

`successor(S, outcome) :=` a new state with
- `hand[p]` for each player `p` equal to `S.hand[p]` with `p`'s played card removed,
- `leader := w`,
- `trump := S.trump`.

If `successor.tricks_remaining == 0`, the successor is terminal.

---

## 5. Recursive Algorithm — Types

```text
StateAnalysis = {
  declarer_tricks: int,                                # tricks declarer-side wins from this state onward (0 ≤ declarer_tricks ≤ tricks_remaining)
  leader: Player,                                      # player to lead the next trick
  per_leader_choice: Map<CardGroup, FollowerNode>,     # leader's options at this trick-start; empty iff terminal
}

FollowerNode =
  | NextFollower {
      follower: Player,                                # player to play next within the current trick
      per_follower_choice: Map<CardGroup, FollowerNode>,
      declarer_tricks: int,                            # = min/max over per_follower_choice (see §6.3)
    }
  | TrickComplete {
      trick: TrickOutcome,                             # the four cards played in order
      winner: Player,
      declarer_won_this_trick: bool,
      successor: StateAnalysis,                        # for the last trick, this is the terminal StateAnalysis (declarer_tricks = 0, per_leader_choice = {})
      declarer_tricks: int,                            # = successor.declarer_tricks + (1 if declarer_won_this_trick else 0)
    }
```

`declarer_tricks` is recorded on every node so any sub-analysis can be read off without re-traversing the tree. The leader's table at the root, for instance, lets the caller read `analysis.per_leader_choice[g].declarer_tricks` to see what happens if leader plays group `g`.

---

## 6. Recursive Algorithm — Functions

### 6.1 Top-level recursion: `solve`

```text
function solve(state: State) -> StateAnalysis:
    if state.tricks_remaining == 0:
        return StateAnalysis { declarer_tricks: 0, leader: ⊥, per_leader_choice: {} }

    key = canonical_key(state)
    if key in transposition_table:
        return transposition_table[key]

    per_leader_choice = {}
    for g in equivalence_groups(state.hand[state.leader]):
        per_leader_choice[g] = explore_follower(state, played_so_far = [rep(g)], follower_idx = 1)

    if state.leader ∈ DeclarerSide:
        declarer_tricks = max over g of per_leader_choice[g].declarer_tricks
    else:
        declarer_tricks = min over g of per_leader_choice[g].declarer_tricks

    result = StateAnalysis { declarer_tricks, leader: state.leader, per_leader_choice }
    transposition_table[key] = result
    return result
```

`rep(g)` denotes the lowest-ranked card in group `g` (§3.3).

### 6.2 Helper: `explore_follower`

```text
function explore_follower(state: State,
                          played_so_far: list[Card],
                          follower_idx: int)  -> FollowerNode:
    if follower_idx == 4:
        winner   = trick_winner(played_so_far, state.trump)           # §4.2
        outcome  = TrickOutcome(played_so_far)
        succ     = successor(state, outcome)                          # §4.3
        declarer_won = winner ∈ DeclarerSide
        succ_analysis = solve(succ)                                   # §6.1 handles the terminal case (returns declarer_tricks = 0)
        return TrickComplete {
            trick:                    outcome,
            winner:                   winner,
            declarer_won_this_trick:  declarer_won,
            successor:                succ_analysis,
            declarer_tricks:          succ_analysis.declarer_tricks + (1 if declarer_won else 0),
        }

    follower = next^follower_idx(state.leader)
    legal_groups = legal_follower_groups(state, follower, played_so_far)   # §4.1
    per_follower_choice = {}
    for g in legal_groups:
        per_follower_choice[g] = explore_follower(state,
                                                  played_so_far ++ [rep(g)],
                                                  follower_idx + 1)

    if follower ∈ DeclarerSide:
        declarer_tricks = max over g of per_follower_choice[g].declarer_tricks
    else:
        declarer_tricks = min over g of per_follower_choice[g].declarer_tricks

    return NextFollower { follower, per_follower_choice, declarer_tricks }
```

### 6.3 Aggregation rule

At every node, `declarer_tricks` aggregates the children's `declarer_tricks` by:
- `max` if the player about to choose at this node is on the **DeclarerSide**,
- `min` if on the **DefenderSide**.

The terminal `TrickComplete` node adds `1` for a trick declarer just won (§6.2).

---

## 7. Transposition Table

### 7.1 Canonical key

The state key for the cache is:

```text
canonical_key(state) := (
    sorted_tuple(state.hand[N]),
    sorted_tuple(state.hand[E]),
    sorted_tuple(state.hand[S]),
    sorted_tuple(state.hand[W]),
    state.leader,
    state.trump,
)
```

The hands are sorted into a canonical order (e.g., by suit then rank) so that two structurally identical hand-sets produce the same key regardless of insertion order.

`trump` and `leader` are technically constant across a single top-level call and could be omitted; they are included for safety in case the cache is reused across calls.

### 7.2 Lookup-before-compute

`solve` consults `transposition_table` immediately after the terminal-state check and returns a cached `StateAnalysis` verbatim on a hit. On a miss, the freshly computed `StateAnalysis` is inserted under its key before returning.

### 7.3 Why the convention of §3.3 matters

Because `rep(g)` always names the lowest-ranked card of a group, two recursion paths that differ only by within-group reordering produce identical successor states. Without this convention, the two paths could leave different cards in the player's hand (e.g., "J left after playing Q from {Q,J}" versus "Q left after playing J from {Q,J}"), defeating the cache for an entire family of equivalent positions.

---

## 8. Top-Level Driver

The recursion `solve` operates on *trick-start* states. The solver's published interface accepts states with 1–3 cards already on the current trick (`current_trick` in BRIDGE_RULES_SOLVER.md §5). The top-level driver bridges these:

```text
function solve_board(input: SolverInput) -> StateAnalysis | FollowerNode:
    m = len(input.current_trick)

    # input.leader is the *next* player to play. The actual leader of the
    # in-progress trick is m seats counter-clockwise from input.leader
    # (BRIDGE_RULES_SOLVER.md §5). When m == 0 the two coincide.
    trick_leader = ccw_seats(input.leader, m)

    state = State {
        hand:    input.hands,
        leader:  trick_leader,
        trump:   input.trump,
    }

    if m == 0:
        return solve(state)

    # Partial trick: complete it before entering the recursion.
    # Treat input.current_trick as a fixed prefix and explore follower
    # options for the remaining (4 − m) players.
    return explore_follower(state,
                            played_so_far = list(input.current_trick),
                            follower_idx  = m)
```

The result type for a partial-trick input is `FollowerNode` (per-card-group table for the *next* player to play); for a fresh-trick input it is `StateAnalysis`. Callers that want the trick-start view should pass an empty `current_trick`.

---

## 9. Properties

- **Correctness.** Each call to `solve` returns the minimax-optimal `declarer_tricks` for the residual play, by induction on `tricks_remaining`: terminal states return 0; recursive states aggregate optimally over all legal continuations.
- **Completeness over legal play.** Every legal sequence of plays is reachable through the branching in §6.
- **Equivalence-group soundness.** Replacing one card with another from the same equivalence group changes neither the trick-winner of the current trick (because all cards in the group rank-tie with each other relative to outstanding ranks) nor the structure of future plays under the §3.3 lowest-representative convention.
- **Termination.** Every recursive call strictly decreases `tricks_remaining`. The transposition table accelerates but is not required for termination.
