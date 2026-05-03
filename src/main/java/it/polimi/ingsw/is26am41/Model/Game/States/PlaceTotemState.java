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

public class PlaceTotemState extends GameState {

    private int currentPlayerIndex;

    public PlaceTotemState(Game context) {
        super(context);
    }

    @Override
    public void entry() {
        //next round
        context.incRound();
        //initialize players order if it's not the first round
        if (context.getCurrentRound() > 1) {context.setPlayersOrder(context.getTurnOrderTile().getOrder());}

        currentPlayerIndex = 0;
        context.setCurrentPlayer(currentPlayerIndex);

        // first round: different event
        if (context.getCurrentRound() == 1) {
            context.notifyObservers(new TurnChangedEvent(
                    context.getCurrentPlayer().getNickname(), "place totem", true // ← isFirst
            ));
        } else {
            context.notifyObservers(new TurnChangedEvent(
                    context.getCurrentPlayer().getNickname(), "place totem", false
            ));
        }
    }

    @Override
    public void managePlaceTotem(PlayerInterface player, OfferTileInterface tile) throws GameException {

        if (tile.isBusy()) {
            throw new PlaceTotemException("This offer tile is already occupied.");
        }

        //remove player from slot in turn order tile
        TurnOrderSlotInterface slot = context.getTurnOrderTile().getSlotByPlayer(player);
        int slotPosition = slot.getPosition();
        slot.clearOrderSlot();
        //add player to offer tile
        tile.setPlayer(player);
        //create DTO
        SlotClearedDTO clearedSlot = new SlotClearedDTO(player.getNickname(), slotPosition);
        TileBusyDTO busyTile = new TileBusyDTO(tile.getId(), player.getNickname());

        // notifica TotemPlacedEvent
        context.notifyObservers(new TotemPlacedEvent(
                player.getNickname(), clearedSlot, busyTile
        ));

        //next player
        currentPlayerIndex++;
        if (currentPlayerIndex >= context.getNumPlayers()) {
            context.changeState(new PickCardState(context));
        } else {
            context.setCurrentPlayer(currentPlayerIndex); // ← setCurrentPlayer
            context.notifyObservers(new TurnChangedEvent(
                    context.getCurrentPlayer().getNickname(), "place totem"
            ));
        }
    }
}
