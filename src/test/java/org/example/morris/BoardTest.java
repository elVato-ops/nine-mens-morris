package org.example.morris;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.example.morris.Color.BLACK;
import static org.example.morris.Color.WHITE;
import static org.example.morris.Point.*;
import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    void emptyBoardHasNoPieces() {
        var board = Board.empty();
        assertEquals(0, board.count(WHITE));
        assertEquals(0, board.count(BLACK));
        assertEquals(24, board.emptyPoints().size());
        assertEquals(Optional.empty(), board.at(A1));
    }

    @Test
    void withReturnsNewBoardAndLeavesOriginalUnchanged() {
        var original = Board.empty();
        var updated = original.with(A1, WHITE);

        assertEquals(Optional.of(WHITE), updated.at(A1));
        assertTrue(original.isEmpty(A1));
    }

    @Test
    void withoutReturnsNewBoardAndLeavesOriginalUnchanged() {
        var original = Boards.parse("W: A1");
        var updated = original.without(A1);

        assertTrue(updated.isEmpty(A1));
        assertEquals(Optional.of(WHITE), original.at(A1));
    }

    @Test
    void withOnOccupiedPointAndWithoutOnEmptyPointAreRejected() {
        var board = Boards.parse("W: A1");
        assertThrows(IllegalArgumentException.class, () -> board.with(A1, BLACK));
        assertThrows(IllegalArgumentException.class, () -> board.without(D1));
    }

    @Test
    void countsAndPointsPerColor() {
        var board = Boards.parse("W: A1 D1 G4  B: A7");

        assertEquals(3, board.count(WHITE));
        assertEquals(1, board.count(BLACK));
        assertEquals(Set.of(A1, D1, G4), board.pointsOf(WHITE));
        assertEquals(Set.of(A7), board.pointsOf(BLACK));
        assertEquals(20, board.emptyPoints().size());
    }

    @Test
    void fullLineOfOneColorIsAMill() {
        var board = Boards.parse("W: A1 D1 G1");
        assertTrue(board.isInMill(A1));
        assertTrue(board.isInMill(D1));
        assertTrue(board.isInMill(G1));
    }

    @Test
    void twoInARowOrMixedLineIsNotAMill() {
        assertFalse(Boards.parse("W: A1 D1").isInMill(A1));
        assertFalse(Boards.parse("W: A1 D1  B: G1").isInMill(A1));
        assertFalse(Boards.parse("W: A1 D1 G1").isInMill(A4), "empty point is never in a mill");
    }

    @Test
    void piecesMapCannotBeModifiedFromOutside() {
        Map<Point, Color> source = new HashMap<>(Map.of(A1, WHITE));
        var board = new Board(source);

        source.put(D1, BLACK);

        assertTrue(board.isEmpty(D1), "board must copy its input");
        assertThrows(UnsupportedOperationException.class, () -> board.pieces().put(G1, WHITE));
    }

    @Test
    void piecesIterateInBoardOrder() {
        var board = new Board(Map.of(G7, WHITE, A1, BLACK, D1, WHITE));
        assertEquals(List.of(A1, D1, G7), List.copyOf(board.pieces().keySet()));
    }

    @Test
    void nullColorIsRejected() {
        var withNull = new HashMap<Point, Color>();
        withNull.put(A1, null);

        assertThrows(NullPointerException.class, () -> new Board(withNull));
        assertThrows(NullPointerException.class, () -> Board.empty().isOccupiedBy(A1, null));
    }

    @Test
    void boardsWithSamePiecesAreEqual() {
        assertEquals(Board.empty().with(A1, WHITE).with(A7, BLACK), Boards.parse("B: A7  W: A1"));
    }
}
