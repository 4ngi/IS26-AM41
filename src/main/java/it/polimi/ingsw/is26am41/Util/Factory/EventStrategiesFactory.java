package it.polimi.ingsw.is26am41.Util.Factory;

import it.polimi.ingsw.is26am41.Cards.EventStrategies.*;

public class EventStrategiesFactory {
    public static EventStrategy create(String strategyName) {
        return switch (strategyName) {
            case "HunterStrategy"   -> new HunterStrategy();
            case "ArtistStrategy"   -> new ArtistStrategy();
            case "ShamanStrategy"   -> new ShamanStrategy();
            case "SustenanceStrategy" -> new SustenanceStrategy();
            default -> throw new IllegalArgumentException(
                    "Unknown event strategy: " + strategyName);
        };
    }

}
