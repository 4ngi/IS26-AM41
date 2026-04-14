package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class Shaman extends Character {

    private final int stars;

    public Shaman(int id,
                  Era era,
                  int stars,
                  int minPlayers) {

        super(id, era, minPlayers);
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
        tribe.incrementShamanCount();

        return true;
    }
}
