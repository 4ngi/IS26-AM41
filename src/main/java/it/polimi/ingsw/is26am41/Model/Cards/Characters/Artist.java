package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;


/**
 * Represents an artist character card.
 */
public class Artist extends Character {

    /**
     * Creates an artist character card.
     *
     * @param id the identifier of the character card
     * @param era the era of the character card
     * @param minPlayers the minimum number of players required for this card
     */
    public Artist(int id, Era era, int minPlayers) {
        super(id, era, minPlayers);
    }


    /**
     * Adds this artist to the player's tribe and updates the related counters.
     *
     * @param playerInterface the player receiving the artist
     */
    @Override
    public void addToTribe(PlayerInterface playerInterface) {
        MyTribeInterface tribe = playerInterface.getTribe();

        tribe.incrementTotCount();
        tribe.incrementArtistCount();
    }
}
