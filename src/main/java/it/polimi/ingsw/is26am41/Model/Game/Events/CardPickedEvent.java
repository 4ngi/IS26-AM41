package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.CardAcquiredDTO;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;

public record CardPickedEvent(
        String playerNickname,
        CardAcquiredDTO cardsAcquired,
        int food,
        int pp,
        int upRemainingPicks,
        int downRemainingPicks,
        boolean fromUpperRow
) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}
