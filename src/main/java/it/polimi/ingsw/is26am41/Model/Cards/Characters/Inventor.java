package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class Inventor extends Character {

    private final InventorIconType iconType;

    public Inventor(int id,
                    Era era,
                    InventorIconType iconType,
                    int minPlayers) {

        super(id, era, minPlayers);
        this.iconType = iconType;
    }

    @Override
    public boolean addToTribe(PlayerInterface playerInterface) {
        MyTribeInterface tribe = playerInterface.getTribe();

        tribe.incrementTotCount();
        tribe.addInventorIcon(iconType);

        return true;
    }
}
