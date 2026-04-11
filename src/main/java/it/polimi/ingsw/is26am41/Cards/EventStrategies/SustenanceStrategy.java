package it.polimi.ingsw.is26am41.Cards.EventStrategies;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public class SustenanceStrategy implements EventStrategy {
    @Override
    public void resolve(EventCardInterface eventCardInterface, List<PlayerInterface> playerInterfaces) {
        for (PlayerInterface playerInterface : playerInterfaces) {
            playerInterface.getTribe().getBuildings().forEach(b -> b.onSusEvent(playerInterface));
            int toPay = Math.max(0, playerInterface.getTribe().getTotCount() - playerInterface.getTribe().getGatherersDiscount() - playerInterface.getBContext().getSusDiscount());
            int food = playerInterface.getFood();

            if (food >= toPay) {
                playerInterface.addFood(-toPay);
            } else {
                int unfed = toPay - food;
                playerInterface.addFood(-food);
                playerInterface.addPP(-unfed * eventCardInterface.getPPLoser());
            }
        }
    }

    @Override
    public void addToRow(EventCardInterface sus, CardRowInterface cardRow) {
        cardRow.addSustenanceCard(sus);
    }
}