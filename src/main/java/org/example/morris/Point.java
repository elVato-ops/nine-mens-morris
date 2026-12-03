package org.example.morris;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The 24 points of the board in standard notation: files a-g, ranks 1-7.
 * <pre>
 * 7  A7 ---------- D7 ---------- G7
 *    |             |             |
 * 6  |   B6 ------ D6 ------ F6  |
 *    |   |         |         |   |
 * 5  |   |   C5 -- D5 -- E5  |   |
 *    |   |   |           |   |   |
 * 4  A4 - B4 - C4        E4 - F4 - G4
 *    |   |   |           |   |   |
 * 3  |   |   C3 -- D3 -- E3  |   |
 *    |   |         |         |   |
 * 2  |   B2 ------ D2 ------ F2  |
 *    |             |             |
 * 1  A1 ---------- D1 ---------- G1
 *    a   b   c     d     e   f   g
 * </pre>
 */
public enum Point {
    A1, D1, G1,
    B2, D2, F2,
    C3, D3, E3,
    A4, B4, C4, E4, F4, G4,
    C5, D5, E5,
    B6, D6, F6,
    A7, D7, G7;

    public Set<Point> neighbours() {
        return Lookup.NEIGHBOURS.get(this);
    }

    public boolean isAdjacentTo(Point other) {
        return neighbours().contains(other);
    }

    public List<Mill> mills() {
        return Lookup.MILLS.get(this);
    }

    /**
     * Initialization-on-demand holder: these tables are built on first use, after every enum
     * constant exists, so reading {@link Mill#ALL} here is safe.
     */
    private static final class Lookup {
        static final Map<Point, Set<Point>> NEIGHBOURS;
        static final Map<Point, List<Mill>> MILLS;

        static {
            Map<Point, Set<Point>> neighbours = new EnumMap<>(Point.class);
            Map<Point, List<Mill>> mills = new EnumMap<>(Point.class);
            for (Point p : values()) {
                neighbours.put(p, EnumSet.noneOf(Point.class));
                mills.put(p, new ArrayList<>());
            }
            for (Mill mill : Mill.ALL) {
                List<Point> line = mill.points();
                for (int i = 0; i < line.size(); i++) {
                    mills.get(line.get(i)).add(mill);
                    if (i > 0) {
                        neighbours.get(line.get(i)).add(line.get(i - 1));
                        neighbours.get(line.get(i - 1)).add(line.get(i));
                    }
                }
            }
            neighbours.replaceAll((p, set) -> Collections.unmodifiableSet(set));
            mills.replaceAll((p, list) -> List.copyOf(list));
            NEIGHBOURS = Collections.unmodifiableMap(neighbours);
            MILLS = Collections.unmodifiableMap(mills);
        }
    }
}
