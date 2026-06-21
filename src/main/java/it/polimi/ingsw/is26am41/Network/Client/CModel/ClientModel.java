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
    public void registerObserver(ModelObserver observer) {
        this.observer =  observer;
    }

    // ==================== GETTERS ====================
    public String getCurrentPlayerByNickname(){
        return currentPlayer.getNickname();
    }
    public int getNumPlayers() {
        return numPlayers;
    }
    public ClientCardRow getCardRow(boolean upper) {
        if (upper) { return upperRow;}
        else { return lowerRow; }
    }

    public ClientTurnOrderTile getTurnOrderTile() {
        return turnOrderTile;
    }
    public ArrayList<ClientOfferTile> getOfferTrack() {
        return offerTrack;
    }
    public Era getCurrentEra() {
        return currentEra;
    }
    public int getCurrentRound() {
        return currentRound;
    }
    public ArrayList<ClientPlayer> getPlayers() {
        return players;
    }
    public ClientPlayer getCurrentPlayer(){
        return currentPlayer;
    }
    public ClientOfferTile getTileByPlayer(ClientPlayer p) {
        for (ClientOfferTile tile : offerTrack) {
            if (tile.isBusy() && p.equals(tile.getPlayer())) {
                return tile;
            }
        }
        throw new IllegalArgumentException("No tile found for totem: " + p);
    }

    // visits implementation
    public void visit(GameCreatedEvent e) {
        //players.add(new ClientPlayer(e.nicknameFirst(), e.totemFirst()));
        observer.showDelta(e);
    }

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

    public void visit(PlayerJoinedEvent e) {
        observer.showDelta(e);
    }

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
        ClientTurnOrderSlot slot = turnOrderTile.getSlot(e.slotSet().slotPosition());
        slot.setPlayer(p);

        // update for food addition / subtraction
        p.setFood(e.slotSet().foodAfter());
        p.setPP(e.slotSet().ppAfter());

        // notify observer
        observer.showDelta(e);
    }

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
        tile.setRemainingPicks(true,  e.upRemainingPicks());
        tile.setRemainingPicks(false, e.downRemainingPicks());

        p.setFood(e.food());
        p.setPP(e.pp());

        // notify observer
        observer.showDelta(e);
    }

    public void visit(TurnChangedEvent e) {
        this.currentPlayer = getPlayerByNickname(e.nextPlayerNickname());

        // notify observer
        observer.showDelta(e);
    }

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
        System.out.println(">>> [MODEL] EndOfTurn " + e.slot().playerNickname()
                + " → setFood=" + e.slot().foodAfter() + " setPP=" + e.slot().ppAfter());

        // notify observer
        observer.showDelta(e);
//        if (e.isLastOfRound()) {
//            // controlla se ci sono eventi da risolvere nella lower row
//            boolean hasEvents = !lowerRow.getEvents().isEmpty()
//                    || !lowerRow.getSustenances().isEmpty();
//
//            observer.showBoard(getCardRow(true), getCardRow(false),
//                    turnOrderTile.getSlots(), getOfferTrack(),
//                    getCurrentEra(), getCurrentRound(),
//                    getCurrentPlayer().getNickname(), getPlayers(), hasEvents);
//        } else {
//            observer.showBoard(getCardRow(true), getCardRow(false),
//                    turnOrderTile.getSlots(), getOfferTrack(),
//                    getCurrentEra(), getCurrentRound(),
//                    getCurrentPlayer().getNickname(), getPlayers(), false);
//        }

    }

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
        System.out.println(">>> [MODEL] RowsUpdated, showBoard con: " +
                players.stream().map(p -> p.getNickname()+" pp="+p.getPP()+" food="+p.getFood()).toList());
        observer.showBoard(getCardRow(true), getCardRow(false),
                turnOrderTile.getSlots(), getOfferTrack(),
                getCurrentEra(), getCurrentRound(),
                getCurrentPlayer().getNickname(),
                getPlayers(),
                e.nextCardEra());
    }

    // events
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
        System.out.println(">>> [MODEL] dopo evento: " +
                players.stream().map(p -> p.getNickname()+" pp="+p.getPP()+" food="+p.getFood()).toList());
        // notify observer
        observer.showDelta(e);
    }

    @Override
    public void visit(SustenanceResolvedEvent e) {
        e.ppLosses().forEach((nickname, pp) -> getPlayerByNickname(nickname).addPP(pp));
        e.foodLosses().forEach((nickname, food) -> getPlayerByNickname(nickname).addFood(food));
        System.out.println(">>> [MODEL] dopo evento: " +
                players.stream().map(p -> p.getNickname()+" pp="+p.getPP()+" food="+p.getFood()).toList());
        // notify observer
        observer.showDelta(e);
    }

    @Override
    public void visit(CavePaintingResolvedEvent e) {
        e.ppChanges().forEach((nickname, pp) -> {
            ClientPlayer p = getPlayerByNickname(nickname);
            p.addPP(pp);
            System.out.println(">>> [MODEL] dopo evento: " +
                    players.stream().map(pl -> pl.getNickname()+" pp="+pl.getPP()+" food="+pl.getFood()).toList());
        });
        // notify observer
        observer.showDelta(e);
    }

    @Override
    public void visit(ShamanicRitualResolvedEvent e) {
        e.winners().forEach((nickname, pp) -> getPlayerByNickname(nickname).addPP(pp));
        e.losers().forEach((nickname, pp) -> getPlayerByNickname(nickname).addPP(pp));
        System.out.println(">>> [MODEL] dopo evento: " +
                players.stream().map(p -> p.getNickname()+" pp="+p.getPP()+" food="+p.getFood()).toList());
        // notify observer
        observer.showDelta(e);
    }

    @Override
    public void notifyError(GameException e) {
        observer.onError(e);
    }

    @Override
    public void visit(PlayerQuitEvent e) {
        observer.showDelta(e);
        reset();
    }

    @Override
    public void visit(SkippedExtraPickEvent e) {
        observer.showDelta(e);
    }
    @Override
    public void visit(GameListEvent e) {observer.showEntry(e.games(), e.silent());}
    @Override
    public void visit(LeaderboardEvent e) {
        observer.showDelta(e);
    }

    @Override
    public void notifyConnectionLost() {
        observer.onConnectionLost();
    }

    // --- HELPER METODO ---
    private ClientPlayer getPlayerByNickname(String nickname) {
        for (ClientPlayer p : players) {
            if (p.getNickname().equals(nickname)) return p;
        }
        throw new IllegalArgumentException("Player not found in ClientModel: " + nickname);
    }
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
