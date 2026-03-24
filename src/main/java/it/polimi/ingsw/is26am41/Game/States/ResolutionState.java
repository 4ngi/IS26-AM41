package it.polimi.ingsw.is26am41.Game.States;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Cards.BuildingCard;
import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Cards.EventCard;
import it.polimi.ingsw.is26am41.Cards.TribeCard;
import it.polimi.ingsw.is26am41.Game.Game;

import java.util.ArrayList;

public class ResolutionState extends GameState {

    public ResolutionState(Game context) {
        super(context);
    }

    @Override
    public void entry() {
        CardRow lowerRow = context.getCardRow(false);
        CardRow upperRow = context.getCardRow(true);

        //resolve events
        ArrayList<EventCard> eventCards = lowerRow.getEventRow();
        eventCards.forEach(e -> {e.resolveEvent(e, context.getPlayers());});

        //update rows
        lowerRow.clearLowerRow();
        upperRow.shiftRows(lowerRow);
        ArrayList<TribeCard> newRow = context.getTribeDeck().draw(context.getNumPlayers()+4);
        upperRow.refill(newRow);

        //check era change
        boolean eraChanged = newRow.stream().anyMatch(c -> c.getEra() != context.getCurrentEra());

        if (eraChanged) {
            //update currentEra
            Era newEra = newRow.getLast().getEra();
            context.setCurrentEra(newEra);
            //reveal era buildings
            lowerRow.discardBuildings();
            upperRow.shiftBuildings(lowerRow);
            ArrayList<BuildingCard> buildingCards = context.getBuildingDeck().revealEra(context.getCurrentEra());
            upperRow.refillBuildings(buildingCards);
        }

        //For all players, use their buildings' onEndRound effect
        context.getPlayers().forEach(p -> {p.getTribe().getBuildings().forEach(BuildingCard::onEndRound);});

        //change state
        context.changeState(context.getCurrentRound() < 10 ? new PlaceTotemState(context) : new End(context));
    }
}
