package it.polimi.ingsw.is26am41.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCard;
import it.polimi.ingsw.is26am41.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class PrestigeBonusPerCharacter extends BuildingCard {

    private final CharacterType character;
    private final int bonusPP;

    public PrestigeBonusPerCharacter(Era era, int id, int foodCost, int PP, CharacterType character, int bonusPP) {
        super(era, id, foodCost, PP);
        this.character = character;
        this.bonusPP = bonusPP;
    }

    @Override
    public void onEndGame(PlayerInterface player) {
        int count = player.getTribe().getCountByType(character);
        if (count > 0) {
            player.addPP(count * bonusPP);
        }
    }
}
