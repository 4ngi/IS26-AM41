package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.Pickable;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public interface CharacterCardInterface extends Pickable {
    @Override
    boolean addToTribe(PlayerInterface playerInterface);

    @Override
    void removeFromRow(CardRowInterface cardRowInterface);
}
