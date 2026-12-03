package org.example.morris;

import org.junit.jupiter.api.Test;

import static org.example.morris.Color.BLACK;
import static org.example.morris.Color.WHITE;
import static org.junit.jupiter.api.Assertions.*;

/** Constructor validation: states the game could never reach, or never leave, are rejected. */
class GameStateTest {

    @Test
    void rejectsMoreThanNinePiecesPerPlayer() {
        var board = Boards.parse("W: A1");
        assertThrows(IllegalArgumentException.class, () -> new GameState(board, WHITE, 9, 9, false));
    }

    @Test
    void rejectsNegativeHand() {
        assertThrows(IllegalArgumentException.class, () -> new GameState(Board.empty(), WHITE, -1, 9, false));
    }

    @Test
    void rejectsAwaitingRemovalWhenOpponentHasNothingToRemove() {
        var board = Boards.parse("W: A1 D1 G1");
        assertThrows(IllegalArgumentException.class, () -> new GameState(board, WHITE, 6, 9, true));
    }

    @Test
    void rejectsBothPlayersBelowThreePieces() {
        var board = Boards.parse("W: A1 D1  B: A7");
        assertThrows(IllegalArgumentException.class, () -> new GameState(board, BLACK, 0, 0, false));
    }
}
