package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;


/**
 * Represents a builder character card.
 */
public class Builder extends Character {
    private final int discount;
    private final int endGamePP;

    /**
     * Creates a builder character card.
     *
     * @param id the identifier of the character card
     * @param era the era of the character card
     * @param discount the food discount provided by the builder
     * @param endGamePP the prestige points provided at the end of the game
     * @param minPlayers the minimum number of players required for this card
     */
    public Builder(int id, Era era, int discount, int endGamePP, int minPlayers) {
        super(id, era, minPlayers);
        this.discount = discount;
        this.endGamePP = endGamePP;
    }

    /**
     * Returns the food discount provided by this builder.
     *
     * @return the food discount
     */
    public int getDiscount() {
        return discount;
    }

    /**
     * Returns the end-game prestige points provided by this builder.
     *
     * @return the end-game prestige points
     */
    public int getEndGamePP() {
        return endGamePP;
    }

    /**
     * Adds this builder to the player's tribe and applies its bonuses.
     *
     * @param playerInterface the player receiving the builder
     */
    @Override
    public void addToTribe(PlayerInterface playerInterface) {
        MyTribeInterface tribe = playerInterface.getTribe();

        tribe.incrementTotCount();
        tribe.addBuildersDiscount(discount);
        tribe.addBuildersPP(endGamePP);
        tribe.incrementBuilderCount();
    }
}
