package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Game.Events.PlayerJoinedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

public class WaitingState extends GameState {

    public WaitingState(Game context) {
        super(context);
    }

    @Override
    public void addPlayer(String nickname, Totem totem, VirtualView virtualView) throws GameException {

        //add player to players list in game
        context.addPlayerToList(nickname, totem, virtualView);

        //notify that a player joined the game
        context.notifyObservers(new PlayerJoinedEvent(nickname, totem, context.getNumPlayers() - context.getPlayers().size()));

        //if the correct number of players has been reached, change state
        if (context.isLobbyFull()) {
            context.changeState(new PlaceTotemState(context));
        }

    }


    @Override
    public void exit() throws GameException {
        //build the board to start the game
        context.prepStart();
        //next round
        context.incRound();
        //send snapshot of initial board
        context.notifyObservers(context.buildSnapshot());
    }
}
