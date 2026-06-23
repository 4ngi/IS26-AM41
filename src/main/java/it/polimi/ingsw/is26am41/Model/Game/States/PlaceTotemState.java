package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotClearedDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileBusyDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.TotemPlacedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.TurnChangedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**
 * Represents the game state in which players place their totems on offer tiles.
 */
public class PlaceTotemState extends GameState {

    /**
     * Creates the state responsible for the totem-placement phase.
     *
     * @param context the game context
     */
    public PlaceTotemState(Game context) {
        super(context);
    }

    /**
     * Initializes the placement phase by setting the player order and notifying the first player.
     */
    @Override
    public void entry() {

        // is this the first round?
        boolean isFirst = context.getCurrentRound() == 1;

        //initialize players order from turn order tile
        initOrder();

        //notify that the new current player can place their totem
        context.notifyObservers(new TurnChangedEvent(
                context.getCurrentPlayer().getNickname(), "place totem", isFirst
        ));
    }

    /**
     * Handles a player's request to place a totem on an available offer tile.
     *
     * @param player the player placing the totem
     * @param tile the selected offer tile
     * @throws GameException if the tile is already occupied or the action cannot be completed
     */
    @Override
    public void managePlaceTotem(PlayerInterface player, OfferTileInterface tile) throws GameException {

        if (tile.isBusy()) {throw new PlaceTotemException("This offer tile is already occupied.");}

        //get current slot and slot position of the player
        TurnOrderSlotInterface slot = context.getTurnOrderTile().getSlotByPlayer(player);
        int slotPosition = slot.getPosition();

        //move the totem and do all related tasks
        executePlacement(player, tile, slot);

        //notify observers that the action has been handled
        notifyTotemPlaced(player, tile, slotPosition);

        //either go to next player, or start picking cards
        advanceOrTransition("place totem", new PickCardState(context));
    }

    /**
     * Moves a player's totem from the turn-order slot to the selected offer tile.
     *
     * @param player the player whose totem is moved
     * @param tile the selected offer tile
     * @param slot the player's current turn-order slot
     */
    private static void executePlacement(PlayerInterface player, OfferTileInterface tile, TurnOrderSlotInterface slot) {
        //remove player from current slot
        slot.clearOrderSlot();

        //add player to selected offer tile
        tile.setPlayer(player);
    }
    /**
     * Notifies observers that a player has placed a totem on an offer tile.
     *
     * @param player the player who placed the totem
     * @param tile the offer tile occupied by the player
     * @param slotPosition the previous position in the turn-order tile
     */
    private void notifyTotemPlaced(PlayerInterface player, OfferTileInterface tile, int slotPosition) {
        //create DTOs
        SlotClearedDTO clearedSlot = new SlotClearedDTO(player.getNickname(), slotPosition);
        TileBusyDTO busyTile = new TileBusyDTO(tile.getId(), player.getNickname());

        //send TotemPlacedEvent
        context.notifyObservers(new TotemPlacedEvent(
                player.getNickname(), clearedSlot, busyTile
        ));
    }
    /**
     * Initializes the player order from the turn-order tile and selects the first player.
     */
    private void initOrder() {
        context.setPlayersOrder(context.getTurnOrderTile().getOrder());
        currentPlayerIndex = 0;
        context.setCurrentPlayer(currentPlayerIndex);
    }
}
