package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public interface BuildingCardInterface extends Pickable {
    int getFoodCost();

    int getPP();

    @Override
    boolean addToTribe(PlayerInterface playerInterface);

    @Override
    void removeFromRow(CardRowInterface cardRowInterface);

    void onCardAdded(Pickable pickable, PlayerInterface player);

    void onEndRound();

    void onEndGame();

    void onEvent();
}
