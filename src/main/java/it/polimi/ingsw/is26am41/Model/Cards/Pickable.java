package it.polimi.ingsw.is26am41.Model.Cards;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public interface Pickable {

    void addToTribe(PlayerInterface playerInterface) throws PickCardException;
    void removeFromRow(CardRowInterface cardRowInterface);

    int getId();
}
