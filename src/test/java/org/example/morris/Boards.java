package org.example.morris;

import java.util.EnumMap;
import java.util.Map;

/** Test helper: builds boards from a compact spec such as {@code "W: A1 D1  B: A7 G7"}. */
final class Boards {

    private Boards() {
    }

    static Board parse(String spec) {
        Map<Point, Color> pieces = new EnumMap<>(Point.class);
        Color current = null;
        for (String token : spec.trim().split("\\s+")) {
            switch (token) {
                case "" -> { } // blank spec
                case "W:" -> current = Color.WHITE;
                case "B:" -> current = Color.BLACK;
                default -> {
                    if (current == null) {
                        throw new IllegalArgumentException("Spec must start with W: or B: — " + spec);
                    }
                    if (pieces.put(Point.valueOf(token), current) != null) {
                        throw new IllegalArgumentException("Point listed twice: " + token);
                    }
                }
            }
        }
        return new Board(pieces);
    }
}