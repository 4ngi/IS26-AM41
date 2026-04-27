package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Server.VirtualView;

import java.rmi.RemoteException;

public record GameCreatedEvent(int gameId, String nicknameFirst, it.polimi.ingsw.is26am41.Model.Enums.Totem totemFirst) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}