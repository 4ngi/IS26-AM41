package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.TurnChangedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;

import java.util.ArrayList;

public class ResolutionState extends GameState {

    public ResolutionState(Game context) {
        super(context);
    }

    @Override
    public void entry() throws GameException {

        //resolve events (handles also 10th round)
        context.resolveEvents();

        //onUpdate rows
        ArrayList<TribeCardInterface> newUpperRow = context.getTribeDeck().draw(context.getNumPlayers()+4);
        context.updateRows(newUpperRow);

        //handle era change
        Era newEra = newUpperRow.getLast().getEra();
        if (newEra != context.getCurrentEra()) { context.startNewEra(newEra); }

        // call onEndRoundBuildings
        context.getPlayers().forEach(p ->
                p.getTribe().getBuildings().forEach(b -> b.onEndRound(p))
        );

        //TODO considerare gli onEndRound effects
        context.notifyObservers(context.buildRowsUpdatedEvent());

        //change state
        context.changeState(context.getCurrentRound() < 10 ? new PlaceTotemState(context) : new EndGameState(context));

        if (context.getCurrentRound() < 10) {
            context.notifyObservers(new TurnChangedEvent(
                    context.getCurrentPlayer().getNickname(), "place totem"
            ));
        }
    }
}
