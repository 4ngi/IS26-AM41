package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class InventorCard extends CharacterCard {

    private final InventorIconType iconType;

    public InventorCard(int id,
                        Era era,
                        InventorIconType iconType,
                        int minPlayers) {

        super(CharacterType.INVENTOR, id, era, minPlayers);
        this.iconType = iconType;
    }

    @Override
    public boolean addToTribe(PlayerInterface playerInterface) {
        MyTribeInterface tribe = playerInterface.getTribe();

        tribe.incrementTotCount();
        tribe.addInventorIcon(iconType);

        return true;
    }

    @Override
    public int getCountFromTribe(MyTribeInterface tribe) {
        return tribe.getInventorCount();
    }

}
