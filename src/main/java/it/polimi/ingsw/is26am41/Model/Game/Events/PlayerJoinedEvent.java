package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;


/**
 * Represents a player joining a game that is waiting to start.
 *
 * @param nickname the nickname of the player who joined
 * @param totem the totem selected by the player
 * @param missingPlayers the number of players still required before the game starts
 */
public record PlayerJoinedEvent(
        String nickname,
        Totem totem,
        int missingPlayers //the number of players missing before game starts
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
