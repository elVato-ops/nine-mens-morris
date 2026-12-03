package org.example.morris;

import org.example.morris.Action.Move;
import org.example.morris.Action.Place;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.example.morris.Color.BLACK;
import static org.example.morris.Color.WHITE;
import static org.example.morris.Phase.MOVING;
import static org.example.morris.Point.*;
import static org.junit.jupiter.api.Assertions.*;

class MovingTest {

    // Four pieces each, nothing in hand, no mills.
    private final GameState state = new GameState(
            Boards.parse("W: A1 A4 D2 E5  B: G1 F4 D6 A7"), WHITE, 0, 0, false);

    @Test
    void bothPlayersAreInMovingPhase() {
        assertEquals(MOVING, state.phaseOf(WHITE));
        assertEquals(MOVING, state.phaseOf(BLACK));
    }

    @Test
    void movingToAdjacentEmptyPointSucceedsAndPassesTurn() {
        var next = state.apply(new Move(A1, D1));

        assertTrue(next.board().isEmpty(A1));
        assertEquals(Optional.of(WHITE), next.board().at(D1));
        assertEquals(BLACK, next.toMove());
        assertFalse(next.awaitingRemoval());
    }

    @Test
    void movingToNonAdjacentPointIsIllegal() {
        assertThrows(IllegalActionException.class, () -> state.apply(new Move(A1, B2)));
        assertThrows(IllegalActionException.class, () -> state.apply(new Move(D2, D5)));
    }

    @Test
    void movingOntoOccupiedPointIsIllegal() {
        assertThrows(IllegalActionException.class, () -> state.apply(new Move(A1, A4)), "own piece");
        assertThrows(IllegalActionException.class, () -> state.apply(new Move(A4, A7)), "opponent piece");
    }

    @Test
    void movingOpponentPieceOrFromEmptyPointIsIllegal() {
        assertThrows(IllegalActionException.class, () -> state.apply(new Move(G1, D1)));
        assertThrows(IllegalActionException.class, () -> state.apply(new Move(D1, D3)));
    }

    @Test
    void placingWithEmptyHandIsIllegal() {
        assertThrows(IllegalActionException.class, () -> state.apply(new Place(G7)));
    }

    @Test
    void legalActionsAreAdjacentMovesIntoEmptyPoints() {
        Set<Action> expected = Set.of(
                new Move(A1, D1),
                new Move(A4, B4),
                new Move(D2, D1), new Move(D2, D3), new Move(D2, B2), new Move(D2, F2),
                new Move(E5, D5), new Move(E5, E4));

        assertEquals(expected, state.legalActions());
    }
}
