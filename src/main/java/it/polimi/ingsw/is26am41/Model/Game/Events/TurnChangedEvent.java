package it.polimi.ingsw.is26am41.Model.Game.Events;


import it.polimi.ingsw.is26am41.Network.VirtualView;

import java.rmi.RemoteException;

public record TurnChangedEvent(
        String nextPlayerNickname
) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}