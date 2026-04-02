package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Cards.CharacterType;
import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class ShamanCard extends CharacterCard {

    private final int stars;

    public ShamanCard(int id,
                      Era era,
                      int stars,
                      int minPlayers) {

        super(CharacterType.SHAMAN, id, era, minPlayers);
        this.stars = stars;
    }

    public int getStars() {
        return stars;
    }

    @Override
    public boolean addToTribe(PlayerInterface playerInterface) {
        MyTribeInterface tribe = playerInterface.getTribe();

        tribe.incrementTotCount();
        tribe.addShamanStars(stars);

        return true;
    }
}
