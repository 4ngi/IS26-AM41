package it.polimi.ingsw.is26am41.Model.Game.States;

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
        //TODO maybe send event turn changed?
    }

    @Override
    public void manageSkipExtraPick(){
        context.changeState(new ResolutionState(context));
        //TODO maybe send event?
    }
}
