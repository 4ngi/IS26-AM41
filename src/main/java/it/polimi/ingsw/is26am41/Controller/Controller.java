package it.polimi.ingsw.is26am41.Controller;

import it.polimi.ingsw.is26am41.BoardFactory.BoardFactory;
import it.polimi.ingsw.is26am41.Database.LeaderboardEntry;
import it.polimi.ingsw.is26am41.Database.LeaderboardService;
import it.polimi.ingsw.is26am41.Model.EndOfGameObserver;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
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
 * Coordinates active games, validates player requests, and manages leaderboard data.
 */
public class Controller implements EndOfGameObserver {

    private final ArrayList<GameInterface> games;
    private final BoardFactory boardFactory;
    private final LeaderboardService leaderboardService;
    private final Map<Integer, List<LeaderboardEntry>> leaderboardCache;

    /**
     * Creates the controller and loads the cached leaderboards.
     */
    public Controller() {
        this.games = new ArrayList<>();
        this.boardFactory = new BoardFactory();
        this.leaderboardService = new LeaderboardService();
        this.leaderboardCache = new ConcurrentHashMap<>();

        loadLeaderboardCache();
    }

    /**
     * Returns the cached leaderboard for the requested game category.
     *
     * @param numPlayers number of players in the completed games
     * @return ordered leaderboard entries
     * @throws GameException if the leaderboard category could not be loaded
     */
    public List<LeaderboardEntry> getLeaderboard(int numPlayers)
            throws GameException {

        List<LeaderboardEntry> leaderboard = leaderboardCache.get(numPlayers);

        if (leaderboard == null) {
            throw new GameException("Unable to access leaderboard.");
        }

        return leaderboard;
    }

    /**
     * Loads every supported leaderboard category from the remote database.
     * A failed category is left absent from the cache.
     */
    private void loadLeaderboardCache() {
        for (int numPlayers = 2; numPlayers <= 5; numPlayers++) {
            refreshLeaderboardCache(numPlayers);
        }
    }

    /**
     * Replaces the local cache of one leaderboard category with fresh DB data.
     * If the DB request fails, any previously cached value is preserved.
     */
    private void refreshLeaderboardCache(int numPlayers) {
        try {
            List<LeaderboardEntry> leaderboard =
                    leaderboardService.getLeaderboard(numPlayers);

            leaderboardCache.put(numPlayers, List.copyOf(leaderboard));

            System.out.println(
                    "[Leaderboard] Loaded "
                            + leaderboard.size()
                            + " entries for "
                            + numPlayers
                            + "-player games."
            );

        } catch (SQLException e) {
            System.err.println(
                    "[Leaderboard] Could not refresh "
                            + numPlayers
                            + "-player leaderboard: "
                            + e.getMessage()
            );
        }
    }

    /**
     * Creates and registers a new game.
     *
     * @param nicknameFirst the nickname of the first player
     * @param totemFirst the totem selected by the first player
     * @param numPlayers the maximum number of players
     * @param newGameId the identifier assigned to the new game
     * @param virtualView the virtual view associated with the first player
     * @param server the server managing the game connections
     * @throws GameException if the nickname is invalid or the game cannot be created
     */
    public void createGame(
            String nicknameFirst,
            Totem totemFirst,
            int numPlayers,
            int newGameId,
            VirtualView virtualView,
            Server server
    ) throws GameException {

        validateNickname(nicknameFirst);

        int prevSize = games.size();

        GameInterface game = new Game(
                newGameId,
                numPlayers,
                nicknameFirst,
                totemFirst,
                virtualView,
                boardFactory,
                this,
                server,
                leaderboardService
        );

        games.add(game);

        if (games.size() == prevSize) {
            throw new CreateGameException("Failure: game was not created");
        }
    }

    /**
     * Adds a player to an existing game.
     *
     * @param gameId the identifier of the game to join
     * @param nickname the nickname selected by the player
     * @param totem the totem selected by the player
     * @param virtualView the virtual view associated with the player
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
     * Retrieves the active game with the specified identifier.
     *
     * @param gameId the game identifier
     * @return the matching active game
     * @throws GameNotFoundException if no active game has the specified identifier
     */
    private GameInterface getGameById(int gameId)
            throws GameNotFoundException {

        for (GameInterface game : games) {
            if (game.getId() == gameId) {
                return game;
            }
        }

        throw new GameNotFoundException("Game not found");
    }

