package it.polimi.ingsw.is26am41.Model.Board;

import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public interface TurnOrderSlotInterface {
    boolean isBusy();

    PlayerInterface getPlayer();

    int getHam();

    int getPP();

    void setPlayer(PlayerInterface playerInterface);

    void clearOrderSlot();

    int getPosition();

    TurnOrderSlotInterface copy();
}
