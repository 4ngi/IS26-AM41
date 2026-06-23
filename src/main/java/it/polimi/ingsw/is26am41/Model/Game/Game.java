package it.polimi.ingsw.is26am41.Model.Game;

import it.polimi.ingsw.is26am41.BoardFactory.BoardFactory;
import it.polimi.ingsw.is26am41.Database.LeaderboardService;
import it.polimi.ingsw.is26am41.Model.Board.*;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.BuildingDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.TribeDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.EndOfGameObserver;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.RowDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotSetDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileFreedDTO;
import it.polimi.ingsw.is26am41.Model.Game.States.GameState;
import it.polimi.ingsw.is26am41.Model.Game.States.WaitingState;
import it.polimi.ingsw.is26am41.Model.Player.MyTribe;
import it.polimi.ingsw.is26am41.Model.Player.Player;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.rmi.RemoteException;
import java.util.*;

/**
 * Represents a game instance and coordinates the board, players, current state, and game events.
 */
public class Game implements GameInterface {
    private final LeaderboardService leaderboardService;
    private final int id;
    private final TurnOrderTileInterface turnOrderTile;
    private final OfferTrackInterface offerTrack;
    private CardRowInterface upperRow;
    private CardRowInterface lowerRow;
    private BuildingDeckInterface buildingDeck;
    private TribeDeckInterface tribeDeck;
    private final ArrayList<PlayerInterface> players;

    public GameState currentState;
    private final int numPlayers;
    private ArrayList<PlayerInterface> playersOrder;
    private PlayerInterface currentPlayer;
    private int currentRound;
    private Era currentEra;
    private final ArrayList<VirtualView> virtualViews;
    private final ArrayList<EndOfGameObserver> endOfGameObservers;

    /**
     * Creates a new game and registers its first player.
     *
     * @param id the unique game identifier
     * @param numPlayers the required number of players
     * @param nicknameFirst the first player's nickname
     * @param totemFirst the first player's selected totem
     * @param virtualView the virtual view associated with the first player
     * @param boardFactory the factory used to build board components and decks
     * @param controller the controller notified when the game ends
     * @param server the server notified when the game ends
     * @param leaderboardService the service used to manage leaderboard data
     * @throws CreateGameException if the game cannot be created
     */
    public Game (int id, int numPlayers, String nicknameFirst, Totem totemFirst, VirtualView virtualView, BoardFactory boardFactory, EndOfGameObserver controller, EndOfGameObserver server, LeaderboardService leaderboardService) throws CreateGameException {
        this.id = id;
        this.turnOrderTile = boardFactory.buildTurnOrderTile(numPlayers);
        this.offerTrack = boardFactory.buildOfferTrack(numPlayers);
        this.buildingDeck = boardFactory.buildBuildingDeck(numPlayers);
        this.tribeDeck = boardFactory.buildTribeDeck(numPlayers);
        this.upperRow = new CardRow(true);
        this.lowerRow = new CardRow(false);
        this.players = new ArrayList<>();
        this.virtualViews = new ArrayList<>();

        this.currentState = new WaitingState(this) {};
        this.numPlayers = numPlayers;
        this.playersOrder = new ArrayList<>();
        this.currentRound = 0;
        this.currentEra = Era.I;
        this.endOfGameObservers = new ArrayList<>();
        endOfGameObservers.add(controller);
        endOfGameObservers.add(server);
        this.leaderboardService = leaderboardService;

        addPlayerToList(nicknameFirst, totemFirst, virtualView);
        notifyObservers(new GameCreatedEvent(id, nicknameFirst, totemFirst, numPlayers));
    }

    // ==================== PUBLIC GAME ACTIONS ====================
    // Methods exposed to clients and external game components.

    /**
     * Adds a player through the current game state.
     *
     * @param nickname the nickname selected by the player
     * @param totem the selected totem
     * @param virtualView the player's virtual view
     * @throws GameException if the player cannot be added
     */
    @Override
    public void addPlayer(String nickname, Totem totem, VirtualView virtualView) throws GameException {this.currentState.addPlayer(nickname, totem, virtualView );
    }
    /**
     * Handles a request to place a player's totem on an offer tile.
     *
     * @param nickname the requesting player's nickname
     * @param tileId the identifier of the selected offer tile
     * @throws GameException if the action cannot be completed
     */
    @Override
    public void managePlaceTotem(String nickname, char tileId) throws GameException {
        PlayerInterface player = getPlayerByNickname(nickname);
        OfferTileInterface tile = offerTrack.getTileById(tileId);
        this.currentState.managePlaceTotem(player, tile);
    }
    /**
     * Handles a request to pick a card from one of the board rows.
     *
     * @param nickname the requesting player's nickname
     * @param cardId the identifier of the selected card
     * @throws GameException if the card cannot be picked
     */
    @Override
    public void managePickCard(String nickname, int cardId) throws GameException {
        PlayerInterface player = getPlayerByNickname(nickname);

        if (upperRow.containsCard(cardId)) {
            this.currentState.managePickCard(player, upperRow.getCardById(cardId), upperRow);
        } else if (lowerRow.containsCard(cardId)) {
            this.currentState.managePickCard(player, lowerRow.getCardById(cardId), lowerRow);
        } else if (upperRow.getEventCardIds().contains(cardId)
                || upperRow.getSustenanceCardIds().contains(cardId)
                || lowerRow.getEventCardIds().contains(cardId)
                || lowerRow.getSustenanceCardIds().contains(cardId)) {
            throw new PickCardException("You cannot pick an event card.");
        } else {
            throw new PickCardException("Card not found on the board.");
        }
    }