    /**
     * Places a player's totem on an offer tile.
     *
     * @param gameId the identifier of the active game
     * @param nickname the nickname of the acting player
     * @param tileId the identifier of the selected tile
     * @throws GameException if the action is not valid
     */
    public void placeTotem(int gameId, String nickname, char tileId)
            throws GameException {

        GameInterface game = getGameById(gameId);

        if (!game.getCurrentPlayerByNickname().equals(nickname)) {
            throw new PlaceTotemException("Not your turn");
        }

        game.managePlaceTotem(nickname, tileId);
    }

    /**
     * Lets the current player pick a card.
     *
     * @param gameId the identifier of the active game
     * @param nickname the nickname of the acting player
     * @param cardId the identifier of the selected card
     * @throws GameException if the action is not valid
     */
    public void pickCard(int gameId, String nickname, int cardId)
            throws GameException {

        GameInterface game = getGameById(gameId);

        if (!game.getCurrentPlayerByNickname().equals(nickname)) {
            throw new PickCardException("Not your turn");
        }

        game.managePickCard(nickname, cardId);
    }

    /**
     * Skips the extra card pick available to the current player.
     *
     * @param gameId the identifier of the active game
     * @param nickname the nickname of the acting player
     * @throws GameException if the action is not valid
     */
    public void skipExtraPick(int gameId, String nickname)
            throws GameException {

        GameInterface game = getGameById(gameId);

        if (!game.getCurrentPlayerByNickname().equals(nickname)) {
            throw new GameException("Not your turn");
        }

        game.manageSkipExtraPick();
    }

    /**
     * Skips the current player's turn.
     *
     * @param gameId the identifier of the active game
     * @param nickname the nickname of the acting player
     * @throws GameException if the action is not valid
     */
    public void skipTurn(int gameId, String nickname)
            throws GameException {

        GameInterface game = getGameById(gameId);

        if (!game.getCurrentPlayerByNickname().equals(nickname)) {
            throw new GameException("Not your turn");
        }

        game.manageSkipTurn();
    }

    /**
     * Returns information about all active games.
     *
     * @return the active games information
     */
    public ArrayList<GameInfo> getGames() {
        ArrayList<GameInfo> gameInfos = new ArrayList<>();

        for (GameInterface game : games) {
            gameInfos.add(
                    new GameInfo(
                            game.getId(),
                            game.getNumPlayers(),
                            game.getCurrentPlayersNumber(),
                            game.getAvailableTotems()
                    )
            );
        }

        return gameInfos;
    }

    /**
     * Validates a player nickname.
     *
     * @param nickname the nickname to validate
     * @throws GameException if the nickname is null, blank, too short, too long, or contains unsupported characters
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

    /**
     * Ends an active game and removes it from the controller.
     *
     * @param gameID the identifier of the game to end
     * @param nickname the nickname of the player ending the game
     * @throws GameException if the game cannot be ended
     */
    public void endGame(int gameID, String nickname)
            throws GameException {

        GameInterface game = getGameById(gameID);
        game.end(nickname);
        games.remove(game);
    }

    /**
     * Updates the leaderboard cache and removes a game after its normal completion.
     *
     * @param gameID the identifier of the completed game
     */
    @Override
    public void onEndOfGame(int gameID) {
        try {
            GameInterface game = getGameById(gameID);

            int numPlayers = game.getNumPlayers();

            // Deve avvenire dopo il salvataggio della partita nel DB.
            refreshLeaderboardCache(numPlayers);

            games.remove(game);

        } catch (GameNotFoundException ex) {
            System.out.println(
                    "Tried to end the game but the game was not found"
            );
        }
    }

    /**
     * Removes a virtual view from an active game.
     *
     * @param gameID the identifier of the active game
     * @param view the virtual view to remove
     */
    public void removeView(int gameID, VirtualView view) {
        try {
            GameInterface game = getGameById(gameID);
            game.removeView(view);
        } catch (GameNotFoundException ignored) {
        }
    }
}