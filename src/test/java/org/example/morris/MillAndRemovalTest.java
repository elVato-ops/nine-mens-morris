package org.example.morris;

import org.example.morris.Action.Move;
import org.example.morris.Action.Place;
import org.example.morris.Action.Remove;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.example.morris.Color.BLACK;
import static org.example.morris.Color.WHITE;
import static org.example.morris.Point.*;
import static org.junit.jupiter.api.Assertions.*;

class MillAndRemovalTest {

    @Test
    void placingThatCompletesAMillAwaitsRemovalBySamePlayer() {
        var state = new GameState(Boards.parse("W: A1 D1  B: A7 C5"), WHITE, 7, 7, false);

        var next = state.apply(new Place(G1));

        assertTrue(next.awaitingRemoval());
        assertEquals(WHITE, next.toMove());
        assertEquals(6, next.inHand(WHITE));
    }

    @Test
    void movingThatCompletesAMillAwaitsRemoval() {
        var state = new GameState(Boards.parse("W: A1 D1 G4 F6  B: A7 D7 C5 E3"), WHITE, 0, 0, false);

        var next = state.apply(new Move(G4, G1));

        assertTrue(next.awaitingRemoval());
        assertEquals(WHITE, next.toMove());
    }

    @Test
    void movingOutOfAMillAndBackFormsItAgain() {
        var state = new GameState(Boards.parse("W: A1 D1 G1 F6  B: A7 D7 C5 E3"), WHITE, 0, 0, false);

        var out = state.apply(new Move(G1, G4));
        assertFalse(out.awaitingRemoval());

        var back = out.apply(new Move(C5, C4)).apply(new Move(G4, G1));
        assertTrue(back.awaitingRemoval());
    }

    @Test
    void existingMillElsewhereDoesNotTriggerRemoval() {
        var state = new GameState(Boards.parse("W: A1 D1 G1 F6  B: A7 D7 C5 E3"), WHITE, 0, 0, false);

        var next = state.apply(new Move(F6, F4));

        assertFalse(next.awaitingRemoval());
        assertEquals(BLACK, next.toMove());
    }

    @Test
    void formingTwoMillsAtOnceAllowsOnlyOneRemoval() {
        var state = new GameState(Boards.parse("W: D1 G1 A4 A7  B: B2 D2 C5 E5"), WHITE, 5, 5, false);

        var afterMill = state.apply(new Place(A1));
        assertTrue(afterMill.awaitingRemoval());

        var afterRemoval = afterMill.apply(new Remove(C5));
        assertFalse(afterRemoval.awaitingRemoval());
        assertEquals(BLACK, afterRemoval.toMove());
    }

    @Test
    void whileAwaitingRemovalOnlyRemoveIsLegal() {
        var state = new GameState(Boards.parse("W: A1 D1  B: A7 C5"), WHITE, 7, 7, false)
                .apply(new Place(G1));

        assertThrows(IllegalActionException.class, () -> state.apply(new Place(B4)));
        assertTrue(state.legalActions().stream().allMatch(a -> a instanceof Remove));
    }

    @Test
    void removingOpponentPieceClearsFlagAndPassesTurn() {
        var state = new GameState(Boards.parse("W: A1 D1  B: A7 C5"), WHITE, 7, 7, false)
                .apply(new Place(G1));

        var next = state.apply(new Remove(C5));

        assertTrue(next.board().isEmpty(C5));
        assertFalse(next.awaitingRemoval());
        assertEquals(BLACK, next.toMove());
    }

    @Test
    void pieceInAMillIsProtectedWhileOpponentHasPiecesOutsideMills() {
        var state = new GameState(Boards.parse("W: A1 D1  B: A7 D7 G7 C5"), WHITE, 7, 5, false)
                .apply(new Place(G1));

        assertThrows(IllegalActionException.class, () -> state.apply(new Remove(D7)));
        assertEquals(Set.of(new Remove(C5)), state.legalActions());
    }

    @Test
    void pieceInAMillMayBeRemovedWhenAllOpponentPiecesAreInMills() {
        var state = new GameState(Boards.parse("W: A1 D1  B: A7 D7 G7"), WHITE, 7, 6, false)
                .apply(new Place(G1));

        assertEquals(Set.of(new Remove(A7), new Remove(D7), new Remove(G7)), state.legalActions());
        assertTrue(state.apply(new Remove(D7)).board().isEmpty(D7));
    }

    @Test
    void removingOwnPieceOrEmptyPointIsIllegal() {
        var state = new GameState(Boards.parse("W: A1 D1  B: A7 C5"), WHITE, 7, 7, false)
                .apply(new Place(G1));

        assertThrows(IllegalActionException.class, () -> state.apply(new Remove(A1)));
        assertThrows(IllegalActionException.class, () -> state.apply(new Remove(B4)));
    }

    @Test
    void millWithNoOpponentPieceOnBoardSimplyPassesTheTurn() {
        // Not reachable in real play; guards against a stuck "awaiting removal" state.
        var state = new GameState(Boards.parse("W: A1 D1"), WHITE, 7, 9, false);

        var next = state.apply(new Place(G1));

        assertFalse(next.awaitingRemoval());
        assertEquals(BLACK, next.toMove());
    }
}
