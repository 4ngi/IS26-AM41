package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

/**
 * Represents an artist character in the client-side game model.
 */
public class ClientArtist extends ClientCardRow.ClientCharacter {
    /**
     * Creates a client-side artist character.
     *
     * @param id the card identifier
     * @param era the era of the card
     * @param characterType the character type label
     */
    public ClientArtist(int id, Era era, String characterType) {
        super(id, era,  characterType);
    }

    /**
     * Applies this artist's effects to the specified player's tribe.
     *
     * @param p the player receiving the artist
     */
    @Override
    public void addToTribe(ClientPlayer p) {
        ClientPlayer.ClientTribe tribe = p.getTribe();

        tribe.incrementTotCount();
        tribe.incrementArtistCount();
    }

    // added details shown in Cli
    /**
     * Returns the additional details displayed in the CLI.
     *
     * @return the CLI details for this artist
     */
    @Override
    public String getCliDetails() {
        return "";
    }
}
