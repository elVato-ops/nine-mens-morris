package org.example.morris;

import java.io.Serial;

/** Thrown when an action breaks the rules in the current state. */
public class IllegalActionException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public IllegalActionException(String message) {
        super(message);
    }
}