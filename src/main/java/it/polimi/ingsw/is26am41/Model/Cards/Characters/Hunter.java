package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;


/**
 * Represents a hunter character card.
 */
public class Hunter extends Character {
    private final boolean hasHam;

    /**
     * Creates a hunter character card.
     *
     * @param id the identifier of the character card
     * @param era the era of the character card
     * @param hasHam whether the hunter provides food when added to a tribe
     * @param minPlayers the minimum number of players required for this card
     */
    public Hunter(int id, Era era, boolean hasHam, int minPlayers) {
        super(id, era, minPlayers);
        this.hasHam = hasHam;
    }

    /**
     * Indicates whether this hunter provides food when added to a tribe.
     *
     * @return {@code true} if this hunter has the food bonus
     */
    public boolean hasHam() {
        return hasHam;
    }

    /**
     * Adds this hunter to the player's tribe and applies its food bonus when present.
     *
     * @param playerInterface the player receiving the hunter
     */
    @Override
    public void addToTribe(PlayerInterface playerInterface) {
        MyTribeInterface tribe = playerInterface.getTribe();

        tribe.incrementTotCount();
        tribe.incrementHunterCount();

        if (hasHam) {
            playerInterface.addFood(tribe.getHunterCount());
        }
    }
}
