package org.example.morris;

import java.util.List;
import java.util.Objects;

import static org.example.morris.Point.*;

/**
 * Three points in a line. Points are listed in order along the line, so {@code first}-{@code middle}
 * and {@code middle}-{@code last} are the board's connections. This table is the single description
 * of the board's layout: adjacency is derived from it (see {@link Point#neighbours()}).
 */
public record Mill(Point first, Point middle, Point last) {

    public static final List<Mill> ALL = List.of(
            // horizontal lines
            new Mill(A1, D1, G1),
            new Mill(B2, D2, F2),
            new Mill(C3, D3, E3),
            new Mill(A4, B4, C4),
            new Mill(E4, F4, G4),
            new Mill(C5, D5, E5),
            new Mill(B6, D6, F6),
            new Mill(A7, D7, G7),
            // vertical lines
            new Mill(A1, A4, A7),
            new Mill(B2, B4, B6),
            new Mill(C3, C4, C5),
            new Mill(D1, D2, D3),
            new Mill(D5, D6, D7),
            new Mill(E3, E4, E5),
            new Mill(F2, F4, F6),
            new Mill(G1, G4, G7)
    );

    public Mill {
        Objects.requireNonNull(first, "first");
        Objects.requireNonNull(middle, "middle");
        Objects.requireNonNull(last, "last");
        if (first == middle || middle == last || first == last) {
            throw new IllegalArgumentException("A mill needs three distinct points");
        }
    }

    public List<Point> points() {
        return List.of(first, middle, last);
    }

    public boolean contains(Point point) {
        return first == point || middle == point || last == point;
    }
}
