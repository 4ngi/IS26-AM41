package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Game.Events.CardPickedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.CardAcquiredDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.SlotSetDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.TileFreedDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.EndOfTurnEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.FoodBonusPickedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.TurnChangedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class PickCardState extends GameState {

    private record FoodAndPP (int food, int pp){};

    public PickCardState(Game context) {
        super(context);
    }

    @Override
    public void entry() throws GameException {
        //initialize players order from offer track
        initOrder();

        //initialize remaining picks
        context.getOfferTrack().initPicks();

        //apply first tile food bonus
        applyFirstTileFoodBonus();

        //notify that the new current player can pick a card if cards available
        if (!autoSkipNeeded()) {
            context.notifyObservers(new TurnChangedEvent(
                    context.getCurrentPlayer().getNickname(), "pick card"
            ));
        }
        else autoSkip();
    }



    @Override
    void advanceOrTransition(String requiredAction, GameState nextState) throws GameException {
        currentPlayerIndex++;
        System.out.println("advanceOrTransition: index=" + currentPlayerIndex + " numPlayers=" + context.getNumPlayers());
        if (currentPlayerIndex >= context.getNumPlayers()) {
            System.out.println("Transitioning to " + nextState.getClass().getSimpleName());
            context.changeState(nextState);
        } else {
            context.setCurrentPlayer(currentPlayerIndex);
            if (!autoSkipNeeded()) {
                context.notifyObservers(new TurnChangedEvent(
                        context.getCurrentPlayer().getNickname(), requiredAction
                ));
            }
            else autoSkip();
        }
    }

    private boolean autoSkipNeeded() {
        PlayerInterface player = context.getCurrentPlayer();
        OfferTileInterface offerTile = context.getOfferTrack().getTileByPlayer(player);

        boolean canPickUpper = offerTile.getRemainingPicks(true) > 0;
        boolean canPickLower = offerTile.getRemainingPicks(false) > 0;

        boolean upperHasCards = canPickUpper && (hasPickableCharacters(context.getCardRow(true)) || hasAffordableBuildings(context.getCardRow(true), player));
        boolean lowerHasCards = canPickLower && (hasPickableCharacters(context.getCardRow(false)) || hasAffordableBuildings(context.getCardRow(false), player));

        return !upperHasCards && !lowerHasCards;
    }

    private void autoSkip() throws GameException{
        PlayerInterface player = context.getCurrentPlayer();
        OfferTileInterface offerTile = context.getOfferTrack().getTileByPlayer(player);

        performSkipAction(player, offerTile);
    }

    private void performSkipAction(PlayerInterface player, OfferTileInterface offerTile) throws GameException {
        FoodAndPP prev = saveFoodAndPP(player);
        endTurnOf(player);
        FoodAndPP delta = computeFoodAndPPDelta(player, prev);
        notifyTurnEnded(player, offerTile, delta);
        newPlayerOrState();
    }


    public void managePickCard(PlayerInterface player, Pickable card, CardRowInterface row) throws GameException {

        //get offer tile of the player
        OfferTileInterface offerTile = context.getOfferTrack().getTileByPlayer(player);

        //check that the player has remaining picks in this row
        if (offerTile.getRemainingPicks(row.isUpperRow()) <= 0){
            throw new PickCardException("You cannot pick a card from this row");
        }

        //move the card and do all related tasks
        executePick(player, card, row, offerTile);

        //notify observers that the action has been handled
        notifyCardPicked(player, card, row, offerTile);

        //if the player's turn is over
        if (autoSkipNeeded()) {
            //save player's previous amount of food and pp
            performSkipAction(player, offerTile);
        }

    }

    public void endTurnOf(PlayerInterface player) throws GameException {
        //get current offer tile of player
        OfferTileInterface offerTile = context.getOfferTrack().getTileByPlayer(player);

        //move totem back to turn order tile
        offerTile.clearOfferTile();
        TurnOrderSlotInterface slot = context.getTurnOrderTile().setInFirstFreeSlot(player);
        player.getTribe().setCurrentSlot(slot);

        //give or take from the player the food corresponding to their slot
        if (slot.getHam() > 0 || player.getFood() > 0)
            player.addFood(slot.getHam());

            //if the slot has negative food and player doesn't have any, subtract pp
        else player.addPP(slot.getPP());
    }

    private FoodAndPP computeFoodAndPPDelta(PlayerInterface player, FoodAndPP prev) {
        return new FoodAndPP(player.getFood() - prev.food, player.getPP() - prev.pp);
    }
    private FoodAndPP saveFoodAndPP(PlayerInterface player) {
        int prevFood = player.getFood();
        int prevPP = player.getPP();
        return new FoodAndPP(prevFood, prevPP);
    }

    private void notifyTurnEnded(PlayerInterface player, OfferTileInterface offerTile, FoodAndPP delta) throws GameException {
        //get player's slot
        TurnOrderSlotInterface slot = context.getTurnOrderTile().getSlotByPlayer(player);

        //create DTOs
        SlotSetDTO slotDto = new SlotSetDTO(player.getNickname(), slot.getPosition(),
                player.getFood(), player.getPP(), delta.food, delta.pp);
        TileFreedDTO tileDto = new TileFreedDTO(offerTile.getId());

        //notify observers
        context.notifyObservers(new EndOfTurnEvent(slotDto, tileDto));
    }
    private void notifyCardPicked(PlayerInterface player, Pickable card, CardRowInterface row, OfferTileInterface offerTile) {

        CardAcquiredDTO cardAcquired = new CardAcquiredDTO(card.getId());

        context.notifyObservers(new CardPickedEvent(
                player.getNickname(),
                cardAcquired,
                player.getFood(),
                player.getPP(),
                offerTile.getRemainingPicks(true),
                offerTile.getRemainingPicks(false),
                row.isUpperRow()
        ));
    }

    private void executePick(PlayerInterface player, Pickable card, CardRowInterface row, OfferTileInterface offerTile) throws PickCardException {
        //add selected card to player's tribe
        card.addToTribe(player);

        //remove selected card from row
        card.removeFromRow(row);

        //decrement remaining picks in offer tile
        offerTile.registerPick(row.isUpperRow());

        //use OnCardAdded effect of the player's buildings
        for (BuildingInterface b : player.getTribe().getBuildings()) {
            b.onCardAdded(player);
        }

        //if the row is now empty, next players won't be able to pick from it
        if (row.isEmpty()) {
            context.getOfferTrack().clearRemainingPicks(row.isUpperRow());
        }
    }
    private void applyFirstTileFoodBonus() throws GameException {
        OfferTileInterface first = context.getOfferTrack().getTilesInOrder().getFirst();

        if (first.isBusy() && first.isHam()) {
            resolveFirstTileFoodBonus(first);
            currentPlayerIndex++;
            context.setCurrentPlayer(currentPlayerIndex);
        }
    }
    private void resolveFirstTileFoodBonus(OfferTileInterface first) throws GameException {

        PlayerInterface p = first.getPlayer();

        int foodBefore = p.getFood();
        int ppBefore = p.getPP();

        // Give the player the food bonus
        p.addFood(3);
        endTurnOf(p);

        int foodDelta = p.getFood() - foodBefore;
        int ppDelta = p.getPP() - ppBefore;

        TurnOrderSlotInterface slot = context.getTurnOrderTile().getSlotByPlayer(p);

        TileFreedDTO freedTile = new TileFreedDTO(first.getId());
        SlotSetDTO slotSet = new SlotSetDTO(
                p.getNickname(),
                slot.getPosition(),
                p.getFood(),
                p.getPP(),
                foodDelta,
                ppDelta
        );

        context.notifyObservers(new FoodBonusPickedEvent(
                p.getNickname(),
                3,
                freedTile,
                slotSet
        ));
    }

    private void initOrder() {
        context.setPlayersOrder(context.getOfferTrack().getOrder());
        currentPlayerIndex = 0;
        context.setCurrentPlayer(currentPlayerIndex);
    }

    private void newPlayerOrState() throws GameException {
        GameState next = context.getPlayerWithExtraPick()
                .map(p -> (GameState) new ExtraPickState(context, p))
                .orElse(new ResolutionState(context));

        advanceOrTransition("pick card", next);
    }

    @Override
    public void manageSkipTurn(PlayerInterface player) throws GameException {
        OfferTileInterface offerTile = context.getOfferTrack().getTileByPlayer(player);

        if (!autoSkipNeeded())
            throw new PickCardException("You still have cards to pick");
        autoSkip();
    }

    private boolean hasPickableCharacters(CardRowInterface row) {
        // un carattere è "pescabile obbligatorio"; i building no (caso 2)
        return !row.getCharacterRow().isEmpty();
    }

    private boolean hasAffordableBuildings(CardRowInterface row, PlayerInterface player) {
        int discount = player.getTribe().getBuildersDiscount();
        return row.getBuildingRow().stream()
                .anyMatch(b -> Math.max(0, b.getFoodCost() - discount) <= player.getFood());
    }
}