    /**
     * Handles the current player's request to skip an extra pick.
     *
     * @throws GameException if the action cannot be completed
     */
    @Override
    public void manageSkipExtraPick() throws GameException {
        this.currentState.manageSkipExtraPick();
    }

    /**
     * Handles the current player's request to skip the turn.
     *
     * @throws GameException if the action cannot be completed
     */
    @Override
    public void manageSkipTurn() throws GameException {
        this.currentState.manageSkipTurn(getCurrentPlayer());
    }

    /**
     * Checks whether the game lobby contains the required number of players.
     *
     * @return {@code true} when the lobby is full
     */
    @Override
    public boolean isLobbyFull() {
        return players.size() == numPlayers;
    }
    /**
     * Checks whether a nickname is already used by a player in the game.
     *
     * @param nickname the nickname to check
     * @return {@code true} when the nickname is already taken
     */
    @Override
    public boolean isNicknameTaken(String nickname) {
        for (PlayerInterface player : players) {
            if (player.getNickname().equals(nickname))
                return true;
        }
        return false;
    }
    /**
     * Checks whether a totem is already selected by a player in the game.
     *
     * @param totem the totem to check
     * @return {@code true} when the totem is already taken
     */
    @Override
    public boolean isTotemTaken(Totem totem){
        for (PlayerInterface p: players){
            if (p.getTotem() == totem)
                return true;
        }
        return false;
    }
    /**
     * Returns the nickname of the current player.
     *
     * @return the current player's nickname
     */
    @Override
    public String getCurrentPlayerByNickname(){
        return currentPlayer.getNickname();
    }
    /**
     * Returns the unique identifier of this game.
     *
     * @return the game identifier
     */
    @Override
    public int getId() {
        return id;
    }

    /**
     * Ends the game after a player leaves and notifies registered end-of-game observers.
     *
     * @param nickname the nickname of the player leaving the game
     * @throws GameException if the game cannot be ended
     */
    @Override
    public void end(String nickname) throws GameException {
        notifyObservers(new PlayerQuitEvent(nickname));
        notifyEndOfGameObservers();
    }

    /**
     * Removes a virtual view from the registered game observers.
     *
     * @param view the virtual view to remove
     */
    @Override
    public void removeView(VirtualView view) {
        virtualViews.remove(view);
    }

    @Override
    public int getNumPlayers() {
        return numPlayers;
    }

    /**
     * Returns the number of players currently in the game.
     *
     * @return the current player count
     */
    @Override
    public int getCurrentPlayersNumber() {
        return players.size();
    }

    /**
     * Returns the totems that are not currently assigned to a player.
     *
     * @return the available totems
     */
    @Override
    public List<Totem> getAvailableTotems() {
        List<Totem> taken = players.stream()
                .map(PlayerInterface::getTotem)
                .toList();
        return Arrays.stream(Totem.values())
                .filter(t -> !taken.contains(t))
                .toList();
    }

    // ======================== STATE UPDATES ========================

    /**
     * Sets the order in which players take turns.
     *
     * @param playersOrder the new player order
     */
    public void setPlayersOrder(ArrayList<PlayerInterface> playersOrder){
        this.playersOrder = playersOrder;
    }
    /**
     * Sets the current player using an index in the player order.
     *
     * @param currentPlayerIndex the index of the current player
     */
    public void setCurrentPlayer(int currentPlayerIndex) {
        currentPlayer = playersOrder.get(currentPlayerIndex);
    }
    /**
     * Sets the current game era.
     *
     * @param newEra the new era
     */
    public void setCurrentEra(Era newEra) {
        currentEra = newEra;
    }
    /**
     * Increments the current round number.
     */
    public void incRound() {
        currentRound++;
    }

    /**
     * Sets the current player directly.
     *
     * @param p the player to set as current
     */
    public void setCurrentPlayer(PlayerInterface p) {
        this.currentPlayer = p;
    }

    // ======================= STATE ACCESSORS =======================
    /**
     * Returns the required number of players for this game.
     *
     * @return the required number of players
     */

