package org.example.morris;

import org.example.morris.Action.Move;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.example.morris.Color.BLACK;
import static org.example.morris.Color.WHITE;
import static org.example.morris.Phase.FLYING;
import static org.example.morris.Phase.MOVING;
import static org.example.morris.Phase.PLACING;
import static org.example.morris.Point.*;
import static org.junit.jupiter.api.Assertions.*;

class FlyingTest {

    private static final Board BOARD = Boards.parse("W: A1 D1 B4  B: G7 F6 E5 D6");

    private final GameState whiteToMove = new GameState(BOARD, WHITE, 0, 0, false);
    private final GameState blackToMove = new GameState(BOARD, BLACK, 0, 0, false);

    @Test
    void playerWithThreePiecesAndEmptyHandFlies() {
        assertEquals(FLYING, whiteToMove.phaseOf(WHITE));
        assertEquals(MOVING, whiteToMove.phaseOf(BLACK), "phase is per player");
    }

    @Test
    void flyingPlayerMayMoveToAnyEmptyPoint() {
        var next = whiteToMove.apply(new Move(A1, G4));

        assertEquals(Optional.of(WHITE), next.board().at(G4));
        assertTrue(next.board().isEmpty(A1));
    }

    @Test
    void opponentWithMoreThanThreePiecesStillMovesOnlyToNeighbours() {
        assertThrows(IllegalActionException.class, () -> blackToMove.apply(new Move(G7, A4)));
    }

    @Test
    void threePiecesOnBoardWithPiecesInHandIsStillPlacing() {
        var placing = new GameState(BOARD, WHITE, 6, 5, false);
        assertEquals(PLACING, placing.phaseOf(WHITE));
    }

    @Test
    void legalActionsForFlyingCoverEveryEmptyPointForEachPiece() {
        Set<Action> expected = new HashSet<>();
        for (Point from : BOARD.pointsOf(WHITE)) {
            for (Point to : BOARD.emptyPoints()) {
                expected.add(new Move(from, to));
            }
        }

        assertEquals(expected, whiteToMove.legalActions());
    }
}
