package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEventInterface;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameStartedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Events.PlayerJoinedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WaitingState extends GameState {

    public WaitingState(Game context) {
        super(context);
    }

    @Override
    public void addPlayer(String nickname, Totem totem) throws JoinGameException {

        //add player to player list in game
        context.addPlayerToList(nickname, totem);

        // event 1: send notification that a player joined the game
        context.notifyObservers(new PlayerJoinedEvent(nickname, totem));

        //if the right number of players has been reached, change state
        if (context.isLobbyFull()) {
            context.changeState(new PlaceTotemState(context));
        }

    }


    @Override
   public void exit() {

        context.prepStart();
        //send snapshot initial board
        context.notifyObservers(context.buildSnapshot());

    }

}
