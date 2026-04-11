package it.polimi.ingsw.is26am41.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCard;
import it.polimi.ingsw.is26am41.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class SustenanceDiscountPerCharacter extends BuildingCard {

    private final CharacterType character;
    private int prevCount = 0;

    public SustenanceDiscountPerCharacter(Era era, int id, int foodCost, int pointsPP, CharacterType character) {
        super(era, id, foodCost, pointsPP);
        this.character = character;
    }

    @Override
    public void onSustenance(PlayerInterface player) {
        int currCount = player.getTribe().getCountByType(character);
        int toAdd = currCount - prevCount;
        if (toAdd > 0) {
            player.getBContext().addSusDiscount(toAdd);
            prevCount = currCount;
        }
    }
}
