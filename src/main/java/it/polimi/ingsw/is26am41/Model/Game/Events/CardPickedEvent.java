package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.CardAcquiredDTO;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;


/**
 * Represents the result of a player acquiring a card from a card row.
 *
 * @param playerNickname the nickname of the player who acquired the card
 * @param cardsAcquired the card acquisition details
 * @param food the player's food total after the acquisition
 * @param pp the player's prestige point total after the acquisition
 * @param upRemainingPicks the remaining picks available from the upper row
 * @param downRemainingPicks the remaining picks available from the lower row
 * @param fromUpperRow whether the acquired card came from the upper row
 */
public record CardPickedEvent(
        String playerNickname,
        CardAcquiredDTO cardsAcquired,
        int food,
        int pp,
        int upRemainingPicks,
        int downRemainingPicks,
        boolean fromUpperRow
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
