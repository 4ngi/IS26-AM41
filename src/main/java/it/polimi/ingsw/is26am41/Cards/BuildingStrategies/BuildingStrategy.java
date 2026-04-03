package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public interface BuildingStrategy {
    default void onCardAdded(PlayerInterface player) {}
    default void onHunterEvent(PlayerInterface player ) {}
    default void onArtistEvent(PlayerInterface player ) {}
    default void onShamanEvent(PlayerInterface player ) {}
    default void onSusEvent(PlayerInterface player ) {}
    default void onEndRound(PlayerInterface player) {}
    default void onEndGame(PlayerInterface player) {}
}
