package org.example.morris;

import org.example.morris.Action.Move;
import org.example.morris.Action.Place;
import org.example.morris.Action.Remove;
import org.example.morris.Outcome.Ongoing;
import org.example.morris.Outcome.Win;

import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import static org.example.morris.Color.WHITE;
import static org.example.morris.Phase.FLYING;
import static org.example.morris.Phase.MOVING;
import static org.example.morris.Phase.PLACING;
import static org.example.morris.WinReason.FEWER_THAN_THREE_PIECES;
import static org.example.morris.WinReason.NO_LEGAL_MOVES;

/**
 * A complete, immutable snapshot of a game. {@link #apply(Action)} returns the next state.
 *
 * @param awaitingRemoval {@code toMove} has just formed a mill and must now {@link Remove} a piece
 */
public record GameState(Board board, Color toMove, int whiteInHand, int blackInHand, boolean awaitingRemoval) {

    public static final int PIECES_PER_PLAYER = 9;
    /** A player with this many pieces (and none in hand) flies; with fewer, they have lost. */
    public static final int FLYING_THRESHOLD = 3;

    public GameState {
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(toMove, "toMove");
        requireValidSupply(board, Color.WHITE, whiteInHand);
        requireValidSupply(board, Color.BLACK, blackInHand);
        if (board.count(Color.WHITE) + whiteInHand < FLYING_THRESHOLD
                && board.count(Color.BLACK) + blackInHand < FLYING_THRESHOLD) {
            throw new IllegalArgumentException("Both players have fewer than %d pieces left; there is no winner"
                    .formatted(FLYING_THRESHOLD));
        }
        if (awaitingRemoval && board.count(toMove.opponent()) == 0) {
            throw new IllegalArgumentException(
                    "Awaiting removal, but %s has no piece on the board to remove".formatted(toMove.opponent()));
        }
    }

    private static void requireValidSupply(Board board, Color color, int inHand) {
        if (inHand < 0 || board.count(color) + inHand > PIECES_PER_PLAYER) {
            throw new IllegalArgumentException("%s has %d on board and %d in hand; at most %d in total"
                    .formatted(color, board.count(color), inHand, PIECES_PER_PLAYER));
        }
    }

    public static GameState initial() {
        return new GameState(Board.empty(), WHITE, PIECES_PER_PLAYER, PIECES_PER_PLAYER, false);
    }

    public int inHand(Color color) {
        return switch (color) {
            case WHITE -> whiteInHand;
            case BLACK -> blackInHand;
        };
    }

    /** Pieces still in play: on the board plus in hand. */
    public int piecesLeft(Color color) {
        return board.count(color) + inHand(color);
    }

    public Phase phaseOf(Color color) {
        if (inHand(color) > 0) {
            return PLACING;
        }
        return board.count(color) <= FLYING_THRESHOLD ? FLYING : MOVING;
    }

    public Outcome outcome() {
        for (Color color : Color.values()) {
            if (piecesLeft(color) < FLYING_THRESHOLD) {
                return new Win(color.opponent(), FEWER_THAN_THREE_PIECES);
            }
        }
        if (!awaitingRemoval && candidateActions().isEmpty()) {
            return new Win(toMove.opponent(), NO_LEGAL_MOVES);
        }
        return new Ongoing();
    }

    /** Every action {@link #apply} accepts in this state, in board order; empty once the game is over. */
    public Set<Action> legalActions() {
        return outcome().isOver() ? Set.of() : candidateActions();
    }

    public GameState apply(Action action) {
        Objects.requireNonNull(action, "action");
        requireGameNotOver();
        // Record patterns + sealed interface: no default branch needed, and adding a new
        // Action type turns this into a compile error until it is handled.
        return switch (action) {
            case Place(Point to) -> place(to);
            case Move(Point from, Point to) -> move(from, to);
            case Remove(Point at) -> remove(at);
        };
    }

    // ---- actions -------------------------------------------------------------------------

