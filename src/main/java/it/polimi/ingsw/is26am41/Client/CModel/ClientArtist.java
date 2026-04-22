package it.polimi.ingsw.is26am41.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

public class ClientArtist extends ClientCardRow.ClientCharacter {
    public ClientArtist(int id, Era era) {
        super(id, era);
    }

    @Override
    public void addToTribe(ClientPlayer p) {
        ClientPlayer.ClientTribe tribe = p.getTribe();

        tribe.incrementTotCount();
        tribe.incrementArtistCount();
    }
}
