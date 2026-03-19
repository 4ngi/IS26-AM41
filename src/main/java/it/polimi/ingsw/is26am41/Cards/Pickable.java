package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Player.Player;

public interface Pickable {

    public boolean addToTribe(Player player);
    public void removeFromRow(CardRow cardRow);
}
