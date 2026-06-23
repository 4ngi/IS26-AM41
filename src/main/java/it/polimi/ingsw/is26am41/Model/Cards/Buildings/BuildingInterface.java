package it.polimi.ingsw.is26am41.Model.Cards.Buildings;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**
 * Defines the operations and lifecycle hooks available to building cards.
 */
public interface BuildingInterface extends Pickable {

    /**
     * Returns the food cost required to acquire this building.
     *
     * @return the food cost
     */
    int getFoodCost();
    /**
     * Returns the prestige points associated with this building.
     *
     * @return the prestige points
     */
    int getPP();
    /**
     * Returns the era of this building.
     *
     * @return the building era
     */
    Era getEra();

    /**
     * Adds this building to the specified player's tribe.
     *
     * @param p the player acquiring the building
     * @throws PickCardException if the building cannot be acquired
     */
    @Override
    void addToTribe(PlayerInterface p) throws PickCardException;
    /**
     * Removes this building from the specified card row.
     *
     * @param cardRow the row containing this building
     */
    @Override
    void removeFromRow(CardRowInterface cardRow);

    /**
     * Applies the effect triggered when this building is added to a tribe.
     *
     * @param player the player owning the building
     */
    default void onAdditionToTribe (PlayerInterface player) {

    }

    /**
     * Applies the effect triggered when a card is added to the owner's tribe.
     *
     * @param player the player owning the building
     */
    default void onCardAdded(PlayerInterface player) {

    }

    /**
     * Applies the effect triggered at the end of a round.
     *
     * @param player the player owning the building
     */
    default void onEndRound(PlayerInterface player) {

    }

    /**
     * Applies the effect triggered at the end of the game.
     *
     * @param player the player owning the building
     */
    default void onEndGame(PlayerInterface player) {

    }

    /**
     * Applies the effect triggered during a hunt event.
     *
     * @param player the player owning the building
     */
    default void onHunt(PlayerInterface player) {

    }

    /**
     * Applies the effect triggered during a cave painting event.
     *
     * @param player the player owning the building
     */
    default void onCavePainting(PlayerInterface player) {

    }

    /**
     * Applies the effect triggered during a sustenance event.
     *
     * @param player the player owning the building
     */
    default void onSustenance(PlayerInterface player) {

    }

    /**
     * Returns the identifier of this building.
     *
     * @return the building identifier
     */
    int getId();
}
