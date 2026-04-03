package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.List;

public interface EventCardInterface extends TribeCardInterface {

    boolean isFinal();

    int getPPWinner();

    int getPPLoser();

    int getMinArtistsToWin();

    void resolveEvent(EventCardInterface eventCardInterface, List<PlayerInterface> playerInterfaces);

    @Override
    void addToRow(CardRowInterface cardRowInterface);
}
