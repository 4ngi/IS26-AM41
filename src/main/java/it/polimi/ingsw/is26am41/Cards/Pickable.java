package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public interface Pickable {

    boolean addToTribe(PlayerInterface playerInterface);
    void removeFromRow(CardRowInterface cardRowInterface);

}
