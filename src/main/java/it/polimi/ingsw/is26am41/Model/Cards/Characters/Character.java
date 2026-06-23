package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCard;
import it.polimi.ingsw.is26am41.Model.Enums.Era;


/**
 * Base implementation for character cards.
 */
public abstract class Character extends TribeCard implements CharacterInterface {

    public int minPlayers;

    /**
     * Creates a character card with its identifier, era, and player requirement.
     *
     * @param id the identifier of the character card
     * @param era the era of the character card
     * @param minPlayers the minimum number of players required for this card
     */
    public Character(int id,
                     Era era,
                     int minPlayers) {
        super(id, era);
        this.minPlayers = minPlayers;
    }

    /**
     * Adds this character to the specified card row.
     *
     * @param cardRowInterface the row receiving this character
     */
    @Override
    public void addToRow(CardRowInterface cardRowInterface) {cardRowInterface.addCharacterCard(this);
    }

    /**
     * Returns the minimum number of players required for this character.
     *
     * @return the minimum supported player count
     */
    @Override
    public int getMinPlayers() {
        return minPlayers;
    }

    /**
     * Removes this character from the specified card row.
     *
     * @param cardRowInterface the row containing this character
     */
    @Override
    public void removeFromRow(CardRowInterface cardRowInterface) {cardRowInterface.removeCharacterCard(this);
    }


}
