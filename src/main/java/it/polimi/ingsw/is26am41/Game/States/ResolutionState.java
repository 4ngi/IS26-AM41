package it.polimi.ingsw.is26am41.Game.States;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Cards.EventCardInterface;
import it.polimi.ingsw.is26am41.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Game.Game;

import java.util.ArrayList;

public class ResolutionState extends GameState {

    public ResolutionState(Game context) {
        super(context);
    }

    @Override
    public void entry() {
        CardRowInterface lowerRow = context.getCardRow(false);
        CardRowInterface upperRow = context.getCardRow(true);

        //resolve events
        ArrayList<EventCardInterface> eventCards = lowerRow.getEventRow();
        eventCards.forEach(e -> {e.resolveEvent(e, context.getPlayers());});

        //update rows
        lowerRow.clearLowerRowPickables();
        upperRow.shiftRows(lowerRow);
        ArrayList<TribeCardInterface> newRow = context.getTribeDeck().draw(context.getNumPlayers()+4);
        upperRow.refill(newRow);

        //check era change
        boolean eraChanged = newRow.stream().anyMatch(c -> c.getEra() != context.getCurrentEra());

        if (eraChanged) {
            //update currentEra
            Era newEra = newRow.getLast().getEra();
            context.setCurrentEra(newEra);
            //reveal era buildings
            lowerRow.clearLowerRowBuildings();
            upperRow.shiftBuildings(lowerRow);
            ArrayList<BuildingCardInterface> buildingCardInterfaces = context.getBuildingDeck().revealEra(context.getCurrentEra());
            upperRow.refillBuildings(buildingCardInterfaces);
        }

        //For all players, use their buildings' onEndRound effect
       /* context.getPlayers().forEach(p -> {
            for (BuildingCardInterface buildingCardInterface : p.getTribe().getBuildings()) {
                BuildingCardInterface.onEndRound(buildingCardInterface);
            }
        });
*/
        //change state
        context.changeState(context.getCurrentRound() < 10 ? new PlaceTotemState(context) : new End(context));
    }
}
