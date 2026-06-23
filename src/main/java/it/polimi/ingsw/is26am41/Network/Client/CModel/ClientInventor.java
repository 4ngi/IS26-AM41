package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;


/**
 * Client-side representation of the Inventor character.
 */
public class ClientInventor extends ClientCardRow.ClientCharacter {
    private final int iconType;

    /**
     * Creates an Inventor character card.
     *
     * @param id unique identifier of the character
     * @param era era associated with the character
     * @param characterType type of the character
     * @param iconType identifier of the inventor icon provided by the character
     */
    public ClientInventor(int id,
                    Era era, String characterType,
                    int iconType) {

        super(id, era, characterType);
        this.iconType = iconType;
    }

    /**
     * Adds this Inventor to the player's tribe and grants its inventor icon.
     *
     * @param p player whose tribe receives the Inventor
     */
    @Override
    public void addToTribe(ClientPlayer p) {
        ClientPlayer.ClientTribe tribe = p.getTribe();

        tribe.incrementTotCount();
        tribe.addInventorIcon(iconType);
    }

    // added details shown in Cli
    /**
     * Returns the client-visible inventor icon details.
     *
     * @return the symbol of the inventor icon
     */
    @Override
    public String getCliDetails() { return "icon: " + InventorIconType.fromId(iconType).getSymbol(); }
}
