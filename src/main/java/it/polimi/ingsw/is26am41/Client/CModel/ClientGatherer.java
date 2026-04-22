package it.polimi.ingsw.is26am41.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

public class ClientGatherer extends ClientCardRow.ClientCharacter {
    public ClientGatherer(int id, Era era) {
        super(id, era);
    }

    @Override
    public void addToTribe(ClientPlayer p) {
        ClientPlayer.ClientTribe tribe = p.getTribe();

        tribe.incrementTotCount();
        tribe.incrementGathererCount();
    }
}