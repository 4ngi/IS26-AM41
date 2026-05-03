package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Game.Events.CardPickedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.DeltaDTO.CardAcquiredDTO;
import it.polimi.ingsw.is26am41.Model.Game.Events.SkippedExtraPickEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.TurnChangedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public class ExtraPickState extends GameState {

    PlayerInterface playerWithExtraPick;

    public ExtraPickState(Game context, PlayerInterface playerWithExtraPick) {
        super(context);
        this.playerWithExtraPick = playerWithExtraPick;
    }

    @Override
    public void entry(){
        //set player with extra pick as current player
        context.setCurrentPlayer(playerWithExtraPick);
        context.notifyObservers(new TurnChangedEvent(playerWithExtraPick.getNickname(), "pick extra card"));
    }

    @Override
    public void managePickCard(PlayerInterface player, Pickable card, CardRowInterface row) throws GameException {

        if (!player.equals(this.playerWithExtraPick)) {
            throw new PickCardException("It's not your turn.");
        }
        if (!row.isUpperRow()) {
            throw new PickCardException("Extra pick is only allowed from the upper row.");
        }

        card.addToTribe(player);
        card.removeFromRow(row);

        for (BuildingInterface b : player.getTribe().getBuildings()) {
            b.onCardAdded(player);
        }

        context.notifyObservers(new CardPickedEvent(
                player.getNickname(),
                new CardAcquiredDTO(card.getId()),
                player.getFood(),
                player.getPP(),
                0,
                0,
                true
        ));
        //always go to resolution after 1 pick
        context.changeState(new ResolutionState(context));
    }

        @Override
    public void manageSkipExtraPick() throws GameException {
            context.notifyObservers(new SkippedExtraPickEvent(playerWithExtraPick.getNickname()));
            context.changeState(new ResolutionState(context));
    }
}
