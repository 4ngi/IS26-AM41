package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotSetDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileFreedDTO;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;


/**
 * Represents the board updates applied when a player's turn ends.
 *
 * @param slot the turn order slot assigned during the turn transition
 * @param tile the offer tile freed at the end of the turn
 */
public record EndOfTurnEvent (SlotSetDTO slot,
                              TileFreedDTO tile
) implements GameEventInterface {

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
