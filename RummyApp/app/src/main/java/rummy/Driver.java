package rummy;

import java.util.Properties;

public class Driver {
    public static final String DEFAULT_PROPERTIES_PATH = "properties/game1.properties";

    public static void main(String[] args) {
        final Properties properties = PropertiesLoader.loadPropertiesFile(DEFAULT_PROPERTIES_PATH);

        String mode = properties.getProperty("mode", "classic").toLowerCase(); // default to classic
        GameMode game;

        switch (mode) {
            case "classic":
                System.out.println("a");
                game = new ClassicRummy(properties);
                break;

            case "gin":
                System.out.println("isjvfsodvjifovj");
                game = new GinRummy(properties);
                break;

            case "rummy":
                // Generic fallback stub (if needed)
                game = new GameMode(properties) {
                    @Override
                    public String runApp() {
                        return "";
                    }

                    @Override
                    public boolean playARound() {
                        return false;
                    }
                };
                break;

            default:
                throw new IllegalArgumentException("Unknown game mode: " + mode);
        }

        String logResult = game.runApp();
        System.out.println("logResult = " + logResult);
    }
}
