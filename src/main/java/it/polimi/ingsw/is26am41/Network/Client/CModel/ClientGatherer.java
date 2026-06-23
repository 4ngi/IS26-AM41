package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;


/**
 * Client-side representation of the Gatherer character.
 */
public class ClientGatherer extends ClientCardRow.ClientCharacter {
    /**
     * Creates a Gatherer character card.
     *
     * @param id unique identifier of the character
     * @param era era associated with the character
     * @param characterType type of the character
     */
    public ClientGatherer(int id, Era era, String characterType) {
        super(id, era,characterType);
    }

    /**
     * Adds this Gatherer to the player's tribe and updates the related counters.
     *
     * @param p player whose tribe receives the Gatherer
     */
    @Override
    public void addToTribe(ClientPlayer p) {
        ClientPlayer.ClientTribe tribe = p.getTribe();

        tribe.incrementTotCount();
        tribe.incrementGathererCount();
    }

    // added details shown in Cli
    /**
     * Returns the additional client-visible details of this character.
     *
     * @return an empty string because the Gatherer has no additional details
     */
    @Override public String getCliDetails() { return ""; }
}