package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Database.LeaderboardEntry;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEndedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles the finalization of a game and the publication of its final results.
 */
public class EndGameState extends GameState {

    /**
     * Creates the end-game state for the specified game.
     *
     * @param context the game entering its final state
     */
    public EndGameState(Game context) {
        super(context);
    }

    /**
     * Applies final effects, persists leaderboard results, and notifies observers
     * that the game has ended.
     */
    @Override
    public void entry() {
        applyFinalEffects();

        LocalDate gameDate = LocalDate.now();
        FinalResults finalResults = collectFinalResults(gameDate);

        List<String> winners = calculateWinners();

        Map<String, Integer> leaderboardPositions =
                saveLeaderboardResults(finalResults.leaderboardEntries());

        GameEndedEvent event = new GameEndedEvent(
                context.getId(),
                finalResults.scores(),
                finalResults.food(),
                winners,
                leaderboardPositions
        );

        context.notifyObservers(event);
        context.notifyEndOfGameObservers();
    }

    /**
     * Applies all effects that must be resolved at the end of the game.
     */
    private void applyFinalEffects() {
        context.getPlayers().forEach(player ->
                player.getTribe().getBuildings().forEach(building ->
                        building.onEndGame(player)
                )
        );

        context.getPlayers().forEach(player ->
                player.addPP(player.getTribe().getFinalPP())
        );
    }

    /**
     * Collects the final data needed by both the game-ended event
     * and the leaderboard persistence layer.
     *
     * @param gameDate date on which the game ended
     * @return final scores, food amounts, and leaderboard entries
     */
    private FinalResults collectFinalResults(LocalDate gameDate) {
        Map<String, Integer> finalScores = new HashMap<>();
        Map<String, Integer> finalFood = new HashMap<>();
        List<LeaderboardEntry> leaderboardEntries = new ArrayList<>();

        context.getPlayers().forEach(player -> {
            String nickname = player.getNickname();
            int score = player.getPP();
            int food = player.getFood();

            finalScores.put(nickname, score);
            finalFood.put(nickname, food);

            leaderboardEntries.add(new LeaderboardEntry(
                    nickname,
                    score,
                    gameDate,
                    context.getNumPlayers()
            ));
        });

        return new FinalResults(
                finalScores,
                finalFood,
                leaderboardEntries
        );
    }

    /**
     * Saves the completed game results and retrieves each player's
     * position in the relevant leaderboard.
     *
     * @param entries entries to persist
     * @return map associating each nickname with its ranking position
     */
    private Map<String, Integer> saveLeaderboardResults(
            List<LeaderboardEntry> entries
    ) {
        try {
            return context.getLeaderboardService()
                    .saveGameResultsAndGetPositions(entries);

        } catch (SQLException e) {
            System.err.println(
                    "Failed to save leaderboard results for game "
                            + context.getId()
            );
            e.printStackTrace();

            return Map.of();
        }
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

    /**
     * Groups all final data gathered when the game ends.
     *
     * @param scores final prestige points by nickname
     * @param food final food amounts by nickname
     * @param leaderboardEntries entries to persist in the leaderboard
     */
    private record FinalResults(
            Map<String, Integer> scores,
            Map<String, Integer> food,
            List<LeaderboardEntry> leaderboardEntries
    ) {
    }
}