package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlayerNotFoundException;
import it.polimi.ingsw.is26am41.Model.Game.Events.CardPickedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.CardAcquiredDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotSetDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileFreedDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.EndOfTurnEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.TurnChangedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.Optional;


public class PickCardState extends GameState {
    int currentPlayerIndex;

    public PickCardState(Game context) {
        super(context);
    }

    @Override
    public void entry() throws GameException {
        //get players' order from offer track
        context.setPlayersOrder(context.getOfferTrack().getOrder());
        currentPlayerIndex = 0;
        context.setCurrentPlayer(currentPlayerIndex);

        //initialize remaining picks
        context.getOfferTrack().initPicks();

        //apply first tile food bonus, returns true if there was a player on the food tile
        if (context.resolveFirstTileFoodBonus()){
            //go to next player
            currentPlayerIndex++;
            context.setCurrentPlayer(currentPlayerIndex);
        }
        context.notifyObservers(new TurnChangedEvent(
                context.getCurrentPlayer().getNickname(), "pick card"
        ));
    }


    @Override
    public void managePickCard(PlayerInterface player, Pickable card, CardRowInterface row) throws GameException {

        OfferTileInterface offerTile = context.getOfferTrack().getTileByPlayer(player);


        //check that the player can pick from this row
        if (offerTile.getRemainingPicks(row.isUpperRow()) <= 0){
            throw new PickCardException("You cannot pick a card from this row");
        }

        card.addToTribe(player);

        //remove the card from the row
        card.removeFromRow(row);
        //decrement remaining picks in offer tile
        offerTile.registerPick(row.isUpperRow());

        //use OnCardAdded effect of the player's buildings
        for (BuildingInterface b : player.getTribe().getBuildings()) {
            b.onCardAdded(player);
        }

        CardAcquiredDTO cardAcquired = new CardAcquiredDTO(card.getId());
        context.notifyObservers(new CardPickedEvent(
                player.getNickname(),
                cardAcquired,
                player.getFood(),
                player.getPP(),
                offerTile.getRemainingPicks(true),
                offerTile.getRemainingPicks(false)
        ));


        //if the row is now empty, next players won't be able to pick from it
        if (row.isEmpty()) {
            context.getOfferTrack().clearRemainingPicks(row.isUpperRow());
        }

        //if the player's turn is over
        if (offerTile.isDone()) {
            int foodBefore = player.getFood();
            int ppBefore = player.getPP();

            context.endTurnOf(player);

            // calc food delta for SlotSetDTO
            int foodDelta = player.getFood() - foodBefore;
            int ppDelta = player.getPP() - ppBefore;

            TurnOrderSlotInterface tSlot = context.getTurnOrderTile().getSlotByPlayer(player);
            SlotSetDTO slot = new SlotSetDTO(player.getNickname(), tSlot.getPosition(),
                    player.getFood(), player.getPP(), foodDelta, ppDelta);
            TileFreedDTO tile = new TileFreedDTO(offerTile.getId());
            // if last picked card
            boolean isLast = (currentPlayerIndex + 1) >= context.getNumPlayers();
            context.notifyObservers(new EndOfTurnEvent(slot, tile, isLast));

            currentPlayerIndex++;

            if (currentPlayerIndex >= context.getNumPlayers()) {
                //if there's a player with extra pick go to extra pick state
                Optional<PlayerInterface> playerWithExtraPick = context.getPlayerWithExtraPick();
                if (playerWithExtraPick.isPresent()) {
                    context.changeState(new ExtraPickState(context, playerWithExtraPick.get()));
                }
                else {
                    context.changeState(new ResolutionState(context));
                }
            } else {
                context.setCurrentPlayer(currentPlayerIndex);
                context.notifyObservers(new TurnChangedEvent(
                        context.getCurrentPlayer().getNickname(), "pick card"
                ));
            }
        }

    }

}
