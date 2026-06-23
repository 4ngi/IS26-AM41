package it.polimi.ingsw.is26am41.Network.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.CavePaintingResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.HuntResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.ShamanicRitualResolvedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.EventsEvents.SustenanceResolvedEvent;
import it.polimi.ingsw.is26am41.View.ModelObserver;

import java.io.Serializable;
import java.util.ArrayList;


/**
 * Client-side model that mirrors the current game state and forwards updates to the view observer.
 */
public class ClientModel implements ClientModelInterface, Serializable {

    // ======================= PUBLIC INFO =======================
    private ClientTurnOrderTile  turnOrderTile;
    private final ArrayList<ClientOfferTile> offerTrack;
    private ClientCardRow upperRow;
    private ClientCardRow lowerRow;
    private final ArrayList<ClientPlayer> players;
    private int numPlayers;
    private ClientPlayer currentPlayer;
    private int currentRound;
    private Era currentEra;
    //private boolean lastDeckCardEraIsCurrent;
    private ModelObserver observer;

    // constructor
    /**
     * Creates an empty client model with initialized card rows, offer track, and player list.
     */
    public ClientModel( ) {
        offerTrack = new ArrayList<>();
        players = new ArrayList<>();
        upperRow = new ClientCardRow();
        lowerRow = new ClientCardRow();
        numPlayers = 0;
        currentRound = 0;
        currentEra = null;
        //lastDeckCardEraIsCurrent = false;
        observer = null;
    }

    // ==================== OBSERVER HANDLING ====================
    /**
     * Registers the observer responsible for displaying client model updates.
     *
     * @param observer observer that receives view notifications
     */
    public void registerObserver(ModelObserver observer) {
        this.observer =  observer;
    }

    // ==================== GETTERS ====================
    /**
     * Returns the nickname of the current player.
     *
     * @return current player's nickname
     */
    public String getCurrentPlayerByNickname(){
        return currentPlayer.getNickname();
    }
    /**
     * Returns the number of players in the current game.
     *
     * @return number of players
     */
    public int getNumPlayers() {
        return numPlayers;
    }
    /**
     * Returns one of the visible card rows.
     *
     * @param upper {@code true} for the upper row, {@code false} for the lower row
     * @return requested card row
     */
    public ClientCardRow getCardRow(boolean upper) {
        if (upper) { return upperRow;}
        else { return lowerRow; }
    }

    /**
     * Returns the current turn order tile.
     *
     * @return current turn order tile
     */
    public ClientTurnOrderTile getTurnOrderTile() {
        return turnOrderTile;
    }
    /**
     * Returns the current offer track.
     *
     * @return offer track tiles
     */
    public ArrayList<ClientOfferTile> getOfferTrack() {
        return offerTrack;
    }
    /**
     * Returns the current era.
     *
     * @return current era
     */
    public Era getCurrentEra() {
        return currentEra;
    }
    /**
     * Returns the current round number.
     *
     * @return current round
     */
    public int getCurrentRound() {
        return currentRound;
    }
    /**
     * Returns the players currently stored in the model.
     *
     * @return player list
     */
    public ArrayList<ClientPlayer> getPlayers() {
        return players;
    }
    /**
     * Returns the current player.
     *
     * @return current player
     */
    public ClientPlayer getCurrentPlayer(){
        return currentPlayer;
    }
    /**
     * Returns the offer tile currently occupied by the specified player.
     *
     * @param p player to search for
     * @return occupied offer tile, or {@code null} when the player occupies none
     */
    public ClientOfferTile getTileByPlayer(ClientPlayer p) {
        for (ClientOfferTile tile : offerTrack) {
            if (tile.isBusy() && p.equals(tile.getPlayer())) {
                return tile;
            }
        }
        return null;
    }

    // visits implementation
    /**
     * Handles the notification that a game has been created.
     *
     * @param e game creation event
     */
    public void visit(GameCreatedEvent e) {
        //players.add(new ClientPlayer(e.nicknameFirst(), e.totemFirst()));
        observer.showDelta(e);
    }

