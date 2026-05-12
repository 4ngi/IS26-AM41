package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;

public class ClientBuilder extends ClientCardRow.ClientCharacter {
    private final int discount;
    private final int endGamePP;

    public ClientBuilder(int id, Era era,String characterType, int discount, int endGamePP) {
        super(id, era, characterType);
        this.discount = discount;
        this.endGamePP = endGamePP;
    }

    public int getDiscount() {
        return discount;
    }

    public int getEndGamePP() {
        return endGamePP;
    }

    @Override
    public void addToTribe(ClientPlayer p) {
        ClientPlayer.ClientTribe tribe = p.getTribe();

        tribe.incrementTotCount();
        tribe.addBuildersDiscount(discount);
        tribe.addBuildersPP(endGamePP);
        tribe.incrementBuilderCount();
    }

    // added details shown in Cli
    @Override
    public String getCliDetails() {
        return "disc:"+ discount + "\n endGamePP:" + endGamePP;
    }
}
