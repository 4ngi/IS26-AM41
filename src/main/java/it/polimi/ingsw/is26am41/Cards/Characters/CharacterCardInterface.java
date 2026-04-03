package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public interface CharacterCardInterface extends Pickable, TribeCardInterface{

    //pickable
    @Override
    boolean addToTribe(PlayerInterface playerInterface);
    @Override
    void removeFromRow(CardRowInterface cardRowInterface);

    //tribe card
    @Override
    void addToRow(CardRowInterface cardRowInterface);

}
