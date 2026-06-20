package it.polimi.ingsw.is26am41.Model.Game;

import it.polimi.ingsw.is26am41.BoardFactory.BoardFactory;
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

    /**  sono annasof, i miei amici mi hanno sfruttato, a pochi giorni dalla consegna
    sto lavorando solo io al progetto.
    questo + un messaggio di aiuto, chiunque mi legga,
    sono in via cacca pupù a milano **/

    /**  la mia storia come programmatrice inizia una domenica di Agosto,
     * abitando io in Friuli Venezia Giulia, non potevo andare al mare, il mio asino si era fatto male ad una zampa
     * decisi allora di connettermi a quella che chiamavano tutti 'la rete' e iniziai a scrivere con un certo 'polipetto1312'
     * Era simpatico, o almeno lo credevo allora. Non tutti sanno che nella 'rete' non tutto è come sembra.
     * Polpi (così lo chiamavo io) mi introdusse ai miei primi IDE, iniziai a programmare Basic, per piratare i giochi del mio commodor64.
     * Polpi era un hacker, mi ha rubato i codici delle testate nucleari di mamma e noi siamo finiti in banca rotta.**/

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

    public Game (int id, int numPlayers, String nicknameFirst, Totem totemFirst, VirtualView virtualView, BoardFactory boardFactory, EndOfGameObserver controller, EndOfGameObserver server) throws CreateGameException {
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


    public RowsUpdatedEvent buildRowsUpdatedEvent() {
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
        return new RowsUpdatedEvent(upper, lower, getCurrentEra(), getCurrentRound());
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

     /*public void prepStart() throws GameException {
        //get random order for first turn
        shufflePlayersOrder();
        //set players on turn order tile
        for(PlayerInterface p : playersOrder) {
            turnOrderTile.setInFirstFreeSlot(p);
        }
        //give initial food
        giveInitialFood();
        //initialize rows
        initRows();
    }


    public void giveInitialFood() {
        for (int i = 0; i < playersOrder.size(); i++) {
            int food;
            if (i == 0)           food = 2;
            else if (i <= 2)      food = 3;
            else                  food = 4;
            playersOrder.get(i).addFood(food);
        }
    }
    private void initRows() {

        Lower row must have numPlayers + 1 characters and 0 events
        * Upper row must have numPlayers + 4 tribe cards (pickables or events)
        int lowerTarget = numPlayers +1;
        while (lowerRow.getCharacterCount() < lowerTarget) {
            tribeDeck.drawOne().addToRow(lowerRow);
        }
        //lower row has n+1 characters and an unknown number of events that need to be moved to upper row
        ArrayList<EventInterface> lowerEvents = lowerRow.getEventRow();
        ArrayList<EventInterface> lowerSustenances = lowerRow.getSustenanceRow();

        if (!lowerEvents.isEmpty()) {upperRow.addEvents(lowerEvents);}
        if (!lowerSustenances.isEmpty()) {upperRow.addEvents(lowerSustenances);}

        // remove events from lowerRow
        lowerRow.clearEvents();
        lowerRow.clearSustenances();


        //fill the remaining spots in upperRow
        ArrayList<TribeCardInterface> upTribeCards= tribeDeck.draw(numPlayers + 4 - lowerEvents.size() - lowerSustenances.size());
        upperRow.refill(upTribeCards);

        //get card list from building deck and refill upper row
        ArrayList<BuildingInterface> buildingCards = buildingDeck.revealEra(Era.I);
        upperRow.refillBuildings(buildingCards);
    }

    private void shufflePlayersOrder() {
        ArrayList<PlayerInterface> randomOrder = new ArrayList<>(players);
        Collections.shuffle(randomOrder);
        setPlayersOrder(randomOrder);
    }
    public void resolveFirstTileFoodBonus() throws GameException {
        //if the first tile is a ham tile and if there is a player on it then resolve the action
        OfferTileInterface first = offerTrack.getTilesInOrder().getFirst();
        if (first.isHam() && first.isBusy()){
            PlayerInterface p = first.getPlayer();

            int foodBefore = p.getFood();
            int ppBefore = p.getPP();

            //give him food
            p.addFood(3);
            endTurnOf(p);

            int foodDelta = p.getFood() - foodBefore;
            int ppDelta = p.getPP() - ppBefore;

            TurnOrderSlotInterface slot = turnOrderTile.getSlotByPlayer(p);
            TileFreedDTO freedTile = new TileFreedDTO(first.getId());
            SlotSetDTO slotSet = new SlotSetDTO(p.getNickname(), slot.getPosition(),
                    p.getFood(), p.getPP(),foodDelta, ppDelta);

            notifyObservers(new FoodBonusPickedEvent(
                    p.getNickname(),
                    3,
                    freedTile,
                    slotSet
            ));
        }
    }
    public void endTurnOf(PlayerInterface player) throws GameException {
        //get current offer tile of player
        OfferTileInterface offerTile = offerTrack.getTileByPlayer(player);

        //move totem back to turn order tile
        offerTile.clearOfferTile();
        TurnOrderSlotInterface slot = turnOrderTile.setInFirstFreeSlot(player);
        player.getTribe().setCurrentSlot(slot);

        //give or take from the player the food corresponding to their slot
        if (slot.getHam() > 0 || player.getFood() > 0)
            player.addFood(slot.getHam());

        //if the slot has negative food and player doesn't have any, subtract pp
        else player.addPP(slot.getPP());
    }
    public void resolveEvents() {
        //this method also handles 10th round case: events from both rows need to be resolved

        //get all events from lower row
        ArrayList<EventInterface> eventCards = lowerRow.getEventRow();
        ArrayList<EventInterface> sustenanceCards = lowerRow.getSustenanceRow();
        //if it's the last round, also get all events from upper row
        if(currentRound == 10) {
            eventCards.addAll(upperRow.getEventRow());
            sustenanceCards.addAll(upperRow.getSustenanceRow());
        }

        //sort by era
        eventCards.sort(Comparator.comparing(EventInterface::getEra));
        sustenanceCards.sort(Comparator.comparing(EventInterface::getEra));

        //solve regular events first, then sustenance events
        eventCards.forEach(e -> {
            GameEventInterface result = e.resolveEvent(players);
            notifyObservers(result);
        });
        sustenanceCards.forEach(e -> {
            GameEventInterface result = e.resolveEvent(players);
            notifyObservers(result);
        });
    }
    public void updateRows(ArrayList<TribeCardInterface> newUpperRow) {
        //clear characters and events from lower
        lowerRow.clearLowerRowTribeCards();
        //shift characters and events from upper to lower
        upperRow.shiftRow(lowerRow);
        //refill upper
        upperRow.refill(newUpperRow);
    }
    public void startNewEra(Era newEra) {
        //onUpdate current era attribute
        currentEra = newEra;

        //remove old buildings from lower row
        lowerRow.clearLowerRowBuildings();
        //shift buildings from upper to lower row
        upperRow.shiftBuildings(lowerRow);
        //refill upper row buildings
        ArrayList<BuildingInterface> buildingInterfaces = buildingDeck.revealEra(currentEra);
        upperRow.refillBuildings(buildingInterfaces);
    }
*/
}