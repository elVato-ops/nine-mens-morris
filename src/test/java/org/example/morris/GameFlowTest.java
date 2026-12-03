package org.example.morris;

import org.example.morris.Action.Move;
import org.example.morris.Action.Place;
import org.example.morris.Action.Remove;
import org.example.morris.Outcome.Ongoing;
import org.example.morris.Outcome.Win;
import org.junit.jupiter.api.Test;

import static org.example.morris.Color.BLACK;
import static org.example.morris.Color.WHITE;
import static org.example.morris.Phase.FLYING;
import static org.example.morris.Phase.MOVING;
import static org.example.morris.Point.*;
import static org.example.morris.WinReason.FEWER_THAN_THREE_PIECES;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Plays one full game from the initial position. White fills the outer square (four mills while
 * placing), then repeatedly opens and closes the A1-D1-G1 mill via D2 until Black is down to two.
 */
class GameFlowTest {

    private GameState state = GameState.initial();

    /** Applies actions in order, checking each one is listed by legalActions() first. */
    private void play(Action... actions) {
        for (Action action : actions) {
            var before = state;
            assertTrue(before.legalActions().contains(action), () -> action + " should be legal in " + before);
            state = before.apply(action);
        }
    }

    @Test
    void fullGame() {
        // Placing: White's first mill.
        play(place(A1), place(C3), place(D1), place(E3), place(G1));
        assertTrue(state.awaitingRemoval());
        play(remove(C3));

        // Placing: three more mills on the outer square.
        play(place(C5), place(G4), place(E5), place(G7), remove(E3));
        play(place(B2), place(D7), place(F2), place(A7), remove(C5));
        play(place(B6), place(A4), remove(E5));

        // Last placements.
        play(place(F6), place(C4), place(D3));
        assertEquals(MOVING, state.phaseOf(WHITE));
        assertEquals(MOVING, state.phaseOf(BLACK));
        assertEquals(5, state.board().count(BLACK));

        // Moving: open and close the A1-D1-G1 mill twice.
        play(move(D1, D2), move(D3, E3), move(D2, D1), remove(B2));
        play(move(E3, D3), move(D1, D2), move(D3, E3), move(D2, D1), remove(F2));
        assertEquals(FLYING, state.phaseOf(BLACK));
        assertEquals(new Ongoing(), state.outcome());

        // Flying: Black jumps across the board, but White closes the mill once more.
        play(move(E3, C3), move(D1, D2), move(C3, E5), move(D2, D1), remove(B6));

        assertEquals(new Win(WHITE, FEWER_THAN_THREE_PIECES), state.outcome());
        assertTrue(state.legalActions().isEmpty());
    }

    private static Action place(Point to) {
        return new Place(to);
    }

    private static Action move(Point from, Point to) {
        return new Move(from, to);
    }

    private static Action remove(Point at) {
        return new Remove(at);
    }
}