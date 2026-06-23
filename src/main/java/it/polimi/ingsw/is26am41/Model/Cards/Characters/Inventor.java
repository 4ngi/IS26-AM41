package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;


/**
 * Represents an inventor character card.
 */
public class Inventor extends Character {

    private final InventorIconType iconType;

    /**
     * Creates an inventor character card.
     *
     * @param id the identifier of the character card
     * @param era the era of the character card
     * @param iconType the inventor icon associated with the character
     * @param minPlayers the minimum number of players required for this card
     */
    public Inventor(int id,
                    Era era,
                    InventorIconType iconType,
                    int minPlayers) {

        super(id, era, minPlayers);
        this.iconType = iconType;
    }

    /**
     * Adds this inventor to the player's tribe and applies its inventor icon.
     *
     * @param playerInterface the player receiving the inventor
     */
    @Override
    public void addToTribe(PlayerInterface playerInterface) {
        MyTribeInterface tribe = playerInterface.getTribe();

        tribe.incrementTotCount();
        tribe.addInventorIcon(iconType);
    }
}
