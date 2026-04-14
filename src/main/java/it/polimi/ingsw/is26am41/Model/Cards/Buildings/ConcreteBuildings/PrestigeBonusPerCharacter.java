package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.Building;
import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class PrestigeBonusPerCharacter extends Building {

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
