package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.RowDTO;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;


/**
 * Represents the updated state of the board rows after a game transition.
 *
 * @param upperRow the updated upper card row
 * @param lowerRow the updated lower card row
 * @param currentEra the current game era
 * @param currentRound the current round number
 * @param nextCardEra the era of the next card to be drawn
 */
public record RowsUpdatedEvent(
        RowDTO upperRow,
        RowDTO lowerRow,
        Era currentEra,
        int currentRound,
        Era nextCardEra) implements GameEventInterface {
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

