package it.polimi.ingsw.is26am41.Model.Game.Events;


import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;


/**
 * Represents the final result of a completed game.
 *
 * @param gameId the identifier of the completed game
 * @param scores the final prestige point totals associated with each player
 * @param food the final food totals associated with each player
 * @param winners the nicknames of the winning players
 * @param leaderboardPositions the leaderboard positions assigned to each player
 */
public record GameEndedEvent(
        int gameId,
        Map<String, Integer> scores,
        Map<String, Integer> food,
        List<String> winners,
        Map<String, Integer> leaderboardPositions
) implements GameEventInterface {
    /**
     * Sends this event update to the specified virtual view.
     *
     * @param v the virtual view receiving the update
     * @throws RemoteException if the remote update cannot be delivered
     */
    @Override
    public void accept(VirtualView v) throws RemoteException {
        v.showUpdate(this);
    }
}