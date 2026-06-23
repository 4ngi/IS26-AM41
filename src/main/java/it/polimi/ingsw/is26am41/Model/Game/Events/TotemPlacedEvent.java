package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotClearedDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileBusyDTO;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.io.Serializable;
import java.rmi.RemoteException;


/**
 * Represents a player placing a totem on an offer tile.
 *
 * @param playerNickname the nickname of the player who placed the totem
 * @param clearedSlot the turn order slot cleared after the placement
 * @param occupiedTile the offer tile occupied by the player
 */
public record TotemPlacedEvent(
        String playerNickname,
        SlotClearedDTO clearedSlot,
        TileBusyDTO occupiedTile
) implements GameEventInterface, Serializable {
    /**
     * Sends this event update to the specified virtual view.
     *
     * @param v the virtual view receiving the update
     * @throws RemoteException if the remote update cannot be delivered
     */
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}
