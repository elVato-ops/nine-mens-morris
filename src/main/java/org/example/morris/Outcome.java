package org.example.morris;

public sealed interface Outcome permits Outcome.Ongoing, Outcome.Win {

    /**
     * Exhaustive on purpose: adding a new outcome (e.g. a draw) fails compilation here until it
     * is classified, instead of silently counting as "not over".
     */
    default boolean isOver() {
        return switch (this) {
            case Ongoing o -> false;
            case Win w -> true;
        };
    }

    record Ongoing() implements Outcome {
    }

    record Win(Color winner, WinReason reason) implements Outcome {
    }
}