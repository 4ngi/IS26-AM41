package it.polimi.ingsw.is26am41.Model.Player;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;

/**
 * Represents a player participating in a game, including resources, totem, and tribe.
 */
public class Player implements PlayerInterface {

    private final String nickname;
    private final Totem totem;
    private int food;
    private int PP;
    private final MyTribeInterface tribe;

    /**
     * Creates a player with the specified nickname and totem.
     *
     * @param nickname the player's nickname
     * @param totem the player's selected totem
     */
    public Player(String nickname, Totem totem) {
        this.nickname = nickname;
        this.totem    = totem;
        this.food     = 0;
        this.PP       = 0;
        this.tribe    = new MyTribe();
    }

    @Override
    /**
     * Returns the player's nickname.
     *
     * @return the player's nickname
     */
    public String getNickname() {
        return nickname;
    }

    @Override
    /**
     * Returns the player's selected totem.
     *
     * @return the player's totem
     */
    public Totem getTotem() {
        return totem;
    }

    @Override
    /**
     * Adjusts the player's food amount without allowing it to become negative.
     *
     * @param amount the food variation to apply
     */
    public void addFood(int amount) {
        this.food = Math.max(0, this.food + amount);
    }

    @Override
    /**
     * Adjusts the player's population points.
     *
     * @param amount the population points variation to apply
     */
    public void addPP(int amount) {
        this.PP += amount;
    }

    @Override
    /**
     * Checks whether the player has enough food to pay a cost.
     *
     * @param cost the food cost to evaluate
     * @return {@code true} when the player can afford the cost
     */
    public boolean canAfford(int cost) {
        return this.food >= cost;
    }

    @Override
    /**
     * Returns the player's current food amount.
     *
     * @return the food amount
     */
    public int getFood() {
        return food;
    }

    @Override
    /**
     * Returns the player's current population points.
     *
     * @return the population points
     */
    public int getPP() {
        return PP;
    }

    @Override
    /**
     * Returns the tribe owned by the player.
     *
     * @return the player's tribe
     */
    public MyTribeInterface getTribe() {
        return tribe;
    }
}