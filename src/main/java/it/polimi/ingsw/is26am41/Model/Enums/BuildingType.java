package it.polimi.ingsw.is26am41.Model.Enums;

public enum BuildingType {
    FoodBonusPerCharacterSet("food bonus x set"),
    ShamanicRitualLossProtection("ritual immunity"),
    TurnOrderTileFoodBonus("+food turn order"),
    FoodBonusPerInventorPair("food x inv pair"),
    ShamanicRitualDoubleWin("ritual x2 win"),
    HuntFoodAndPrestigeBonus("hunt bonus"),
    DoubleBuildersPrestige("builders x2 pp"),
    CavePaintingFoodBonus("cave food bonus"),
    PrestigeBonusPerCharacterSet("pp bonus x set"),
    ShamanicRitualStarBonus("ritual +stars"),
    ExtraPick("extra pick"),
    PrestigeBonus("25 PP"),
    SustenanceDiscountPerCharacter("sust. discount"),
    PrestigeBonusPerCharacter("pp x character");

    private final String description;
    BuildingType(String description) { this.description = description; }
    public String getDescription() { return description; }
}