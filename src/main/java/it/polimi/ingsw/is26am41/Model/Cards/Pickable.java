package it.polimi.ingsw.is26am41.Model.Cards;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public interface Pickable {

    boolean addToTribe(PlayerInterface playerInterface);
    void removeFromRow(CardRowInterface cardRowInterface);

}
