package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Game.Game;

public class EndGameState extends GameState {

    public EndGameState(Game context) {
        super(context);
    }

    @Override
    public void entry() {

        //effetti edifici di fine partita
        context.getPlayers().forEach(p ->
                p.getTribe().getBuildings().forEach(b -> b.onEndGame(p))
        );

        //add end-of-game prestige points to every player
        context.getPlayers().forEach(player -> {player.addPP(player.getTribe().getFinalPP());});
    }
}
