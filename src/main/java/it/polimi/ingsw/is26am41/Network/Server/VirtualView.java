package it.polimi.ingsw.is26am41.Network.Server;

import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualView extends Remote {
    void reportError(GameException e) throws RemoteException;

    void showUpdate(GameCreatedEvent e) throws RemoteException;
    void showUpdate(CardPickedEvent event) throws RemoteException;
    void showUpdate(FoodBonusPickedEvent event) throws RemoteException;
    void showUpdate(GameStartedEvent event) throws RemoteException;
    void showUpdate(PlayerJoinedEvent event) throws RemoteException;
    void showUpdate(GameEndedEvent event) throws RemoteException;
    void showUpdate(TotemPlacedEvent event) throws RemoteException;
    void showUpdate(TurnChangedEvent event) throws RemoteException;
    void showUpdate(EndOfTurnEvent event) throws RemoteException;
    void showUpdate(RowsUpdatedEvent rowsUpdatedEvent)throws RemoteException;
    void showUpdate(SkippedExtraPickEvent skippedExtraPickEvent) throws RemoteException;
    void showUpdate(GameListEvent gameListEvent) throws RemoteException;

    // events
    void showUpdate(HuntResolvedEvent e) throws RemoteException;
    void showUpdate(SustenanceResolvedEvent e) throws RemoteException;
    void showUpdate(CavePaintingResolvedEvent e) throws RemoteException;
    void showUpdate(ShamanicRitualResolvedEvent e) throws RemoteException;

    void setToken(String token) throws RemoteException;

    void ping() throws RemoteException;

    void showUpdate(PlayerQuitEvent playerQuitEvent) throws RemoteException;

    void showUpdate(LeaderboardEvent leaderboardEvent) throws RemoteException;
}
