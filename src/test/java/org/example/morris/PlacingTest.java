package org.example.morris;

import org.example.morris.Action.Move;
import org.example.morris.Action.Place;
import org.example.morris.Action.Remove;
import org.example.morris.Outcome.Ongoing;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.example.morris.Color.BLACK;
import static org.example.morris.Color.WHITE;
import static org.example.morris.Phase.MOVING;
import static org.example.morris.Phase.PLACING;
import static org.example.morris.Point.*;
import static org.junit.jupiter.api.Assertions.*;

class PlacingTest {

    @Test
    void initialState() {
        var state = GameState.initial();

        assertEquals(WHITE, state.toMove());
        assertEquals(9, state.inHand(WHITE));
        assertEquals(9, state.inHand(BLACK));
        assertEquals(PLACING, state.phaseOf(WHITE));
        assertEquals(PLACING, state.phaseOf(BLACK));
        assertFalse(state.awaitingRemoval());
        assertEquals(new Ongoing(), state.outcome());
    }

    @Test
    void placingAddsPieceDecrementsHandAndPassesTurn() {
        var state = GameState.initial().apply(new Place(A1));

        assertEquals(Optional.of(WHITE), state.board().at(A1));
        assertEquals(8, state.inHand(WHITE));
        assertEquals(9, state.inHand(BLACK));
        assertEquals(BLACK, state.toMove());
    }

    @Test
    void placingOnOccupiedPointIsIllegal() {
        var state = GameState.initial().apply(new Place(A1));
        assertThrows(IllegalActionException.class, () -> state.apply(new Place(A1)));
    }

    @Test
    void movingWhilePiecesInHandIsIllegal() {
        var state = GameState.initial().apply(new Place(A1)).apply(new Place(G7));
        assertThrows(IllegalActionException.class, () -> state.apply(new Move(A1, D1)));
    }

    @Test
    void removingWithoutAMillIsIllegal() {
        var state = GameState.initial().apply(new Place(A1)).apply(new Place(G7));
        assertThrows(IllegalActionException.class, () -> state.apply(new Remove(G7)));
    }

    @Test
    void afterEighteenPlacementsWithoutMillsBothPlayersMove() {
        // Neither final position contains a mill, so no placement along the way can form one.
        var white = List.of(A1, D1, B2, D2, A4, B4, C5, D5, F6);
        var black = List.of(G1, F2, C3, D3, C4, E4, G4, B6, A7);

        var state = GameState.initial();
        for (int i = 0; i < 9; i++) {
            state = state.apply(new Place(white.get(i))).apply(new Place(black.get(i)));
        }

        assertEquals(MOVING, state.phaseOf(WHITE));
        assertEquals(MOVING, state.phaseOf(BLACK));
        assertEquals(WHITE, state.toMove());
        assertEquals(new Ongoing(), state.outcome());
    }

    @Test
    void legalActionsDuringPlacingAreAPlaceOnEveryEmptyPoint() {
        var state = GameState.initial().apply(new Place(A1));

        var actions = state.legalActions();

        assertEquals(23, actions.size());
        assertTrue(actions.stream().allMatch(a -> a instanceof Place(Point to) && to != A1));
    }
}
