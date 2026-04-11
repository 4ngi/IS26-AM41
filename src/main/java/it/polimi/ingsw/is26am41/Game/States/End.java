package it.polimi.ingsw.is26am41.Game.States;

import it.polimi.ingsw.is26am41.Cards.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Game.Game;

public class End extends GameState {

    public End(Game context) {
        super(context);
    }

    @Override
    public void entry() {

        //add end-of-game prestige points to every player
        context.getPlayers().forEach(player -> {player.addPP(player.getTribe().getFinalPP());});

        //effetti edifici di fine partita
        //context.getPlayers().forEach(p -> {p.getTribe().getBuildings().forEach(building -> {building.onEndGame(p);});});
    }
}
