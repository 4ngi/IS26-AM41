package it.polimi.ingsw.is26am41.Util.Factory;

import it.polimi.ingsw.is26am41.Board.TurnOrderTile;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.*;

public class BuildingEffectStrategyFactory {

    public static BuildingStrategy create(String name, String targetType) {
        return switch (name) {
            case "SixTimesFive"                -> new SixTimesFive();
            case "SustenanceDiscountGatherer",
                 "SustenanceDiscountArtist",
                 "FoodDiscountInventor"        -> new SustenanceDiscount(targetType);
            case "NoStarsLoss"                 -> new NoStarLoss();
            case "TotemFood"                   -> new TotemFood();
            case "InventorPairFoodBonus"        -> new InventorPairFoodBonus();
            case "ShamanDoubleWin"             -> new ShamanDoubleWin();
            case "HunterBonus"                 -> new HunterBonus();
            case "DoubleBuilder"               -> new DoubleBuilder();
            case "CaveArtFoodPerArtist"        -> new CaveArtFoodPerArtist();
            case "SixTimesSix"                 -> new SixTimesSix();
            case "ShamanStars"                 -> new ShamanStars();
            case "PPperArtist", "PPperInventor",
                 "PPPerGatherer", "PPPerShaman",
                 "PPPerHunter",  "PPPerBuilder" -> new PPPerCardType(targetType);
            case "AdditionalCard"              -> new AdditionalCard();
            case "FlatPPBonus"                 -> new PPBonus();
            default -> throw new IllegalArgumentException(
                    "Unknown building strategy: " + name);
        };
    }
}