package it.polimi.ingsw.is26am41.Cards.Buildings;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.Pickable;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public interface BuildingCardInterface extends Pickable {

    int getFoodCost();
    int getPP();

    Era getEra();

    @Override
    boolean addToTribe(PlayerInterface p);
    @Override
    void removeFromRow(CardRowInterface cardRow);

    default void onCardAdded(PlayerInterface player) {

    }

    default void onEndRound(PlayerInterface player) {

    }

    default void onEndGame(PlayerInterface player) {

    }

    default void onHunt(PlayerInterface player) {

    }

    default void onCavePainting(PlayerInterface player) {

    }

    default void onShamanicRitual(PlayerInterface player) {

    }

    default void onSustenance(PlayerInterface player) {

    }
}
