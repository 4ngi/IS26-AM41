package it.polimi.ingsw.is26am41.Model.Enums;

public enum BuildingType {
    FoodBonusPerCharacterSet("FBxS","food bonus x set", "Gain 5 extra food for each complete set of characters in your tribe since building acquisition."),
    ShamanicRitualLossProtection("SR_LP","ritual immunity", "Your tribe is protected from prestige losses during shamanic rituals."),
    TurnOrderTileFoodBonus("TO_FB","food turn order", "Gain 1 bonus food you are in first position on the turn order tile."),
    FoodBonusPerInventorPair("FIxIP","food x inv pair", "Gain 3 extra food for every pair of inventors in your tribe since building acquisition."),
    ShamanicRitualDoubleWin("SR_DW", "ritual x2 win", "Double the prestige points won during shamanic rituals, unless there's a tie."),
    HuntFoodAndPrestigeBonus("H_FP","hunt bonus", "Gain additional 1 food and 1 prestige points from hunt events."),
    DoubleBuildersPrestige("DBP","builders x2 pp", "Your builders are worth double prestige points at the end of the game."),
    CavePaintingFoodBonus("CP_FB","cave food bonus", "Gain 1 bonus food for artist whenever a cave painting event is resolved."),
    PrestigeBonusPerCharacterSet("PBxS","pp bonus x set", "Gain 6 extra prestige points for each complete set of characters since building acquisition."),
    ShamanicRitualStarBonus("SR_SB","ritual +stars", "Gain 3 additional shaman stars during shamanic rituals."),
    ExtraPick("XPK","extra pick", "Allows you to pick an additional card from the upper row before the end your turn."),
    PrestigeBonus("P25","25 PP", "Grants a bonus of 25 additional prestige points at the end of the game."),
    SustenanceDiscountPerCharacter("SDxC","sust. discount", "Reduces the food cost of sustenance for each character card of the indicated type in your tribe."),
    PrestigeBonusPerCharacter("PBxC","pp x character", "Gain prestige points at the end of the game for every character card of the indicated type in your tribe.");

    private final String acronym;
    private final String description;
    private final String longDescription;

    BuildingType(String acronym, String description, String longDescription) {
        this.acronym = acronym;
        this.description = description;
        this.longDescription = longDescription;
    }

    public String getAcronym() { return acronym; }
    public String getDescription() { return description; }
    public String getLongDescription() { return longDescription; }
}