package it.polimi.ingsw.is26am41.Game;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Board.OfferTile;
import it.polimi.ingsw.is26am41.Board.OfferTrack;
import it.polimi.ingsw.is26am41.Board.TurnOrderTile;
import it.polimi.ingsw.is26am41.Cards.*;
import it.polimi.ingsw.is26am41.Game.States.GameState;
import it.polimi.ingsw.is26am41.Game.States.WaitForPlayers;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import it.polimi.ingsw.is26am41.Util.BoardFactory;
import it.polimi.ingsw.is26am41.Util.BoardFactoryInterface;
import it.polimi.ingsw.is26am41.Util.CardRepository;
import it.polimi.ingsw.is26am41.Util.Observer;

import java.util.ArrayList;

public class Game {

    private TurnOrderTile turnOrderTile;
    private OfferTrack offerTrack;
    private CardRow upperRow;
    private CardRow lowerRow;
    private BuildingDeck buildingDeck;
    private TribeDeckInterface tribeDeck;
    private ArrayList<Player>  players;

    public GameState currentState;
    private int numPlayers;
    private ArrayList<Player> playersOrder;
    private Player currentPlayer;
    private int currentRound;
    private Era currentEra;
    private ArrayList<Observer> observers;
    private GameView gameView;

    //public methods called by controller or view

    public void addObserver(Observer observer){}

    public Game (int numPlayers, String nickname, BoardFactoryInterface factory, CardRepository cardRepository){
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

    public void addPlayer(String nickname, Totem totem){
        this.currentState.addPlayer(nickname, totem);
    }
    public void managePickTotem(Player player, OfferTile tile){
        this.currentState.managePlaceTotem(player, tile);
    }
    public void managePickCard(Player player, Pickable card, CardRow row){
        this.currentState.managePickCard(player, card, row);
    }


    //private methods
    private GameView getGameView(){return gameView;}

    //public methods called by currentState
    public void setPlayersOrder(ArrayList<Player> playersOrder){}
    public void changeState(GameState newState){
        currentState.exit();
        currentState =newState;
        currentState.entry();
    }
    public void addPlayerToList(String nickname, Totem totem) {
        Player player = new Player (nickname, totem);
        players.add(player);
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
    public BuildingDeck getBuildingDeck() {
        return buildingDeck;
    }
    public void notifyObservers(){}

    public TurnOrderTile getTurnOrderTile() {
        return turnOrderTile;
    }

    public void incRound() {
        currentRound++;
    }

    public OfferTrack getOfferTrack() {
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

    public ArrayList<Player> getPlayers() {
        return players;
    }
}
