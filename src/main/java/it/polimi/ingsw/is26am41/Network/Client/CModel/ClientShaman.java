package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

public class ClientShaman extends ClientCardRow.ClientCharacter {
    private final int stars;

    public ClientShaman(int id,
                  Era era,
                  String characterType,
                  int stars) {

        super(id, era,characterType);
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

    // added details shown in Cli
    @Override public String getCliDetails() { return "stars: " + stars; }
}
