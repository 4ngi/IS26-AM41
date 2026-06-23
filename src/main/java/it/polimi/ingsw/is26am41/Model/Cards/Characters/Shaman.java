package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;


/**
 * Represents a shaman character card.
 */
public class Shaman extends Character {

    private final int stars;

    /**
     * Creates a shaman character card.
     *
     * @param id the identifier of the character card
     * @param era the era of the character card
     * @param stars the number of stars provided by the shaman
     * @param minPlayers the minimum number of players required for this card
     */
    public Shaman(int id,
                  Era era,
                  int stars,
                  int minPlayers) {

        super(id, era, minPlayers);
        this.stars = stars;
    }

    /**
     * Returns the number of stars provided by this shaman.
     *
     * @return the number of stars
     */
    public int getStars() {
        return stars;
    }

    /**
     * Adds this shaman to the player's tribe and applies its star bonus.
     *
     * @param playerInterface the player receiving the shaman
     */
    @Override
    public void addToTribe(PlayerInterface playerInterface) {
        MyTribeInterface tribe = playerInterface.getTribe();

        tribe.incrementTotCount();
        tribe.addShamanStars(stars);
        tribe.incrementShamanCount();
    }
}
