package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;


/**
 * Represents the creation of a new game.
 *
 * @param gameId the identifier assigned to the new game
 * @param nicknameFirst the nickname of the first player
 * @param totemFirst the totem selected by the first player
 * @param numPlayers the maximum number of players in the game
 */
public record GameCreatedEvent(int gameId, String nicknameFirst, Totem totemFirst, int numPlayers) implements GameEventInterface {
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