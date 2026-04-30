package it.polimi.ingsw.is26am41.Model.Cards.Events;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.List;

public interface EventInterface extends TribeCardInterface {

    boolean isFinal();

    int getPPWinner();

    int getPPLoser();

    int getMinArtistsToWin();

    GameEventInterface resolveEvent(List<PlayerInterface> players);

    @Override
    void addToRow(CardRowInterface cardRowInterface);
}
