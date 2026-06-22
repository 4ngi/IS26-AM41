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

    //********************** PUBLIC INTERFACE ************************
    // accessible outside the model

    @Override
    public void addPlayer(String nickname, Totem totem, VirtualView virtualView) throws GameException {this.currentState.addPlayer(nickname, totem, virtualView );
    }
    @Override
    public void managePlaceTotem(String nickname, char tileId) throws GameException {
        PlayerInterface player = getPlayerByNickname(nickname);
        OfferTileInterface tile = offerTrack.getTileById(tileId);
        this.currentState.managePlaceTotem(player, tile);
    }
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

    @Override
    public void manageSkipExtraPick() throws GameException {
        this.currentState.manageSkipExtraPick();
    }

    @Override
    public void manageSkipTurn() throws GameException {
        this.currentState.manageSkipTurn(getCurrentPlayer());
    }

    @Override
    public boolean isLobbyFull() {
        return players.size() == numPlayers;
    }
    @Override
    public boolean isNicknameTaken(String nickname) {
        for (PlayerInterface player : players) {
            if (player.getNickname().equals(nickname))
                return true;
        }
        return false;
    }
    @Override
    public boolean isTotemTaken(Totem totem){
        for (PlayerInterface p: players){
            if (p.getTotem() == totem)
                return true;
        }
        return false;
    }
    @Override
    public String getCurrentPlayerByNickname(){
        return currentPlayer.getNickname();
    }
    @Override
    public int getId() {
        return id;
    }


    //************************ SETTERS ******************************

    public void setPlayersOrder(ArrayList<PlayerInterface> playersOrder){
        this.playersOrder = playersOrder;
    }
    public void setCurrentPlayer(int currentPlayerIndex) {
        currentPlayer = playersOrder.get(currentPlayerIndex);
    }
    public void setCurrentEra(Era newEra) {
        currentEra = newEra;
    }
    public void incRound() {
        currentRound++;
    }

    //********************* GETTERS **********************
    @Override
    public int getNumPlayers() {
        return numPlayers;
    }

    @Override
    public int getCurrentPlayersNumber() {
        return players.size();
    }

    @Override
    public List<Totem> getAvailableTotems() {
        List<Totem> taken = players.stream()
                .map(PlayerInterface::getTotem)
                .toList();
        return Arrays.stream(Totem.values())
                .filter(t -> !taken.contains(t))
                .toList();
    }

    @Override
    public void end(String nickname) throws GameException {
        notifyObservers(new PlayerQuitEvent(nickname));
        notifyEndOfGameObservers();
    }

    @Override
    public void removeView(VirtualView view) {
        virtualViews.remove(view);
    }

    public CardRowInterface getCardRow(boolean upper) {
        if (upper) { return upperRow;}
        else { return lowerRow; }
    }
    public TurnOrderTileInterface getTurnOrderTile() {
        return turnOrderTile;
    }
    public OfferTrackInterface getOfferTrack() {
        return offerTrack;
    }
    public Era getCurrentEra() {
        return currentEra;
    }
    public int getCurrentRound() {
        return currentRound;
    }
    public ArrayList<PlayerInterface> getPlayers() {
        return players;
    }
    public TribeDeckInterface getTribeDeck() {
        return tribeDeck;
    }
    public BuildingDeckInterface getBuildingDeck() {
        return buildingDeck;
    }
    public PlayerInterface getCurrentPlayer(){
        return currentPlayer;
    }

    //********************** OTHER METHODS CALLED BY STATES *************************
    public void changeState(GameState newState) throws GameException {
        currentState.exit();
        currentState =newState;
        currentState.entry();
    }
    public void addPlayerToList(String nickname, Totem totem, VirtualView virtualView) {
        PlayerInterface p = new Player (nickname, totem);
        virtualViews.add(virtualView);
        players.add(p);
    }

    public void notifyObservers(GameEventInterface event) {
        for (VirtualView v : virtualViews) {
            try {
                event.accept(v);
            }catch (RemoteException e) {
                // gestisci disconnessione client
            }
        }
    }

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

    public PlayerInterface getPlayerByNickname(String nickname) throws PlayerNotFoundException {
        for (PlayerInterface player : players) {
            if (player.getNickname().equals(nickname))
                return player;
        }
        throw new PlayerNotFoundException("Player not found");
    }

    public Optional<PlayerInterface> getPlayerWithExtraPick() {
        for (PlayerInterface p : players) {
            if (p.getTribe().hasAddedValue(MyTribe.AddedValue.EXTRA_PICK)){
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    public void setCurrentPlayer(PlayerInterface p) {
        this.currentPlayer = p;
    }

    public void notifyEndOfGameObservers() {
        for (EndOfGameObserver o : endOfGameObservers) {
            o.onEndOfGame(id);
        }
    }

    public ArrayList<PlayerInterface> getPlayersOrder() {
        return playersOrder;
    }
    public LeaderboardService getLeaderboardService() {
        return leaderboardService;
    }
}