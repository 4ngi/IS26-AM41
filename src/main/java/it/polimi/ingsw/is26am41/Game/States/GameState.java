package it.polimi.ingsw.is26am41.Game.States;

import it.polimi.ingsw.is26am41.Game.Game;

public abstract class GameState {
    protected Game context;

    public GameState(Game context){
        this.context = context;
    }

    public void entry(){};
    public void exit(){};
    public void managePlaceTotem(){};
    public void managePickCard(){};
    public void addPlayer(String nickname){};

}
