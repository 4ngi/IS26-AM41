package it.polimi.ingsw.is26am41.View;

import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;

public interface ModelObserver {
    void onUpdate(String s);
    void onError(GameException e);
}
