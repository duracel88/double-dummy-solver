package com.example.dds.core;

import com.example.dds.model.Card;
import com.example.dds.model.NoTrump;
import com.example.dds.model.Player;
import com.example.dds.model.State;
import com.example.dds.model.TrickOutcome;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.example.dds.model.Player.*;
import static com.example.dds.model.Rank.*;
import static com.example.dds.model.Suit.SPADES;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TrickRulesSuccessorTest {

    @Test
    void removesPlayedCardsAndSetsLeaderToWinner() {
        Map<Player, Set<Card>> hands = new EnumMap<>(Player.class);
        hands.put(NORTH, Set.of(new Card(SPADES, ACE),   new Card(SPADES, TWO)));
        hands.put(EAST,  Set.of(new Card(SPADES, KING),  new Card(SPADES, THREE)));
        hands.put(SOUTH, Set.of(new Card(SPADES, QUEEN), new Card(SPADES, FOUR)));
        hands.put(WEST,  Set.of(new Card(SPADES, JACK),  new Card(SPADES, FIVE)));
        State state = new State(hands, NORTH, NoTrump.INSTANCE);

        TrickOutcome outcome = new TrickOutcome(
                List.of(new Card(SPADES, ACE), new Card(SPADES, KING),
                        new Card(SPADES, QUEEN), new Card(SPADES, JACK)),
                NORTH);

        State next = TrickRules.successor(state, outcome);

        assertEquals(Set.of(new Card(SPADES, TWO)),   next.hands().get(NORTH));
        assertEquals(Set.of(new Card(SPADES, THREE)), next.hands().get(EAST));
        assertEquals(Set.of(new Card(SPADES, FOUR)),  next.hands().get(SOUTH));
        assertEquals(Set.of(new Card(SPADES, FIVE)),  next.hands().get(WEST));
        assertEquals(NORTH, next.leader());   // N won with SA
        assertEquals(NoTrump.INSTANCE, next.trump());
    }
}
