package it.polimi.ingsw.is26am41.Model;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEndedEvent;

public interface EndOfGameObserver {
    void onEndOfGame(int gameID);
}
