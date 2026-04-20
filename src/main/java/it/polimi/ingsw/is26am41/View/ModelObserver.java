package it.polimi.ingsw.is26am41.View;

import it.polimi.ingsw.is26am41.Model.Game.GameViewInterface;

public interface ModelObserver {
    void update(GameViewInterface gameView);
}
