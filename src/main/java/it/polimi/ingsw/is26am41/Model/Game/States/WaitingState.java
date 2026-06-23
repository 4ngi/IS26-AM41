package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.BuildingDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.TribeDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.PlayerJoinedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.util.ArrayList;
import java.util.Collections;


/**
 * Represents the lobby state in which players join before the game starts.
 */
public class WaitingState extends GameState {

    /**
     * Creates the state responsible for waiting for players to join the game.
     *
     * @param context the game context
     */
    public WaitingState(Game context) {
        super(context);
    }

    /**
     * Adds a player to the lobby and starts the placement phase when the lobby is full.
     *
     * @param nickname the nickname chosen by the player
     * @param totem the totem selected by the player
     * @param virtualView the virtual view associated with the player
     * @throws GameException if the player cannot be added to the game
     */
    @Override
    public void addPlayer(String nickname, Totem totem, VirtualView virtualView) throws GameException {

        //add player to players list in game
        context.addPlayerToList(nickname, totem, virtualView);

        //notify that a player joined the game
        context.notifyObservers(new PlayerJoinedEvent(nickname, totem, context.getNumPlayers() - context.getPlayers().size()));

        //if the correct number of players has been reached, change state
        if (context.isLobbyFull()) {
            context.changeState(new PlaceTotemState(context));
        }

    }


    /**
     * Prepares the initial board, starts the first round, and sends the initial game snapshot.
     *
     * @throws GameException if the game cannot be initialized
     */
    @Override
    public void exit() throws GameException {
        //build the board to start the game
        prepareGameStart();
        //next round
        context.incRound();
        //send snapshot of initial board
        context.notifyObservers(context.buildSnapshot());
    }

    /**
     * Initializes the data required to start the game.
     *
     * @throws GameException if the initial board cannot be prepared
     */
    private void prepareGameStart() throws GameException {
        //get random order for first turn
        shufflePlayersOrder();

        //set players on turn order tile
        for(PlayerInterface p : context.getPlayersOrder()) {
            context.getTurnOrderTile().setInFirstFreeSlot(p);
        }
        //give initial food
        giveInitialFood();
        //initialize rows
        initRows();
    }

    /**
     * Initializes tribe and building card rows for the first round.
     */
    private void initRows() {

        CardRowInterface lowerRow = context.getCardRow(false);
        CardRowInterface upperRow = context.getCardRow(true);

        TribeDeckInterface tribeDeck = context.getTribeDeck();
        BuildingDeckInterface buildingDeck = context.getBuildingDeck();

        int numPlayers = context.getNumPlayers();

        /* Lower row must have numPlayers + 1 characters and 0 events
         * Upper row must have numPlayers + 4 tribe cards (pickables or events)
         */
        int lowerTarget = numPlayers + 1;
        while (lowerRow.getCharacterCount() < lowerTarget) {
            tribeDeck.drawOne().addToRow(lowerRow);
        }

        // Lower row has n+1 characters and an unknown number of events
        // that need to be moved to upper row
        ArrayList<EventInterface> lowerEvents = lowerRow.getEventRow();
        ArrayList<EventInterface> lowerSustenances = lowerRow.getSustenanceRow();

        if (!lowerEvents.isEmpty()) {
            upperRow.addEvents(lowerEvents);
        }

        if (!lowerSustenances.isEmpty()) {
            upperRow.addEvents(lowerSustenances);
        }

        // Remove events from lowerRow
        lowerRow.clearEvents();
        lowerRow.clearSustenances();

        // Fill the remaining spots in upperRow
        ArrayList<TribeCardInterface> upTribeCards =
                tribeDeck.draw(numPlayers + 4 - lowerEvents.size() - lowerSustenances.size());

        upperRow.refill(upTribeCards);

        // Get building cards from Era I and refill upper row
        ArrayList<BuildingInterface> buildingCards = buildingDeck.revealEra(Era.I);
        upperRow.refillBuildings(buildingCards);
    }

    /**
     * Assigns the initial food amount according to the initial player order.
     */
    private void giveInitialFood() {
        for (int i = 0; i < context.getPlayersOrder().size(); i++) {
            int food;

            if (i == 0) food = 2;
            else if (i <= 2) food = 3;
            else food = 4;

            context.getPlayersOrder().get(i).addFood(food);
        }
    }

    /**
     * Randomizes the player order used for the first turn.
     */
    private void shufflePlayersOrder() {
        ArrayList<PlayerInterface> randomOrder = new ArrayList<>(context.getPlayers());
        Collections.shuffle(randomOrder);
        context.setPlayersOrder(randomOrder);
    }
}
