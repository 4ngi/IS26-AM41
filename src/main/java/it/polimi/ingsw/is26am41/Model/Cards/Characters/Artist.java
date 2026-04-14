package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class Artist extends Character {

    public Artist(int id, Era era, int minPlayers) {
        super(id, era, minPlayers);
    }

    @Override
    public boolean addToTribe(PlayerInterface playerInterface) {
        MyTribeInterface tribe = playerInterface.getTribe();

        tribe.incrementTotCount();
        tribe.incrementArtistCount();
        //TODO c'è altro????

        return true;
    }
}
