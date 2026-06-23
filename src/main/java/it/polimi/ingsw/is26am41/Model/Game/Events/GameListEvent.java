package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Network.Client.CModel.GameInfo;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;
import java.util.ArrayList;


/**
 * Represents the list of games available to a client.
 *
 * @param games the available game information
 * @param silent whether the update should be displayed silently
 */
public record GameListEvent(ArrayList<GameInfo> games, boolean silent) implements GameEventInterface {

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
