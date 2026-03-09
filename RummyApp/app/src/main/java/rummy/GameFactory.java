package rummy;

import java.util.Properties;

class GameFactory {
    public static GameMode createGame(String mode) {
        switch (mode.toLowerCase()) {
            case "classic":
                return new ClassicRummy(new Properties());
            case "gin":
                return new GinRummy(new Properties());
            default:
                throw new IllegalArgumentException("Unknown game mode: " + mode);
        }
    }
}