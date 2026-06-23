package it.polimi.ingsw.is26am41.Model.Game.Events;


import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;


/**
 * Represents a change of turn and the action required from the next player.
 *
 * @param nextPlayerNickname the nickname of the player whose turn begins
 * @param requiredAction the action required from the next player
 * @param isFirst whether this is the first turn of the game
 */
public record TurnChangedEvent(
        String nextPlayerNickname,
        String requiredAction,
        boolean isFirst
) implements GameEventInterface {

    /**
     * Creates a turn change event that is not the first turn of the game.
     *
     * @param nextPlayerNickname the nickname of the player whose turn begins
     * @param requiredAction the action required from the player
     */
    public TurnChangedEvent(String nextPlayerNickname, String requiredAction) {
        this(nextPlayerNickname, requiredAction, false);
    }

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