package it.polimi.ingsw.is26am41.Game;

import it.polimi.ingsw.is26am41.Board.*;
import it.polimi.ingsw.is26am41.Cards.*;
import it.polimi.ingsw.is26am41.Game.States.GameState;
import it.polimi.ingsw.is26am41.Game.States.WaitForPlayers;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Player.Totem;
import it.polimi.ingsw.is26am41.Util.BoardFactoryInterface;
import it.polimi.ingsw.is26am41.Util.CardRepositoryInterface;
import it.polimi.ingsw.is26am41.Util.Observer;

import java.util.ArrayList;
import java.util.List;

public class Game implements GameInterface {

    private TurnOrderTileInterface turnOrderTile;
    private OfferTrackInterface offerTrack;
    private CardRow upperRow;
    private CardRow lowerRow;
    private BuildingDeckInterface buildingDeck;
    private TribeDeckInterface tribeDeck;
    private ArrayList<PlayerInterface> players;

    public GameState currentState;
    private int numPlayers;
    private ArrayList<PlayerInterface> playersOrder;
    private PlayerInterface currentPlayer;
    private int currentRound;
    private Era currentEra;
    private ArrayList<Observer> observers;
    private GameView gameView;

    //public methods called by controller or view

    @Override
    public void addObserver(Observer observer){}

    public Game (int numPlayers, String nickname, BoardFactoryInterface factory, CardRepositoryInterface cardRepositoryInterface){
        this.turnOrderTile = factory.buildTurnOrderTile(numPlayers);
        this.offerTrack = factory.buildOfferTrack(numPlayers);
        this.buildingDeck = factory.buildBuildingDeck(numPlayers);
        this.tribeDeck = factory.buildTribeDeck(numPlayers);
        this.upperRow = new CardRow(true);
        this.lowerRow = new CardRow(false);
        this.players = new ArrayList<>();

        this.currentState = new WaitForPlayers(this) {};
        this.numPlayers = numPlayers;
        this.playersOrder = new ArrayList<>();
        this.currentRound = 0;
        this.currentEra = Era.FIRST;
    }

    @Override
    public void addPlayer(String nickname, Totem totem){
        this.currentState.addPlayer(nickname, totem);
    }
    @Override
    public void managePickTotem(Player player, OfferTileInterface tile){
        this.currentState.managePlaceTotem(player, tile);
    }
    @Override
    public void managePickCard(Player player, Pickable card, CardRowInterface row){
        this.currentState.managePickCard(player, card, row);
    }


    //public methods called by currentState
    public void setPlayersOrder(ArrayList<PlayerInterface> playersOrder){}
    public void changeState(GameState newState){
        currentState.exit();
        currentState =newState;
        currentState.entry();
    }
    public void addPlayerToList(String nickname, Totem totem) {
        PlayerInterface playerInterface = new Player (nickname, totem);
        players.add(playerInterface);
    }
    public boolean isLobbyFull() {
        return players.size() == numPlayers;
    }
    public int getNumPlayers() {
        return numPlayers;
    }
    public TribeDeckInterface getTribeDeck() {
        return tribeDeck;
    }
    public CardRow getCardRow(boolean upper) {
        if (upper) { return upperRow;}
        else { return lowerRow; }
    }
    public BuildingDeckInterface getBuildingDeck() {
        return buildingDeck;
    }
    public void notifyObservers(){}

    public TurnOrderTileInterface getTurnOrderTile() {
        return turnOrderTile;
    }

    public void incRound() {
        currentRound++;
    }

    public OfferTrackInterface getOfferTrack() {
        return offerTrack;
    }

    public void setCurrentPlayer(int currentPlayerIndex) {
        currentPlayer = playersOrder.get(currentPlayerIndex);
    }

    public Era getCurrentEra() {
        return currentEra;
    }

    public void setCurrentEra(Era newEra) {
        currentEra = newEra;
    }

    public int getCurrentRound() {
        return currentRound;
    }

    public List<PlayerInterface> getPlayers() {
        return players;
    }
}
