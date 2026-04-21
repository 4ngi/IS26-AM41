package it.polimi.ingsw.is26am41.Server.RMI;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.VirtualView;

public interface RmiVirtualView extends VirtualView {
    @Override
    void showUpdate(GameEventInterface event);

}
