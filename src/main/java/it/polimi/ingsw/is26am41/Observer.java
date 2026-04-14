package it.polimi.ingsw.is26am41;

import it.polimi.ingsw.is26am41.Model.Game.GameViewInterface;

public interface Observer {
    void update(GameViewInterface gameView);
}
