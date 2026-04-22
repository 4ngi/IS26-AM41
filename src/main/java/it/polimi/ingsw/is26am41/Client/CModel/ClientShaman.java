package it.polimi.ingsw.is26am41.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

public class ClientShaman extends ClientCardRow.ClientCharacter {
    private final int stars;

    public ClientShaman(int id,
                  Era era,
                  int stars) {

        super(id, era);
        this.stars = stars;
    }

    public int getStars() {
        return stars;
    }

    @Override
    public void addToTribe(ClientPlayer p) {
        ClientPlayer.ClientTribe tribe = p.getTribe();

        tribe.incrementTotCount();
        tribe.addShamanStars(stars);
        tribe.incrementShamanCount();
    }
}
