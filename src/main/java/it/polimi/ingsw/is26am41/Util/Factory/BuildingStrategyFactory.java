package it.polimi.ingsw.is26am41.Util.Factory;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.*;
import it.polimi.ingsw.is26am41.Cards.Characters.CharacterType;

import java.util.Map;
import java.util.function.Supplier;

public class BuildingStrategyFactory {

    private static final Map<String, Supplier<BuildingStrategy>> SIMPLE_STRATEGIES = Map.ofEntries(
            Map.entry("SixTimesFive", SixTimesFive::new),
            Map.entry("NoStarsLoss", NoStarLoss::new),
            Map.entry("TotemFood", TotemFood::new),
            Map.entry("InventorPairFoodBonus", InventorPairFoodBonus::new),
            Map.entry("ShamanDoubleWin", ShamanDoubleWin::new),
            Map.entry("HunterBonus", HunterBonus::new),
            Map.entry("DoubleBuilder", DoubleBuilder::new),
            Map.entry("CaveArtFoodPerArtist", CaveArtFoodPerArtist::new),
            Map.entry("SixTimesSix", SixTimesSix::new),
            Map.entry("ShamanStars", ShamanStars::new),
            Map.entry("AdditionalCard", AdditionalCard::new),
            Map.entry("PPBonus", PPBonus::new)
    );

    public static BuildingStrategy createSimple(String name) {
        Supplier<BuildingStrategy> supplier = SIMPLE_STRATEGIES.get(name);

        if (supplier == null) {
            throw new IllegalArgumentException("Unknown simple building strategy: " + name);
        }

        return supplier.get();
    }

    public static BuildingStrategy createTargeted(String name, String targetCharacterType, int pointsPP) {
        CharacterType targetType = CharacterType.valueOf(targetCharacterType);

        if ("SustenanceDiscount".equals(name)) {
            return new SustenanceDiscount(targetType);
        }

        if ("PPPerCardType".equals(name)) {
            return new PPPerCardType(targetType, pointsPP);
        }

        throw new IllegalArgumentException("Unknown targeted building strategy: " + name);
    }
}