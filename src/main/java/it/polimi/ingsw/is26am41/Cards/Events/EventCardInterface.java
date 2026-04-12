package it.polimi.ingsw.is26am41.Cards.Events;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public interface EventCardInterface extends TribeCardInterface {

    boolean isFinal();

    int getPPWinner();

    int getPPLoser();

    int getMinArtistsToWin();

    void resolveEvent(List<PlayerInterface> players);

    @Override
    void addToRow(CardRowInterface cardRowInterface);
}
