package it.polimi.ingsw.is26am41.Model.Player;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;

/**
 * Defines the operations available for a player participating in a game.
 */
public interface PlayerInterface {
    /**
     * Returns the player's nickname.
     *
     * @return the player's nickname
     */
    String getNickname();

    /**
     * Returns the player's selected totem.
     *
     * @return the player's totem
     */
    Totem getTotem();

    /**
     * Adjusts the player's food amount.
     *
     * @param amount the food variation to apply
     */
    void addFood(int amount);

    /**
     * Adjusts the player's population points.
     *
     * @param amount the population points variation to apply
     */
    void addPP(int amount);

    /**
     * Checks whether the player has enough food to pay a cost.
     *
     * @param cost the food cost to evaluate
     * @return {@code true} when the player can afford the cost
     */
    boolean canAfford(int cost);

    /**
     * Returns the player's current food amount.
     *
     * @return the food amount
     */
    int getFood();

    /**
     * Returns the player's current population points.
     *
     * @return the population points
     */
    int getPP();

    /**
     * Returns the tribe owned by the player.
     *
     * @return the player's tribe
     */
    MyTribeInterface getTribe();

}
