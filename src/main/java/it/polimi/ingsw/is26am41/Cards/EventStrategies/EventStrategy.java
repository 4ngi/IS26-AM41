package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext;
import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public interface EventStrategy {
    void resolve(EventCardInterface eventCardInterface, List<PlayerInterface> playerInterfaces);
    // boolean isLast();
    // String getName();
    default boolean isArtistEvent(){return false; }
    default boolean isHunterEvent(){return false; }
    default boolean isShamanEvent(){return false; }
    default boolean isSusEvent(){return false; }
}
