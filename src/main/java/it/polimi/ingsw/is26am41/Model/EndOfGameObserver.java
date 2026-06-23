package it.polimi.ingsw.is26am41.Model;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEndedEvent;

/**
 * Defines a listener notified when a game ends.
 */
public interface EndOfGameObserver {
    /**
     * Handles the notification that a game has ended.
     *
     * @param gameID the identifier of the ended game
     */
    void onEndOfGame(int gameID);
}
