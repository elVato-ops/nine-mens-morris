package org.example.morris;

/**
 * Something the player to move can do. Sealed, so a {@code switch} over an action is checked
 * for exhaustiveness by the compiler. Flying is a {@link Move}; whether it may jump is decided
 * by the player's {@link Phase}.
 */
public sealed interface Action permits Action.Place, Action.Move, Action.Remove {

    record Place(Point to) implements Action {
    }

    record Move(Point from, Point to) implements Action {
    }

    record Remove(Point at) implements Action {
    }
}