package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Sustenance extends Event {
    public Sustenance(boolean isFinal, int PPWinner, int PPLoser, int minArtistsToWin, int id, Era era) {
        super(isFinal, PPWinner, PPLoser, minArtistsToWin, id, era);
    }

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

    @Override
    public void addToRow(CardRowInterface cardRow) {
        cardRow.addSustenanceCard(this);
    }
}
