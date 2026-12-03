package org.example.morris;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.example.morris.Point.*;
import static org.junit.jupiter.api.Assertions.*;

class PointTest {

    @Test
    void boardHasTwentyFourPoints() {
        assertEquals(24, Point.values().length);
    }

    @Test
    void everyPointBelongsToExactlyTwoMills() {
        for (Point p : Point.values()) {
            assertEquals(2, p.mills().size(), () -> p + " mills: " + p.mills());
        }
    }

    @Test
    void adjacencyIsSymmetric() {
        for (Point p : Point.values()) {
            for (Point n : p.neighbours()) {
                assertTrue(n.isAdjacentTo(p), () -> n + " should be adjacent to " + p);
            }
        }
    }

    @Test
    void cornersHaveTwoNeighboursAndMidpointsThreeOrFour() {
        Map<Integer, Long> pointsByNeighbourCount = Arrays.stream(Point.values())
                .collect(Collectors.groupingBy(p -> p.neighbours().size(), Collectors.counting()));

        assertEquals(Map.of(2, 12L, 3, 8L, 4, 4L), pointsByNeighbourCount);
    }

    @Test
    void knownNeighbourhoods() {
        assertEquals(Set.of(D1, A4), A1.neighbours());
        assertEquals(Set.of(A1, G1, D2), D1.neighbours());
        assertEquals(Set.of(D1, D3, B2, F2), D2.neighbours());
        assertEquals(Set.of(C3, E3, D2), D3.neighbours());
    }

    @Test
    void pointsOnTheSameCrossLineAreOnlyAdjacentToTheirDirectNeighbour() {
        assertFalse(D1.isAdjacentTo(D3));
        assertFalse(A1.isAdjacentTo(B2), "diagonals are not connected");
    }

    @Test
    void pointIsNotAdjacentToItself() {
        for (Point p : Point.values()) {
            assertFalse(p.isAdjacentTo(p));
        }
    }

    @Test
    void cornerBelongsToItsTwoLines() {
        assertEquals(Set.of(new Mill(A1, D1, G1), new Mill(A1, A4, A7)), Set.copyOf(A1.mills()));
    }
}
