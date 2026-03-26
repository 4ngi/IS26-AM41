package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public interface TurnOrderSlotInterface {
    boolean isBusy();

    PlayerInterface getPlayer();

    int getHam();

    int getPP();

    void setPlayer(PlayerInterface playerInterface);

    void clearOrderSlot();
}
