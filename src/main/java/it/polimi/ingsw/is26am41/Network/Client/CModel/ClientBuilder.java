package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

/**
 * Represents a builder character in the client-side game model.
 */
public class ClientBuilder extends ClientCardRow.ClientCharacter {
    private final int discount;
    private final int endGamePP;

    /**
     * Creates a client-side builder character.
     *
     * @param id the card identifier
     * @param era the era of the card
     * @param characterType the character type label
     * @param discount the building discount granted by the builder
     * @param endGamePP the population points granted at the end of the game
     */
    public ClientBuilder(int id, Era era,String characterType, int discount, int endGamePP) {
        super(id, era, characterType);
        this.discount = discount;
        this.endGamePP = endGamePP;
    }

    /**
     * Returns the building discount granted by this builder.
     *
     * @return the building discount
     */
    public int getDiscount() {
        return discount;
    }

    /**
     * Returns the population points granted by this builder at the end of the game.
     *
     * @return the end-game population points
     */
    public int getEndGamePP() {
        return endGamePP;
    }

    /**
     * Applies this builder's effects to the specified player's tribe.
     *
     * @param p the player receiving the builder
     */
    @Override
    public void addToTribe(ClientPlayer p) {
        ClientPlayer.ClientTribe tribe = p.getTribe();

        tribe.incrementTotCount();
        tribe.addBuildersDiscount(discount);
        tribe.addBuildersPP(endGamePP);
        tribe.incrementBuilderCount();
    }

    // added details shown in Cli
    /**
     * Returns the additional details displayed in the CLI.
     *
     * @return the CLI details for this builder
     */
    @Override
    public String getCliDetails() {
        return "disc:"+ discount + "\n endGamePP:" + endGamePP;
    }
}
