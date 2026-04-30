package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

public class ClientArtist extends ClientCardRow.ClientCharacter {
    public ClientArtist(int id, Era era, String characterType) {
        super(id, era,  characterType);
    }

    @Override
    public void addToTribe(ClientPlayer p) {
        ClientPlayer.ClientTribe tribe = p.getTribe();

        tribe.incrementTotCount();
        tribe.incrementArtistCount();
    }

    // added details shown in Cli
    @Override
    public String getCliDetails() {
        return "";
    }
}
