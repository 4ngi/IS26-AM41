package it.polimi.ingsw.is26am41.Model.Game.Events;


import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record GameEndedEvent(
        int gameId,
        Map<String, Integer> scores,
        Map<String, Integer> food,
        List<String> winners,
        Map<String, Integer> leaderboardPositions
) implements GameEventInterface {
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}