    /**
     * Initializes the client model from the game start event.
     *
     * @param e game start event
     */
    public void visit(GameStartedEvent e) {

        this.numPlayers = e.nicknames().size();
        this.currentEra= e.currentEra();
        this.currentRound= e.currentRound();


        //build turn order tile
        turnOrderTile = ClientCardRepo.getTurnOrderTile(numPlayers);

        //players list
        for (int i = 0; i < numPlayers; i++) {
            //fill players list
            ClientPlayer p = new ClientPlayer(e.nicknames().get(i), e.totems().get(i));
            players.add(p);
            //give initial food
            p.setFood(e.initialFood().get(p.getNickname()));
            //place on right slot
            turnOrderTile.setInFirstFreeSlot(p);
        }

        currentPlayer = getPlayerByNickname(e.nicknames().get(0));

        //build offer track
        offerTrack.clear();
        for (char letter : e.activeOfferTile()) {
            offerTrack.add(ClientCardRepo.getOfferTile(letter));
        }

        // row initialization
        //upperRow.clear();
        for (int id : e.upperRowCardIds()) upperRow.addCharacterCard(ClientCardRepo.getCharacter(id));
        for (int id : e.buildingCardIds()) upperRow.addBuildingCard(ClientCardRepo.getBuilding(id));
        for (int id : e.eventCardIds()) upperRow.addEventCard(ClientCardRepo.getEvent(id));
        for (int id : e.sustenanceCardIds()) upperRow.addSustenanceCard(ClientCardRepo.getEvent(id));

        //lowerRow.clear();
        for (int id : e.lowerRowCardIds()) lowerRow.addCharacterCard(ClientCardRepo.getCharacter(id));

        // notify observer
        observer.showDelta(e);
        observer.showBoard(getCardRow(true),getCardRow(false),
                turnOrderTile.getSlots(), getOfferTrack(),
                getCurrentEra(), getCurrentRound(), getCurrentPlayer().getNickname(),
                getPlayers(), Era.I);

    }

    /**
     * Handles the notification that a player has joined the game.
     *
     * @param e player join event
     */
    public void visit(PlayerJoinedEvent e) {
        observer.showDelta(e);
    }

    /**
     * Updates the model after a player places a totem on the offer track.
     *
     * @param e totem placement event
     */
    public void visit(TotemPlacedEvent e) {
        ClientPlayer p = getPlayerByNickname(e.playerNickname());

        //free the slot the player was in before
        if (e.clearedSlot() != null) {
            int pos = e.clearedSlot().slotPosition() - 1;
            ClientTurnOrderSlot slot = turnOrderTile.getSlot(pos);
            slot.clearOrderSlot();
        }

        //occupy OfferTile
        char letter = e.occupiedTile().tileLetter();
        offerTrack.stream()
                .filter(tile -> tile.getId() == letter)
                .findFirst()
                .ifPresent(tile -> tile.setPlayer(p));
        // num of remaining picks are dealt in setPlayer

        // notify observer
        observer.showDelta(e);
    }

    /**
     * Updates the model after a player collects a food bonus.
     *
     * @param e food bonus event
     */
    public void visit(FoodBonusPickedEvent e) {
        ClientPlayer p = getPlayerByNickname(e.playerNickname());

        // add food to player
        p.addFood(e.foodGained());

        // free OfferTile
        char letter = e.freedTile().tileId();
        offerTrack.stream()
                .filter(tile -> tile.getId() == letter)
                .findFirst()
                .ifPresent(ClientOfferTile::clearOfferTile);

        // place player on new turn order slot
        ClientTurnOrderSlot slot = turnOrderTile.getSlot(e.slotSet().slotPosition()-1);
        slot.setPlayer(p);

        // update for food addition / subtraction
        p.setFood(e.slotSet().foodAfter());
        p.setPP(e.slotSet().ppAfter());

        // notify observer
        observer.showDelta(e);
    }

