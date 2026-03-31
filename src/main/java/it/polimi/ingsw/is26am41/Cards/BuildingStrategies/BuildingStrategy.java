package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public interface BuildingStrategy {
    default void onBuildingAdded(PlayerInterface player) {}
    default void onCardAdded(PlayerInterface player) {}
    default void onEvent(PlayerInterface player, EventCard eventCard) {}
    // TODO: come faccio a passargli l'evento che mi interessa???
    default void onEndRound(PlayerInterface player) {}
    default void onEndGame(PlayerInterface player) {}
}
