package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class Hunter extends Character {
    private final boolean hasHam;

    public Hunter(int id, Era era, boolean hasHam, int minPlayers) {
        super(id, era, minPlayers);
        this.hasHam = hasHam;
    }

    public boolean hasHam() {
        return hasHam;
    }

    @Override
    public boolean addToTribe(PlayerInterface playerInterface) {
        MyTribeInterface tribe = playerInterface.getTribe();

        tribe.incrementTotCount();
        tribe.incrementHunterCount();

        if (hasHam) {
            playerInterface.addFood(tribe.getHunterCount());
        }

        return true;
    }
}