    private GameState place(Point to) {
        requireNoPendingRemoval();
        if (phaseOf(toMove) != PLACING) {
            throw new IllegalActionException(toMove + " has no pieces in hand; move a piece instead");
        }
        requireEmpty(to);
        int white = whiteInHand - (toMove == WHITE ? 1 : 0);
        int black = blackInHand - (toMove == WHITE ? 0 : 1);
        return afterLanding(board.with(to, toMove), to, white, black);
    }

    private GameState move(Point from, Point to) {
        requireNoPendingRemoval();
        Phase phase = phaseOf(toMove);
        if (phase == PLACING) {
            throw new IllegalActionException(toMove + " still has pieces in hand and must place them");
        }
        if (!board.isOccupiedBy(from, toMove)) {
            throw new IllegalActionException("There is no %s piece on %s".formatted(toMove, from));
        }
        requireEmpty(to);
        if (phase == MOVING && !from.isAdjacentTo(to)) {
            throw new IllegalActionException("%s is not adjacent to %s".formatted(to, from));
        }
        return afterLanding(board.without(from).with(to, toMove), to, whiteInHand, blackInHand);
    }

    private GameState remove(Point at) {
        if (!awaitingRemoval) {
            throw new IllegalActionException("No mill was formed, so nothing may be removed");
        }
        Color opponent = toMove.opponent();
        if (!board.isOccupiedBy(at, opponent)) {
            throw new IllegalActionException("There is no %s piece on %s".formatted(opponent, at));
        }
        if (!removablePieces().contains(at)) {
            throw new IllegalActionException(
                    "%s is in a mill and %s has pieces outside mills".formatted(at, opponent));
        }
        return new GameState(board.without(at), opponent, whiteInHand, blackInHand, false);
    }

    /** The mover keeps the turn to remove a piece if the landed piece closed a mill. */
    private GameState afterLanding(Board after, Point landed, int white, int black) {
        // The opponent-count guard can't trigger in real play; it prevents a state with nothing to remove.
        boolean millFormed = after.isInMill(landed) && after.count(toMove.opponent()) > 0;
        Color next = millFormed ? toMove : toMove.opponent();
        return new GameState(after, next, white, black, millFormed);
    }

    // ---- rule helpers --------------------------------------------------------------------

    private Set<Action> candidateActions() {
        var actions = new LinkedHashSet<Action>();
        if (awaitingRemoval) {
            removablePieces().forEach(at -> actions.add(new Remove(at)));
            return Collections.unmodifiableSet(actions);
        }
        switch (phaseOf(toMove)) {
            case PLACING -> board.emptyPoints().forEach(to -> actions.add(new Place(to)));
            case MOVING -> board.pointsOf(toMove).forEach(from -> from.neighbours().stream()
                    .filter(board::isEmpty)
                    .forEach(to -> actions.add(new Move(from, to))));
            case FLYING -> board.pointsOf(toMove).forEach(from -> board.emptyPoints()
                    .forEach(to -> actions.add(new Move(from, to))));
        }
        return Collections.unmodifiableSet(actions);
    }

    /** Opponent pieces outside mills; if every opponent piece is in a mill, all of them. */
    private Set<Point> removablePieces() {
        Set<Point> opponentPieces = board.pointsOf(toMove.opponent());
        var outsideMills = EnumSet.noneOf(Point.class);
        for (Point p : opponentPieces) {
            if (!board.isInMill(p)) {
                outsideMills.add(p);
            }
        }
        return outsideMills.isEmpty() ? opponentPieces : outsideMills;
    }

    private void requireGameNotOver() {
        Outcome outcome = outcome();
        if (outcome.isOver()) {
            throw new IllegalActionException("The game is over: " + outcome);
        }
    }

    private void requireNoPendingRemoval() {
        if (awaitingRemoval) {
            throw new IllegalActionException(toMove + " formed a mill and must remove a piece first");
        }
    }

    private void requireEmpty(Point point) {
        if (!board.isEmpty(point)) {
            throw new IllegalActionException(point + " is occupied");
        }
    }
}
