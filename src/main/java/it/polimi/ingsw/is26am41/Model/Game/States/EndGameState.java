package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEndedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;

import java.util.HashMap;
import java.util.Map;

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

        // map with final PP scores updated
        Map<String, Integer> finalScores = new HashMap<>();
        context.getPlayers().forEach(p ->
                finalScores.put(p.getNickname(), p.getPP())
        );
        Map<String, Integer> finalFood = new HashMap<>();
        context.getPlayers().forEach(p ->
                finalFood.put(p.getNickname(), p.getFood())
        );

        context.notifyObservers(new GameEndedEvent(context.getId(), finalScores, finalFood));
        context.notifyEndOfGameObservers();
    }
}
