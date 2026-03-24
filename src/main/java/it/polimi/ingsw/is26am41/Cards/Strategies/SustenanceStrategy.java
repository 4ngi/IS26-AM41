package it.polimi.ingsw.is26am41.Cards.Strategies;

import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Player.Player;

import java.util.List;

public class SustenanceStrategy implements EventStrategy {
    @Override
    public void resolve(EventCard eventCard, List<Player> players) {
        for (Player player : players) {
            int toPay = Math.max(0, player.getTribe().getCharacterCount() - player.getTribe().getSustenanceDiscount());
            int food   = player.getFood();

            if (food >= toPay) {
                player.addFood(-toPay);
            } else {
                int unfed = toPay - food;
                player.addFood(-food);
                player.addPP(-unfed * eventCard.getPPLoser());
            }
        }
    }
    @Override
    public boolean isLast() {
        return true;
    }

}
