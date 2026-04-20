package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Game.Game;

public class WaitingState extends GameState {

    public WaitingState(Game context) {
        super(context);
    }

    @Override
    public void addPlayer(String nickname, Totem totem) throws JoinGameException {

        //add player to player list in game
        context.addPlayerToList(nickname, totem);
        //if the right number of players has been reached, change state
        if (context.isLobbyFull()) {
            context.changeState(new PlaceTotemState(context));
        }

    }

    @Override
   public void exit() {
        context.prepStart();
    }

}
