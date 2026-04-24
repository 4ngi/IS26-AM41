package it.polimi.ingsw.is26am41.Client.CModel;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Game.Events.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.CardAcquiredDTO;
import it.polimi.ingsw.is26am41.View.ModelObserver;

import java.io.Serializable;
import java.util.ArrayList;

public class  ClientModel implements ClientModelInterface, Serializable {

    // ======================= PUBLIC INFO =======================
    private final ArrayList<ClientBoard.ClientTurnOrderSlot>  turnOrderTile;
    private final ArrayList<ClientBoard.ClientOfferTile> offerTrack;
    private ClientCardRow upperRow;
    private ClientCardRow lowerRow;
    private final ArrayList<ClientPlayer> players;
    private final int numPlayers;
    private ClientPlayer currentPlayer;
    private int currentRound;
    private Era currentEra;
    //private boolean lastDeckCardEraIsCurrent;
    private final ArrayList<ModelObserver> observers = new ArrayList<>();

    // constructor
    public ClientModel( ) {
        turnOrderTile = new ArrayList<>();
        offerTrack = new ArrayList<>();
        players = new ArrayList<>();
        numPlayers = 0;
        currentRound = 0;
        currentEra = null;
        //lastDeckCardEraIsCurrent = false;
    }

    //observer handling
    public void registerObserver(ModelObserver observer) {
        observers.add(observer);
    }
    //notify observers
    public void update() {
        for (ModelObserver observer : observers) {
            observer.update();
        }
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

    public ArrayList<ClientBoard.ClientTurnOrderSlot> getTurnOrderTile() {
        return turnOrderTile;
    }
    public ArrayList<ClientBoard.ClientOfferTile> getOfferTrack() {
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
    private ClientBoard.ClientOfferTile getOfferTileByPlayer(ClientPlayer p) {
        return offerTrack.stream()
                .filter(t -> t.isBusy() && p.equals(t.getPlayer()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No offer tile found for player: " + p.getNickname()));
    }

    // visits implementation
    public void visit(GameStartedEvent e) {
        // da implementare quando finisci snapshot
        // Qui estrai tutto dal GameSnapshotDTO

        // Svuoti e riempi i player

        // Imposti il current player

        // Inizializzi Board e CardRows usando i DTO del snapshot...
    }

    public void visit(PlayerJoinedEvent e) {
        // add player to lobby
        ClientPlayer newPlayer = new ClientPlayer(e.nickname(), e.totem());
        this.players.add(newPlayer);
    }

    public void visit(TotemPlacedEvent e) {
        ClientPlayer p = getPlayer(e.playerNickname());

        //free the slot the player was in before
        if (e.clearedSlot() != null) {
            turnOrderTile.get(e.clearedSlot().slotPosition()).clearOrderSlot();
        }

        //occupy OfferTile
        char letter = e.occupiedTile().tileLetter();
        for (ClientBoard.ClientOfferTile tile : offerTrack) {
            if (tile.getId() == letter) {
                tile.setPlayer(p);
                // Aggiorna anche i pick rimanenti presi dal DTO
                break;
            }
        }
    }

    public void visit(FoodBonusPickedEvent e) {
        ClientPlayer p = getPlayer(e.playerNickname());

        // add food to player
        p.addFood(e.foodGained());

        // free OfferTile
        getOfferTileByPlayer(p).clearOfferTile();

        // place player on new turn order slot
        ClientBoard.ClientTurnOrderSlot slot = turnOrderTile.get(e.slotSet().slotPosition());
        slot.setPlayer(p);
    }

    public void visit(CardPickedEvent e) {
//        ClientPlayer p = getPlayer(e.playerNickname());
//            // remove cards from visible row
//            upperRow.removeCardById(cardDTO.cardId());
//            lowerRow.removeCardById(cardDTO.cardId());
//
//            // La aggiungiamo alla tribù del giocatore usando il repo locale
//            if (cardDTO.cardId() >= 96 &&  cardDTO.cardId() <= 114) {
//                ClientBuilding b = ClientCardRepo.getBuilding(cardDTO.cardId());
//                p.getTribe().addBuilding(b);
//            } else if (cardDTO.cardId() < 96){
//                ClientCardRow.ClientCharacter character = ClientCardRepo.getCharacter(cardDTO.cardId());
//                character.addToTribe(p);
//            }

    }

    public void visit(TurnChangedEvent e) {
        this.currentPlayer = getPlayer(e.nextPlayerNickname());
    }

    // TODO da capire ancora se viene passato un valore da aggiungere o il totale
    public void visit(ScoreUpdatedEvent e) {
        for (ClientPlayer p : players) {
            if (e.scores().containsKey(p.getNickname())) {
                p.setPP(e.scores().get(p.getNickname()));
            }
        }
    }

//    // TODO da capire ancora se viene passato un valore da aggiungere o il totale
//    public void visit(GameEndedEvent e) {
//        for (ClientPlayer p : players) {
//            if (e.finalScores().containsKey(p.getNickname())) {
//                p.setPP(e.finalScores().get(p.getNickname()));
//            }
//        }
//    }

    public void visit (EndOfTurnEvent e){
//        // free OfferTile
//        getOfferTileByPlayer(p).clearOfferTile();
//
//        //place player on new slot
//        ClientBoard.ClientTurnOrderSlot slot = turnOrderTile.get(e.slotSet().slotPosition());
//        slot.setPlayer(p);
    }

    @Override
    public void visit(RowsUpdatedEvent e) {}

    // --- HELPER METODO ---
    private ClientPlayer getPlayer(String nickname) {
        for (ClientPlayer p : players) {
            if (p.getNickname().equals(nickname)) return p;
        }
        throw new IllegalArgumentException("Player not found in ClientModel: " + nickname);
    }
}
