package it.polimi.ingsw.is26am41;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;

public interface VirtualView {

    void showUpdate(GameEventInterface event) throws Exception;
}
