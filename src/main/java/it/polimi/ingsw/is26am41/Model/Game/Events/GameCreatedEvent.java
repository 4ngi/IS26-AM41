package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;

public record GameCreatedEvent(int gameId, String nicknameFirst, Totem totemFirst, int numPlayers) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}