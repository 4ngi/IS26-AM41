package it.polimi.ingsw.is26am41.Controller;

import it.polimi.ingsw.is26am41.BoardFactory.BoardFactory;
import it.polimi.ingsw.is26am41.Database.LeaderboardEntry;
import it.polimi.ingsw.is26am41.Database.LeaderboardService;
import it.polimi.ingsw.is26am41.Model.EndOfGameObserver;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.CreateGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameNotFoundException;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Game.GameInterface;
import it.polimi.ingsw.is26am41.Network.Client.CModel.GameInfo;
import it.polimi.ingsw.is26am41.Network.Server.Server;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Coordinates game creation, player actions, game lifecycle events, and leaderboard access.
 */
public class Controller implements EndOfGameObserver {

    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 5;

    private final ArrayList<GameInterface> games;
    private final BoardFactory boardFactory;
    private final LeaderboardService leaderboardService;
    private final Map<Integer, List<LeaderboardEntry>> leaderboardCache;

    /**
     * Creates the controller and loads the available leaderboard categories.
     */
    public Controller() {
        games = new ArrayList<>();
        boardFactory = new BoardFactory();
        leaderboardService = new LeaderboardService();
        leaderboardCache = new ConcurrentHashMap<>();

        loadLeaderboardCache();
    }

    /**
     * Returns the cached leaderboard for the requested player count.
     *
     * @param numPlayers number of players in completed games
     * @return ordered leaderboard entries
     * @throws GameException if the requested leaderboard is not available
     */
    public List<LeaderboardEntry> getLeaderboard(int numPlayers) throws GameException {
        List<LeaderboardEntry> leaderboardEntries = leaderboardCache.get(numPlayers);

        if (leaderboardEntries == null) {
            throw new GameException("Unable to access leaderboard.");
        }

        return leaderboardEntries;
    }

    /**
     * Creates and stores a new game.
     *
     * @param firstPlayerNickname nickname of the first player
     * @param firstPlayerTotem totem selected by the first player
     * @param numPlayers maximum number of players
     * @param gameId identifier assigned to the new game
     * @param virtualView view associated with the first player
     * @param server server managing the game
     * @throws GameException if the nickname is invalid or the game cannot be created
     */
    public void createGame(
            String firstPlayerNickname,
            Totem firstPlayerTotem,
            int numPlayers,
            int gameId,
            VirtualView virtualView,
            Server server
    ) throws GameException {
        validateNickname(firstPlayerNickname);

        int gamesBeforeCreation = games.size();

        GameInterface game = new Game(
                gameId,
                numPlayers,
                firstPlayerNickname,
                firstPlayerTotem,
                virtualView,
                boardFactory,
                this,
                server,
                leaderboardService
        );

        games.add(game);

        if (games.size() == gamesBeforeCreation) {
            throw new CreateGameException("Failure: game was not created");
        }
    }

    /**
     * Adds a player to an existing game.
     *
     * @param gameId identifier of the game to join
     * @param nickname nickname selected by the player
     * @param totem totem selected by the player
     * @param virtualView view associated with the joining player
     * @throws GameException if the game cannot be joined
     */
    public void joinGame(
            int gameId,
            String nickname,
            Totem totem,
            VirtualView virtualView
    ) throws GameException {
        GameInterface game = getGameById(gameId);

        validateNickname(nickname);

        if (game.isLobbyFull()) {
            throw new JoinGameException("Game is already full");
        }

        if (game.isNicknameTaken(nickname)) {
            throw new JoinGameException("Nickname is already taken");
        }

        if (game.isTotemTaken(totem)) {
            throw new GameException("Totem is already taken");
        }

        game.addPlayer(nickname, totem, virtualView);
    }

    /**
     * Places a player's totem on the selected offer tile.
     *
     * @param gameId identifier of the game
     * @param nickname nickname of the player performing the action
     * @param tileId identifier of the selected offer tile
     * @throws GameException if the game is not found or the action is not valid
     */
    public void placeTotem(int gameId, String nickname, char tileId) throws GameException {
        GameInterface game = getGameById(gameId);

        if (!game.getCurrentPlayerByNickname().equals(nickname)) {
            throw new PlaceTotemException("Not your turn");
        }

        game.managePlaceTotem(nickname, tileId);
    }

    /**
     * Lets a player pick a card from the current game state.
     *
     * @param gameId identifier of the game
     * @param nickname nickname of the player performing the action
     * @param cardId identifier of the selected card
     * @throws GameException if the game is not found or the action is not valid
     */
    public void pickCard(int gameId, String nickname, int cardId) throws GameException {
        GameInterface game = getGameById(gameId);

        if (!game.getCurrentPlayerByNickname().equals(nickname)) {
            throw new PickCardException("Not your turn");
        }

        game.managePickCard(nickname, cardId);
    }

