/*package it.polimi.ingsw.is26am41.Util.Factory;

public class BuildingEffectStrategyFactory {
    public static BuildingEffectStrategy create(String name, String targetType) {
        return switch (name) {
            case "SixTimesFive"           -> new SixTimesFiveStrategy();
            case "SustenanceDiscountGatherer",
                 "SustenanceDiscountArtist",
                 "FoodDiscountInventor"   -> new SustenanceDiscountStrategy(targetType);
            case "NoStarsLoss"            -> new NoStarsLossStrategy();
            case "TotemFood"              -> new TotemFoodStrategy();
            case "InventorPairFoodBonus"  -> new InventorPairFoodBonusStrategy();
            case "ShamanDoubleWin"        -> new ShamanDoubleWinStrategy();
            case "HunterBonus"            -> new HunterBonusStrategy();
            case "DoubleBuilder"          -> new DoubleBuilderStrategy();
            case "CaveArtFoodPerArtist"   -> new CaveArtFoodPerArtistStrategy();
            case "SixTimesSix"            -> new SixTimesSixStrategy();
            case "ShamanStars"            -> new ShamanStarsStrategy();
            case "PPperArtist", "PPperInventor",
                 "PPPerGatherer", "PPPerShaman",
                 "PPPerHunter",  "PPPerBuilder"  -> new PPPerTypeStrategy(targetType);
            case "AdditionalCard"         -> new AdditionalCardStrategy();
            case "FlatPPBonus"            -> new FlatPPBonusStrategy();
            default -> throw new IllegalArgumentException(
                    "Unknown building strategy: " + name);
        };
    }

}
 */
