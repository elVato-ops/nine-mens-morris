package org.example.morris;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.example.morris.Point.*;
import static org.junit.jupiter.api.Assertions.*;

class MillTest {

    @Test
    void thereAreSixteenDistinctMills() {
        assertEquals(16, Mill.ALL.size());
        assertEquals(16, Set.copyOf(Mill.ALL).size());
    }

    @Test
    void millRejectsRepeatedPoints() {
        var e = assertThrows(IllegalArgumentException.class, () -> new Mill(A1, D1, A1));
        assertEquals("A mill needs three distinct points", e.getMessage());
    }

    @Test
    void containsReportsMembership() {
        var mill = new Mill(A1, D1, G1);
        assertTrue(mill.contains(D1));
        assertFalse(mill.contains(D2));
    }
}
