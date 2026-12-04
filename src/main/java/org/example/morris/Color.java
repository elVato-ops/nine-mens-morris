package org.example.morris;

public enum Color {
    WHITE, BLACK;

    public Color opponent() {
        return switch (this) {
            case WHITE -> BLACK;
            case BLACK -> WHITE;
        };
    }
}