    /**
     * Updates the visible rows, tribe, resources, and remaining picks after a card selection.
     *
     * @param e card selection event
     */
    public void visit(CardPickedEvent e) {
        ClientPlayer p = getPlayerByNickname(e.playerNickname());
        int cardId = e.cardsAcquired().cardId();

    // remove cards from visible row
        upperRow.removeCardById(cardId);
        lowerRow.removeCardById(cardId);

        // La aggiungiamo alla tribù del giocatore usando il repo locale
        if (cardId >= 96 &&  cardId <= 116) {
        ClientBuilding b = ClientCardRepo.getBuilding(cardId);
            p.getTribe().addBuilding(b);
           } else if (cardId < 96){
           ClientCardRow.ClientCharacter character = ClientCardRepo.getCharacter(cardId);
            character.addToTribe(p);
       }

        ClientOfferTile tile = getTileByPlayer(p);
        if (tile != null) {
            tile.setRemainingPicks(true,  e.upRemainingPicks());
            tile.setRemainingPicks(false, e.downRemainingPicks());
        }
        p.setFood(e.food());
        p.setPP(e.pp());

        // notify observer
        observer.showDelta(e);
    }

    /**
     * Updates the current player after a turn change.
     *
     * @param e turn change event
     */
    public void visit(TurnChangedEvent e) {
        this.currentPlayer = getPlayerByNickname(e.nextPlayerNickname());

        // notify observer
        observer.showDelta(e);
    }

    /**
     * Applies final scores, notifies the observer, and resets the model after game completion.
     *
     * @param e game end event
     */
    public void visit(GameEndedEvent e) {
        for (ClientPlayer p : players) {
            Integer pp = e.scores().get(p.getNickname());
            if (pp != null) {
                p.setPP(pp);
            }
        }

        // notify observer
        observer.showDelta(e);

        reset();
    }

    /**
     * Updates offer and turn order tiles after the end of a player's turn.
     *
     * @param e end-of-turn event
     */
    public void visit (EndOfTurnEvent e){
        ClientPlayer p = getPlayerByNickname(e.slot().playerNickname());

        // free Offer Tile
        char letter = e.tile().tileId();
        offerTrack.stream()
                .filter(tile -> tile.getId() == letter)
                .findFirst()
                .ifPresent(ClientOfferTile::clearOfferTile);

        // place player on new turn order slot
        ClientTurnOrderSlot slot = turnOrderTile.getSlot(e.slot().slotPosition()-1);
        slot.setPlayer(p);

        // update for food addition / subtraction
        p.setFood(e.slot().foodAfter());
        p.setPP(e.slot().ppAfter());

        // notify observer
        observer.showDelta(e);
    }

    /**
     * Rebuilds visible card rows and updates the current era and round.
     *
     * @param e row update event
     */
    @Override
    public void visit(RowsUpdatedEvent e) {
        lowerRow.clear();
        for (int id : e.lowerRow().characterIds())  lowerRow.addCharacterCard(ClientCardRepo.getCharacter(id));
        for (int id : e.lowerRow().buildingIds())   lowerRow.addBuildingCard(ClientCardRepo.getBuilding(id));
        for (int id : e.lowerRow().eventIds())      lowerRow.addEventCard(ClientCardRepo.getEvent(id));
        for (int id : e.lowerRow().sustenanceIds()) lowerRow.addSustenanceCard(ClientCardRepo.getEvent(id));

        upperRow.clear();
        for (int id : e.upperRow().characterIds())  upperRow.addCharacterCard(ClientCardRepo.getCharacter(id));
        for (int id : e.upperRow().buildingIds())   upperRow.addBuildingCard(ClientCardRepo.getBuilding(id));
        for (int id : e.upperRow().eventIds())      upperRow.addEventCard(ClientCardRepo.getEvent(id));
        for (int id : e.upperRow().sustenanceIds()) upperRow.addSustenanceCard(ClientCardRepo.getEvent(id));

        //update era and round
        this.currentEra = e.currentEra();
        this.currentRound = e.currentRound();

        // notify observer
        observer.showDelta(e);
        observer.showBoard(getCardRow(true), getCardRow(false),
                turnOrderTile.getSlots(), getOfferTrack(),
                getCurrentEra(), getCurrentRound(),
                getCurrentPlayer().getNickname(),
                getPlayers(),
                e.nextCardEra());
    }

