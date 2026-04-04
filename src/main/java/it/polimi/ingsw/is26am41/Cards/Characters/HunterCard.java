package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class HunterCard extends CharacterCard{
    private final boolean hasHam;

    public HunterCard(int id, Era era, boolean hasHam, int minPlayers) {
        super(CharacterType.HUNTER, id, era, minPlayers);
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

    @Override
    public int getCountFromTribe(MyTribeInterface tribe) {
        return tribe.getHunterCount();
    }
}
