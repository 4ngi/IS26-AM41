package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public interface Pickable {

    public void addToTribe(PlayerInterface playerInterface);
    public void removeFromRow(CardRowInterface cardRowInterface);
}
