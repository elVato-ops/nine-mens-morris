package org.example.morris;

import org.example.morris.Action.Move;
import org.example.morris.Action.Remove;
import org.example.morris.Outcome.Ongoing;
import org.example.morris.Outcome.Win;
import org.junit.jupiter.api.Test;

import static org.example.morris.Color.BLACK;
import static org.example.morris.Color.WHITE;
import static org.example.morris.Point.*;
import static org.example.morris.WinReason.FEWER_THAN_THREE_PIECES;
import static org.example.morris.WinReason.NO_LEGAL_MOVES;
import static org.junit.jupiter.api.Assertions.*;

class WinConditionTest {

    private static GameState blackReducedToTwo() {
        var state = new GameState(Boards.parse("W: A1 D1 G4 F6  B: A7 D7 C5"), WHITE, 0, 0, false);
        return state.apply(new Move(G4, G1)).apply(new Remove(C5));
    }

    @Test
    void reducingOpponentToTwoPiecesWins() {
        assertEquals(new Win(WHITE, FEWER_THAN_THREE_PIECES), blackReducedToTwo().outcome());
    }

    @Test
    void twoPiecesOnBoardWithPiecesInHandHasNotLost() {
        var state = new GameState(Boards.parse("W: A1 D1 G4  B: A7 D7"), BLACK, 6, 5, false);
        assertEquals(new Ongoing(), state.outcome());
    }

    @Test
    void blockingEveryOpponentPieceWins() {
        var state = new GameState(Boards.parse("W: D1 A4 G4 D6  B: A1 G1 A7 G7"), WHITE, 0, 0, false);

        var next = state.apply(new Move(D6, D7));

        assertEquals(new Win(WHITE, NO_LEGAL_MOVES), next.outcome());
    }

    @Test
    void flyingPlayerIsNeverBlocked() {
        var state = new GameState(Boards.parse("W: D1 A4 G4 D7  B: A1 G1 A7"), BLACK, 0, 0, false);

        assertEquals(new Ongoing(), state.outcome());
        assertFalse(state.legalActions().isEmpty());
    }

    @Test
    void anyActionAfterTheGameIsOverIsIllegal() {
        var over = blackReducedToTwo();
        assertThrows(IllegalActionException.class, () -> over.apply(new Move(A7, A4)));
    }

    @Test
    void noLegalActionsOnceTheGameIsOver() {
        assertTrue(blackReducedToTwo().legalActions().isEmpty());
    }
}
