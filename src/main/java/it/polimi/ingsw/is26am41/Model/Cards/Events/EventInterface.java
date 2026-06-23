package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.List;

/**
 * Defines the operations available to event cards.
 */
public interface EventInterface extends TribeCardInterface {

    /**
     * Indicates whether this is a final event.
     *
     * @return {@code true} if this event is final
     */
    boolean isFinal();

    /**
     * Returns the prestige points awarded to successful players.
     *
     * @return the winner prestige points
     */
    int getPPWinner();

    /**
     * Returns the prestige points awarded to unsuccessful players.
     *
     * @return the loser prestige points
     */
    int getPPLoser();

    /**
     * Returns the minimum number of artists required to succeed.
     *
     * @return the required artist count
     */
    int getMinArtistsToWin();

    /**
     * Resolves this event for the specified players.
     *
     * @param players the players affected by the event
     * @return the event containing the resulting game changes
     */
    GameEventInterface resolveEvent(List<PlayerInterface> players);

    /**
     * Adds this event to the specified card row.
     *
     * @param cardRowInterface the row receiving this event
     */
    @Override
    void addToRow(CardRowInterface cardRowInterface);
}
