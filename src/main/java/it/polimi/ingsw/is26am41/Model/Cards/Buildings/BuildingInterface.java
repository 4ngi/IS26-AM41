package it.polimi.ingsw.is26am41.Model.Cards.Buildings;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public interface BuildingInterface extends Pickable {

    int getFoodCost();
    int getPP();
    Era getEra();

    @Override
    void addToTribe(PlayerInterface p) throws PickCardException;
    @Override
    void removeFromRow(CardRowInterface cardRow);

    default void onAdditionToTribe (PlayerInterface player) {

    }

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

    default void onSustenance(PlayerInterface player) {

    }

    int getId();
}