    /**
     * Skips the current player's optional extra card pick.
     *
     * @param gameId identifier of the game
     * @param nickname nickname of the player performing the action
     * @throws GameException if the game is not found or it is not the player's turn
     */
    public void skipExtraPick(int gameId, String nickname) throws GameException {
        GameInterface game = getGameById(gameId);

        if (!game.getCurrentPlayerByNickname().equals(nickname)) {
            throw new GameException("Not your turn");
        }

        game.manageSkipExtraPick();
    }

    /**
     * Skips the current player's turn.
     *
     * @param gameId identifier of the game
     * @param nickname nickname of the player performing the action
     * @throws GameException if the game is not found or it is not the player's turn
     */
    public void skipTurn(int gameId, String nickname) throws GameException {
        GameInterface game = getGameById(gameId);

        if (!game.getCurrentPlayerByNickname().equals(nickname)) {
            throw new GameException("Not your turn");
        }

        game.manageSkipTurn();
    }

    /**
     * Returns summary information for all currently available games.
     *
     * @return information about the active games
     */
    public ArrayList<GameInfo> getGames() {
        ArrayList<GameInfo> gameInfos = new ArrayList<>();

        for (GameInterface game : games) {
            gameInfos.add(new GameInfo(
                    game.getId(),
                    game.getNumPlayers(),
                    game.getCurrentPlayersNumber(),
                    game.getAvailableTotems()
            ));
        }

        return gameInfos;
    }

    /**
     * Ends a game on behalf of a player and removes it from the controller.
     *
     * @param gameId identifier of the game to end
     * @param nickname nickname of the player ending the game
     * @throws GameException if the game cannot be ended
     */
    public void endGame(int gameId, String nickname) throws GameException {
        GameInterface game = getGameById(gameId);
        game.end(nickname);
        games.remove(game);
    }

    /**
     * Refreshes the relevant leaderboard after a game has ended and removes
     * the completed game from the active games list.
     *
     * @param gameId identifier of the completed game
     */
    @Override
    public void onEndOfGame(int gameId) {
        try {
            GameInterface game = getGameById(gameId);
            int numPlayers = game.getNumPlayers();

            refreshLeaderboardCache(numPlayers);
            games.remove(game);

        } catch (GameNotFoundException exception) {
            System.out.println("Tried to end the game but the game was not found");
        }
    }

    /**
     * Removes a disconnected view from the specified game.
     *
     * @param gameId identifier of the game
     * @param view view to remove
     */
    public void removeView(int gameId, VirtualView view) {
        try {
            GameInterface game = getGameById(gameId);
            game.removeView(view);
        } catch (GameNotFoundException ignored) {
        }
    }

    /**
     * Loads every supported leaderboard category into the local cache.
     * A category is left absent if its database request fails.
     */
    private void loadLeaderboardCache() {
        for (int numPlayers = MIN_PLAYERS; numPlayers <= MAX_PLAYERS; numPlayers++) {
            refreshLeaderboardCache(numPlayers);
        }
    }

    /**
     * Replaces one cached leaderboard category with fresh database data.
     * If loading fails, the previously cached category is preserved.
     *
     * @param numPlayers number of players associated with the leaderboard category
     */
    private void refreshLeaderboardCache(int numPlayers) {
        try {
            List<LeaderboardEntry> leaderboardEntries =
                    leaderboardService.getLeaderboard(numPlayers);

            leaderboardCache.put(numPlayers, List.copyOf(leaderboardEntries));

            System.out.println(
                    "[Leaderboard] Loaded "
                            + leaderboardEntries.size()
                            + " entries for "
                            + numPlayers
                            + "-player games."
            );

        } catch (SQLException exception) {
            System.err.println(
                    "[Leaderboard] Could not refresh "
                            + numPlayers
                            + "-player leaderboard: "
                            + exception.getMessage()
            );
        }
    }

    /**
     * Finds a game by its identifier.
     *
     * @param gameId identifier of the game to find
     * @return the matching game
     * @throws GameNotFoundException if no matching game exists
     */
    private GameInterface getGameById(int gameId) throws GameNotFoundException {
        for (GameInterface game : games) {
            if (game.getId() == gameId) {
                return game;
            }
        }

        throw new GameNotFoundException("Game not found");
    }

    /**
     * Validates the nickname format accepted by the game.
     *
     * @param nickname nickname to validate
     * @throws GameException if the nickname is invalid
     */
    private void validateNickname(String nickname) throws GameException {
        if (nickname == null || nickname.isBlank()) {
            throw new GameException("Nickname cannot be empty");
        }

        if (nickname.length() < 3 || nickname.length() > 20) {
            throw new GameException(
                    "Nickname must be between 3 and 20 characters"
            );
        }

        if (!nickname.matches("[a-zA-Z0-9_]+")) {
            throw new GameException(
                    "Nickname can only contain letters, numbers and underscores"
            );
        }
    }
}