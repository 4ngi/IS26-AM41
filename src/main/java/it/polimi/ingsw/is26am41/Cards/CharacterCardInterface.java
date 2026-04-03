package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public interface CharacterCardInterface extends Pickable {
    @Override
    boolean addToTribe(PlayerInterface playerInterface);

    void addToRow(CardRowInterface cardRowInterface);

    @Override
    void removeFromRow(CardRowInterface cardRowInterface);
}
