package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.TribeDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.RowDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Game.Events.RowsUpdatedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;

import java.util.ArrayList;
import java.util.Comparator;


/**
 * Represents the game state that resolves end-of-round effects and prepares the next round.
 */
public class ResolutionState extends GameState {

    /**
     * Creates the state responsible for resolving round effects.
     *
     * @param context the game context
     */
    public ResolutionState(Game context) {
        super(context);
    }

    /**
     * Resolves the current round, updates the board, and transitions to the next game state.
     *
     * @throws GameException if the round resolution cannot be completed
     */
    @Override
    public void entry() throws GameException {

        //resolve events (handles also 10th round)
        resolveEvents();

        if (context.getCurrentRound() >= 10) {
            // last round: go to EndGameState
            context.changeState(new EndGameState(context));
        } else {
            //next round
            context.incRound();

            //onUpdate rows
            ArrayList<TribeCardInterface> newUpperRow = context.getTribeDeck().draw(context.getNumPlayers() + 4);
            updateRows(newUpperRow);

            //handle era change
            Era newEra = newUpperRow.getLast().getEra();
            if (newEra != context.getCurrentEra()) { startNewEra(newEra); }

            // call onEndRoundBuildings
            context.getPlayers().forEach(p ->
                    p.getTribe().getBuildings().forEach(b -> b.onEndRound(p))
            );

            //TODO considerare gli onEndRound effects
            context.notifyObservers(buildRowsUpdatedEvent());

            //change state
            context.changeState(new PlaceTotemState(context));
        }
    }
    /**
     * Builds the event containing the updated card rows and round information.
     *
     * @return the event describing the current board rows
     */
    private RowsUpdatedEvent buildRowsUpdatedEvent() {
        CardRowInterface upperRow = context.getCardRow(true);
        CardRowInterface lowerRow = context.getCardRow(false);

        RowDTO upper = new RowDTO(
                upperRow.getCharacterCards(),
                upperRow.getEventCardIds(),
                upperRow.getSustenanceCardIds(),
                upperRow.getBuildingCardIds()
        );
        RowDTO lower = new RowDTO(
                lowerRow.getCharacterCards(),
                lowerRow.getEventCardIds(),
                lowerRow.getSustenanceCardIds(),
                lowerRow.getBuildingCardIds()
        );

        Era nextCardEra = context.getTribeDeck().readNextEra();
        return new RowsUpdatedEvent(upper, lower, context.getCurrentEra(), context.getCurrentRound(), nextCardEra);
    }
    /**
     * Resolves regular and sustenance events from the lower row and, during the final round, from both rows.
     */
    public void resolveEvents() {
        //this method also handles 10th round case: events from both rows need to be resolved
        CardRowInterface lowerRow = context.getCardRow(false);
        CardRowInterface upperRow = context.getCardRow(true);

        //get all events from lower row
        ArrayList<EventInterface> eventCards = lowerRow.getEventRow();
        ArrayList<EventInterface> sustenanceCards = lowerRow.getSustenanceRow();
        //if it's the last round, also get all events from upper row
        if(context.getCurrentRound() == 10) {
            eventCards.addAll(upperRow.getEventRow());
            sustenanceCards.addAll(upperRow.getSustenanceRow());
        }

        //sort by era
        eventCards.sort(Comparator.comparing(EventInterface::getEra));
        sustenanceCards.sort(Comparator.comparing(EventInterface::getEra));

        //solve regular events first, then sustenance events
        eventCards.forEach(e -> {
            GameEventInterface result = e.resolveEvent(context.getPlayers());
            context.notifyObservers(result);
        });
        sustenanceCards.forEach(e -> {
            GameEventInterface result = e.resolveEvent(context.getPlayers());
            context.notifyObservers(result);
        });
    }
    /**
     * Clears the lower row, shifts the upper-row tribe cards down, and refills the upper row.
     *
     * @param newUpperRow the tribe cards used to refill the upper row
     */
    public void updateRows(ArrayList<TribeCardInterface> newUpperRow) {
        CardRowInterface lowerRow = context.getCardRow(false);
        CardRowInterface upperRow = context.getCardRow(true);
        //clear characters and events from lower
        lowerRow.clearLowerRowTribeCards();
        //shift characters and events from upper to lower
        upperRow.shiftRow(lowerRow);
        //refill upper
        upperRow.refill(newUpperRow);
    }
    /**
     * Updates the current era and refreshes the building rows with cards from the new era.
     *
     * @param newEra the era that begins
     */
    public void startNewEra(Era newEra) {
        CardRowInterface lowerRow = context.getCardRow(false);
        CardRowInterface upperRow = context.getCardRow(true);
        //onUpdate current era attribute
        context.setCurrentEra(newEra);
        //remove old buildings from lower row
        lowerRow.clearLowerRowBuildings();
        //shift buildings from upper to lower row
        upperRow.shiftBuildings(lowerRow);
        //refill upper row buildings
        ArrayList<BuildingInterface> buildingInterfaces = context.getBuildingDeck().revealEra(context.getCurrentEra());
        upperRow.refillBuildings(buildingInterfaces);
    }
}
