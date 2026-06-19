package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Game.Events.GameEndedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EndGameState extends GameState {

    public EndGameState(Game context) {
        super(context);
    }

    @Override
    public void entry() {

        // Apply end-game effects of all buildings.
        context.getPlayers().forEach(player ->
                player.getTribe().getBuildings().forEach(building ->
                        building.onEndGame(player)
                )
        );

        // Add all final prestige points coming from tribe composition.
        context.getPlayers().forEach(player ->
                player.addPP(player.getTribe().getFinalPP())
        );

        Map<String, Integer> finalScores = new HashMap<>();
        Map<String, Integer> finalFood = new HashMap<>();

        context.getPlayers().forEach(player -> {
            finalScores.put(player.getNickname(), player.getPP());
            finalFood.put(player.getNickname(), player.getFood());
        });

        List<String> winners = calculateWinners();

        context.notifyObservers(
                new GameEndedEvent(
                        context.getId(),
                        finalScores,
                        finalFood,
                        winners
                )
        );

        context.notifyEndOfGameObservers();
    }

    /**
     * Determines the winners according to Mesos rules:
     * highest prestige points first, then highest food among tied players.
     * If score and food are equal, victory is shared.
     *
     * @return nicknames of all winners
     */
    private List<String> calculateWinners() {
        int bestScore = context.getPlayers().stream()
                .mapToInt(PlayerInterface::getPP)
                .max()
                .orElseThrow();

        int bestFood = context.getPlayers().stream()
                .filter(player -> player.getPP() == bestScore)
                .mapToInt(PlayerInterface::getFood)
                .max()
                .orElseThrow();

        return context.getPlayers().stream()
                .filter(player -> player.getPP() == bestScore)
                .filter(player -> player.getFood() == bestFood)
                .map(PlayerInterface::getNickname)
                .toList();
    }
}