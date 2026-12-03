package org.example.morris;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Immutable piece placement. Knows nothing about turns or rules beyond what a mill is.
 */
public record Board(Map<Point, Color> pieces) {

    private static final Board EMPTY = new Board(Map.of());

    public Board {
        // Defensive copy into an EnumMap: iteration (and toString) follow board order.
        var copy = new EnumMap<Point, Color>(Point.class);
        pieces.forEach((point, color) -> copy.put(
                Objects.requireNonNull(point, "point"), Objects.requireNonNull(color, "color")));
        pieces = Collections.unmodifiableMap(copy);
    }

    public static Board empty() {
        return EMPTY;
    }

    public Optional<Color> at(Point point) {
        return Optional.ofNullable(pieces.get(point));
    }

    public boolean isEmpty(Point point) {
        return !pieces.containsKey(point);
    }

    public boolean isOccupiedBy(Point point, Color color) {
        Objects.requireNonNull(color, "color"); // null would otherwise match every empty point
        return pieces.get(point) == color;
    }

    public Board with(Point point, Color color) {
        Objects.requireNonNull(color, "color");
        if (!isEmpty(point)) {
            throw new IllegalArgumentException(point + " is already occupied");
        }
        var copy = new EnumMap<Point, Color>(Point.class);
        copy.putAll(pieces);
        copy.put(point, color);
        return new Board(copy);
    }

    public Board without(Point point) {
        if (isEmpty(point)) {
            throw new IllegalArgumentException(point + " is empty");
        }
        var copy = new EnumMap<Point, Color>(Point.class);
        copy.putAll(pieces);
        copy.remove(point);
        return new Board(copy);
    }

    public int count(Color color) {
        return (int) pieces.values().stream().filter(c -> c == color).count();
    }

    public Set<Point> pointsOf(Color color) {
        var points = EnumSet.noneOf(Point.class);
        pieces.forEach((point, c) -> {
            if (c == color) {
                points.add(point);
            }
        });
        return Collections.unmodifiableSet(points);
    }

    public Set<Point> emptyPoints() {
        var points = EnumSet.allOf(Point.class);
        points.removeAll(pieces.keySet());
        return Collections.unmodifiableSet(points);
    }

    /** True if the piece on {@code point} is part of a complete line of its own color. */
    public boolean isInMill(Point point) {
        return at(point)
                .map(color -> point.mills().stream()
                        .anyMatch(mill -> mill.points().stream().allMatch(p -> isOccupiedBy(p, color))))
                .orElse(false);
    }
}
