package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**
 * Defines the operations available to character cards.
 */
public interface CharacterInterface extends Pickable, TribeCardInterface {

    /**
     * Adds this character to the specified player's tribe.
     *
     * @param playerInterface the player receiving the character
     */
    @Override
    void addToTribe(PlayerInterface playerInterface);
    /**
     * Removes this character from the specified card row.
     *
     * @param cardRowInterface the row containing this character
     */
    @Override
    void removeFromRow(CardRowInterface cardRowInterface);

    /**
     * Adds this character to the specified card row.
     *
     * @param cardRowInterface the row receiving this character
     */
    @Override
    void addToRow(CardRowInterface cardRowInterface);

    /**
     * Returns the minimum number of players required for this character.
     *
     * @return the minimum supported player count
     */
    int getMinPlayers();
}
