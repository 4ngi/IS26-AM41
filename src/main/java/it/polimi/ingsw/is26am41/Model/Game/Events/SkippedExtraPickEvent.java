package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;


/**
 * Represents a player choosing to skip an available extra card pick.
 *
 * @param nickname the nickname of the player who skipped the extra pick
 */
public record SkippedExtraPickEvent(String nickname) implements GameEventInterface {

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
