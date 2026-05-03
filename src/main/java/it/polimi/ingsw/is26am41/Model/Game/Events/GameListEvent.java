package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Network.Client.CModel.GameInfo;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;
import java.util.ArrayList;

public record GameListEvent(ArrayList<GameInfo> games, boolean silent) implements GameEventInterface {

    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}
