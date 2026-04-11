package it.polimi.ingsw.is26am41.Util.Factory;

import it.polimi.ingsw.is26am41.Cards.EventStrategies.*;

import java.util.Map;
import java.util.function.Supplier;

public class EventStrategyFactory {

    private static final Map<String, Supplier<EventStrategy>> EVENT_STRATEGIES = Map.ofEntries(
            Map.entry("HunterStrategy", HunterStrategy::new),
            Map.entry("ArtistStrategy", ArtistStrategy::new),
            Map.entry("ShamanStrategy", ShamanStrategy::new),
            Map.entry("SustenanceStrategy", SustenanceStrategy::new)
    );

    public static EventStrategy create(String strategyName) {
        Supplier<EventStrategy> supplier = EVENT_STRATEGIES.get(strategyName);

        if (supplier == null) {
            throw new IllegalArgumentException("Unknown event strategy: " + strategyName);
        }

        return supplier.get();
    }
}