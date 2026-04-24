package it.polimi.ingsw.is26am41.Network;

import it.polimi.ingsw.is26am41.Model.Exceptions.CreateGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;

import java.rmi.RemoteException;

public interface VirtualView {
    void showUpdate(GameEventInterface event) throws RemoteException; //da eliminare

    void reportError(GameException e) throws RemoteException;
//    void showUpdate(CardPickedEvent event) throws RemoteException;
//    void showUpdate(FoodBonusPickedEvent event) throws RemoteException;
//    void showUpdate(GameEndedEvent event) throws RemoteException;
//    void showUpdate(GameStartedEvent event) throws RemoteException;
//    void showUpdate(PlayerJoinedEvent event) throws RemoteException;
//    void showUpdate(ScoreUpdatedEvent event) throws RemoteException;
//    void showUpdate(TotemPlacedEvent event) throws RemoteException;
//    void showUpdate(TurnChangedEvent event) throws RemoteException;
}