    /**
     * Returns one of the card rows on the board.
     *
     * @param upper {@code true} for the upper row, {@code false} for the lower row
     * @return the requested card row
     */
    public CardRowInterface getCardRow(boolean upper) {
        if (upper) { return upperRow;}
        else { return lowerRow; }
    }
    /**
     * Returns the turn-order tile.
     *
     * @return the turn-order tile
     */
    public TurnOrderTileInterface getTurnOrderTile() {
        return turnOrderTile;
    }
    /**
     * Returns the offer track.
     *
     * @return the offer track
     */
    public OfferTrackInterface getOfferTrack() {
        return offerTrack;
    }
    /**
     * Returns the current era.
     *
     * @return the current era
     */
    public Era getCurrentEra() {
        return currentEra;
    }
    /**
     * Returns the current round number.
     *
     * @return the current round number
     */
    public int getCurrentRound() {
        return currentRound;
    }
    /**
     * Returns the players currently registered in the game.
     *
     * @return the registered players
     */
    public ArrayList<PlayerInterface> getPlayers() {
        return players;
    }
    /**
     * Returns the tribe deck.
     *
     * @return the tribe deck
     */
    public TribeDeckInterface getTribeDeck() {
        return tribeDeck;
    }
    /**
     * Returns the building deck.
     *
     * @return the building deck
     */
    public BuildingDeckInterface getBuildingDeck() {
        return buildingDeck;
    }
    /**
     * Returns the player whose turn is currently active.
     *
     * @return the current player
     */
    public PlayerInterface getCurrentPlayer(){
        return currentPlayer;
    }

    /**
     * Finds a player by nickname.
     *
     * @param nickname the nickname to search for
     * @return the matching player
     * @throws PlayerNotFoundException if no player has the specified nickname
     */
    public PlayerInterface getPlayerByNickname(String nickname) throws PlayerNotFoundException {
        for (PlayerInterface player : players) {
            if (player.getNickname().equals(nickname))
                return player;
        }
        throw new PlayerNotFoundException("Player not found");
    }

    /**
     * Finds the player whose tribe currently grants an extra pick.
     *
     * @return an optional containing that player, or an empty optional when no such player exists
     */
    public Optional<PlayerInterface> getPlayerWithExtraPick() {
        for (PlayerInterface p : players) {
            if (p.getTribe().hasAddedValue(MyTribe.AddedValue.EXTRA_PICK)){
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }


    /**
     * Returns the current turn order.
     *
     * @return the players ordered by turn
     */
    public ArrayList<PlayerInterface> getPlayersOrder() {
        return playersOrder;
    }

    /**
     * Returns the leaderboard service associated with this game.
     *
     * @return the leaderboard service
     */
    public LeaderboardService getLeaderboardService() {
        return leaderboardService;
    }

    // ==================== STATE SUPPORT OPERATIONS ====================
    // Methods invoked internally by game states during phase execution.
    /**
     * Transitions the game to a new state.
     *
     * @param newState the state to enter
     * @throws GameException if the state transition cannot be completed
     */
    public void changeState(GameState newState) throws GameException {
        currentState.exit();
        currentState =newState;
        currentState.entry();
    }
    /**
     * Creates and registers a player with the associated virtual view.
     *
     * @param nickname the player's nickname
     * @param totem the player's selected totem
     * @param virtualView the player's virtual view
     */
    public void addPlayerToList(String nickname, Totem totem, VirtualView virtualView) {
        PlayerInterface p = new Player (nickname, totem);
        virtualViews.add(virtualView);
        players.add(p);
    }

    /**
     * Sends a game event to all registered virtual views.
     *
     * @param event the event to send
     */
    public void notifyObservers(GameEventInterface event) {
        for (VirtualView v : virtualViews) {
            try {
                event.accept(v);
            }catch (RemoteException e) {
                // gestisci disconnessione client
            }
        }
    }

    /**
     * Builds the initial game snapshot sent to players when the game starts.
     *
     * @return the event containing the initial game state
     */
    public GameStartedEvent buildSnapshot() {

        //totems in order on the turn order tile
        List<Totem> totemsInOrder = playersOrder.stream()
                .map(PlayerInterface::getTotem)
                .toList();

        //nicknames in order
        List<String> nicknamesInOrder = playersOrder.stream().map(PlayerInterface::getNickname).toList();

        // initial food
        Map<String, Integer> foodMap = new LinkedHashMap<>();
        playersOrder.forEach(p -> foodMap.put(p.getNickname(), p.getFood()));

        //Offertrack
        List<Character> activeTiles = offerTrack.getTilesInOrder().stream()
                .map(OfferTileInterface::getId)
                .toList();

        // id carte nelle righe
        List<Integer> upperIds = upperRow.getCharacterCards();
        List<Integer> lowerIds = lowerRow.getCharacterCards();
        List<Integer> buildingIds = upperRow.getBuildingCardIds();
        List<Integer> eventIds = upperRow.getEventCardIds();
        List<Integer> sustenanceIds = upperRow.getSustenanceCardIds();

        return new GameStartedEvent(
                nicknamesInOrder,
                totemsInOrder,
                foodMap,
                activeTiles,
                upperIds,
                lowerIds,
                buildingIds,
                eventIds,
                sustenanceIds,
                currentEra,
                currentRound
        );
    }

    /**
     * Notifies all registered observers that this game has ended.
     */
    public void notifyEndOfGameObservers() {
        for (EndOfGameObserver o : endOfGameObservers) {
            o.onEndOfGame(id);
        }
    }
}