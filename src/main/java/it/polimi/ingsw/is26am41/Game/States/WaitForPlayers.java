package it.polimi.ingsw.is26am41.Game.States;

import it.polimi.ingsw.is26am41.Game.Game;
import it.polimi.ingsw.is26am41.Player.Totem;

public class WaitForPlayers extends GameState {

    public WaitForPlayers(Game context) {
        super(context);
    }

    @Override
    public void addPlayer(String nickname, Totem totem) {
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
