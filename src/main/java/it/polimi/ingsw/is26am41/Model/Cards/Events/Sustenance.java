package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * Represents a sustenance event card.
 */
public class Sustenance extends Event {

    /**
     * Creates a sustenance event card.
     *
     * @param isFinal whether this is a final event
     * @param PPWinner the prestige points awarded to successful players
     * @param PPLoser the prestige points deducted for each unfed tribe member
     * @param minArtistsToWin the minimum number of artists required to succeed
     * @param id the identifier of the event card
     * @param era the era of the event card
     */
    public Sustenance(boolean isFinal, int PPWinner, int PPLoser, int minArtistsToWin, int id, Era era) {
        super(isFinal, PPWinner, PPLoser, minArtistsToWin, id, era);
    }

    /**
     * Resolves sustenance by charging food for tribe members and applying prestige
     * point penalties for any unfed members.
     *
     * @param players the players affected by the event
     * @return the event containing the food and prestige point changes
     */
    @Override
    public GameEventInterface resolveEvent(List<PlayerInterface> players) {

        //for deltas
        Map<String, Integer> ppChanges = new LinkedHashMap<>();
        Map<String, Integer> foodChanges = new LinkedHashMap<>();

        for (PlayerInterface p : players) {

            p.getTribe().getBuildings().forEach(b -> b.onSustenance(p));
            int toPay = Math.max(0, p.getTribe().getTotCount() - p.getTribe().getGatherersDiscount() - p.getTribe().getSusDiscount());
            int food = p.getFood();

            if (food >= toPay) {
                p.addFood(-toPay);
                foodChanges.put(p.getNickname(), -toPay);
            }
            else {
                int unfed = toPay - food;
                p.addFood(-food);
                p.addPP(unfed * PPLoser);
                foodChanges.put(p.getNickname(), -food);
                ppChanges.put(p.getNickname(), unfed * PPLoser);
            }
        }
        return new SustenanceResolvedEvent( ppChanges, foodChanges);
    }

    /**
     * Adds this sustenance event to the specified card row.
     *
     * @param cardRow the row receiving this event
     */
    @Override
    public void addToRow(CardRowInterface cardRow) {
        cardRow.addSustenanceCard(this);
    }
}
