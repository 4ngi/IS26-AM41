package it.polimi.ingsw.is26am41.Model.Game.Events;


import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;

public record TurnChangedEvent(
        String nextPlayerNickname,
        String requiredAction,
        boolean isFirst
) implements GameEventInterface {

    // costruttore convenienza con isFirst=false
    public TurnChangedEvent(String nextPlayerNickname, String requiredAction) {
        this(nextPlayerNickname, requiredAction, false);
    }

    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}