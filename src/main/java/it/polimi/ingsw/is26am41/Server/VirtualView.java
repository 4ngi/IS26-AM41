package it.polimi.ingsw.is26am41.Server;

import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualView extends Remote {
    void reportError(GameException e) throws RemoteException;

    void showUpdate(GameCreatedEvent e) throws RemoteException;
    void showUpdate(CardPickedEvent event) throws RemoteException;
    void showUpdate(FoodBonusPickedEvent event) throws RemoteException;
    //void onUpdate(GameEndedEvent event) throws RemoteException;
    void showUpdate(GameStartedEvent event) throws RemoteException;
    void showUpdate(PlayerJoinedEvent event) throws RemoteException;
    void showUpdate(ScoreUpdatedEvent event) throws RemoteException;
    void showUpdate(TotemPlacedEvent event) throws RemoteException;
    void showUpdate(TurnChangedEvent event) throws RemoteException;
    void showUpdate(EndOfTurnEvent event) throws RemoteException;
    void showUpdate(RowsUpdatedEvent rowsUpdatedEvent)throws RemoteException;

}
