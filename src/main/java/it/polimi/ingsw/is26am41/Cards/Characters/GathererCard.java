package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class GathererCard extends CharacterCard {

    public GathererCard(CharacterType characterType, int id, Era era, int minPlayers) {
        super(characterType, id, era, minPlayers);
    }

    @Override
    public boolean addToTribe(PlayerInterface playerInterface) {
        MyTribeInterface tribe = playerInterface.getTribe();

        tribe.incrementTotCount();
        tribe.incrementGathererCount();
        //TODO c'è altro ?????

        return true;
    }
    @Override
    public int getCountFromTribe(MyTribeInterface tribe) {
        return tribe.getGathererCount();
    }
}
