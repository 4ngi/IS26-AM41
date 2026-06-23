package it.polimi.ingsw.is26am41.Model.Game.Events;

import it.polimi.ingsw.is26am41.Database.LeaderboardEntry;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;
import java.util.List;

/**
 * Event containing the complete leaderboard for a specific player count.
 *
 * @param numPlayers number of players in the games shown
 * @param entries ordered leaderboard entries
 */
public record LeaderboardEvent(
        int numPlayers,
        List<LeaderboardEntry> entries
) implements GameEventInterface {

    /**
     * Sends this leaderboard update to the specified virtual view.
     *
     * @param view the virtual view receiving the update
     * @throws RemoteException if the remote update cannot be delivered
     */
    @Override
    public void accept(VirtualView view) throws RemoteException {
        view.showUpdate(this);
    }
}