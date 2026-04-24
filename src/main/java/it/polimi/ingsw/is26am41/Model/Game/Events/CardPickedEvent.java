package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.CardAcquiredDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotSetDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileFreedDTO;
import it.polimi.ingsw.is26am41.Network.VirtualView;

import java.rmi.RemoteException;
import java.util.List;

public record CardPickedEvent(
        String playerNickname,
        CardAcquiredDTO cardsAcquired,
        int food,
        int pp,
        int remainingPicks
) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}