    // events
    /**
     * Applies resource and prestige point changes from a resolved hunt.
     *
     * @param e resolved hunt event
     */
    @Override
    public void visit(HuntResolvedEvent e) {
        e.ppGains().forEach((nickname, pp) -> {
            ClientPlayer p = getPlayerByNickname(nickname);
            p.addPP(pp);
        });
        e.foodGains().forEach((nickname, food) -> {
            ClientPlayer p = getPlayerByNickname(nickname);
            p.addFood(food);
        });
        // notify observer
        observer.showDelta(e);
    }

    /**
     * Applies resource and prestige point changes from a resolved sustenance event.
     *
     * @param e resolved sustenance event
     */
    @Override
    public void visit(SustenanceResolvedEvent e) {
        e.ppLosses().forEach((nickname, pp) -> getPlayerByNickname(nickname).addPP(pp));
        e.foodLosses().forEach((nickname, food) -> getPlayerByNickname(nickname).addFood(food));
        // notify observer
        observer.showDelta(e);
    }

    /**
     * Applies prestige point changes from a resolved cave painting event.
     *
     * @param e resolved cave painting event
     */
    @Override
    public void visit(CavePaintingResolvedEvent e) {
        e.ppChanges().forEach((nickname, pp) -> {
            ClientPlayer p = getPlayerByNickname(nickname);
            p.addPP(pp);
        });
        // notify observer
        observer.showDelta(e);
    }

    /**
     * Applies prestige point changes from a resolved shamanic ritual.
     *
     * @param e resolved shamanic ritual event
     */
    @Override
    public void visit(ShamanicRitualResolvedEvent e) {
        e.winners().forEach((nickname, pp) -> getPlayerByNickname(nickname).addPP(pp));
        e.losers().forEach((nickname, pp) -> getPlayerByNickname(nickname).addPP(pp));
        // notify observer
        observer.showDelta(e);
    }

    /**
     * Forwards a game error to the registered observer.
     *
     * @param e game error to display
     */
    @Override
    public void notifyError(GameException e) {
        observer.onError(e);
    }

    /**
     * Notifies the observer that a player quit and resets the client model.
     *
     * @param e player quit event
     */
    @Override
    public void visit(PlayerQuitEvent e) {
        observer.showDelta(e);
        reset();
    }

    /**
     * Handles the notification that an extra pick was skipped.
     *
     * @param e skipped extra pick event
     */
    @Override
    public void visit(SkippedExtraPickEvent e) {
        observer.showDelta(e);
    }
    /**
     * Forwards the available game list to the observer.
     *
     * @param e game list event
     */
    @Override
    public void visit(GameListEvent e) {observer.showEntry(e.games(), e.silent());}
    /**
     * Handles a leaderboard update.
     *
     * @param e leaderboard event
     */
    @Override
    public void visit(LeaderboardEvent e) {
        observer.showDelta(e);
    }

    /**
     * Notifies the observer that the connection to the server was lost.
     */
    @Override
    public void notifyConnectionLost() {
        observer.onConnectionLost();
    }

    // --- HELPER METODO ---
    /**
     * Finds a player by nickname in the current player list.
     *
     * @param nickname nickname to search for
     * @return matching client player
     * @throws IllegalArgumentException if no matching player exists
     */
    private ClientPlayer getPlayerByNickname(String nickname) {
        for (ClientPlayer p : players) {
            if (p.getNickname().equals(nickname)) return p;
        }
        throw new IllegalArgumentException("Player not found in ClientModel: " + nickname);
    }
    /**
     * Restores this model to its initial empty state.
     */
    private void reset() {
        turnOrderTile = null;
        offerTrack.clear();
        upperRow = new ClientCardRow();
        lowerRow = new ClientCardRow();
        players.clear();
        numPlayers = 0;
        currentPlayer = null;
        currentRound = 0;
        currentEra = null;
    }
}
