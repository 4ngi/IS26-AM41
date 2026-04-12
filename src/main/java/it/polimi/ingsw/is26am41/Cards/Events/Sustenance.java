package it.polimi.ingsw.is26am41.Cards.Events;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public class Sustenance extends EventCard {
    public Sustenance(boolean isFinal, int PPWinner, int PPLoser, int minArtistsToWin, int id, Era era, int minPlayers) {
        super(isFinal, PPWinner, PPLoser, minArtistsToWin, id, era, minPlayers);
    }

    @Override
    public void resolveEvent(List<PlayerInterface> players) {

        for (PlayerInterface p : players) {

            p.getTribe().getBuildings().forEach(b -> b.onSustenance(p));
            int toPay = Math.max(0, p.getTribe().getTotCount() - p.getTribe().getGatherersDiscount() - p.getBContext().getSusDiscount());
            int food = p.getFood();

            if (food >= toPay) {
                p.addFood(-toPay);
            }
            else {
                int unfed = toPay - food;
                p.addFood(-food);
                p.addPP(unfed * PPLoser);
            }
        }
    }

    @Override
    public void addToRow(CardRowInterface cardRow) {
        cardRow.addSustenanceCard(this);
    }
}
