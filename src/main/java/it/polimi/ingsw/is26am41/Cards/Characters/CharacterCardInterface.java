package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.Pickable;
import it.polimi.ingsw.is26am41.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public interface CharacterCardInterface extends Pickable, TribeCardInterface {

    //pickable
    @Override
    boolean addToTribe(PlayerInterface playerInterface);
    @Override
    void removeFromRow(CardRowInterface cardRowInterface);

    //tribe card
    @Override
    void addToRow(CardRowInterface cardRowInterface);

    int getCountFromTribe(MyTribeInterface tribe);
}
