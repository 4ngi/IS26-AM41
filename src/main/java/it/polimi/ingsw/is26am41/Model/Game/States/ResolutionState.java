package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Game;

import java.util.ArrayList;

public class ResolutionState extends GameState {

    public ResolutionState(Game context) {
        super(context);
    }

    @Override
    public void entry() {
//        CardRowInterface lowerRow = context.getCardRow(false);
//        CardRowInterface upperRow = context.getCardRow(true);

        //resolve events (handles also 10th round)
        context.resolveEvents();

        //update rows
        ArrayList<TribeCardInterface> newUpperRow = context.getTribeDeck().draw(context.getNumPlayers()+4);
        context.updateRows(newUpperRow);

        //handle era change
        Era newEra = newUpperRow.getLast().getEra();
        if (newEra != context.getCurrentEra()) { context.startNewEra(newEra); }

        context.notifyObservers(context.buildRowsUpdatedEvent());

       /* context.getPlayers().forEach(p -> {
            for (BuildingCardInterface buildingCardInterface : p.getTribe().getBuildings()) {
                BuildingCardInterface.onEndRound(buildingCardInterface);
            }
        });
*/
        //change state
        context.changeState(context.getCurrentRound() < 10 ? new PlaceTotemState(context) : new EndGameState(context));
    }
}
