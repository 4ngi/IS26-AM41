package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;

public class ClientInventor extends ClientCardRow.ClientCharacter {
    private final int iconType;

    public ClientInventor(int id,
                    Era era, String characterType,
                    int iconType) {

        super(id, era, characterType);
        this.iconType = iconType;
    }

    @Override
    public void addToTribe(ClientPlayer p) {
        ClientPlayer.ClientTribe tribe = p.getTribe();

        tribe.incrementTotCount();
        tribe.addInventorIcon(iconType);
    }

    // added details shown in Cli
    @Override public String getCliDetails() { return "icon: " + InventorIconType.fromId(iconType).getSymbol(); }
}
