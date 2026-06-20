package it.polimi.ingsw.is26am41.Controller;

import it.polimi.ingsw.is26am41.BoardFactory.BoardFactory;
import it.polimi.ingsw.is26am41.Database.LeaderboardEntry;
import it.polimi.ingsw.is26am41.Database.LeaderboardService;
import it.polimi.ingsw.is26am41.Model.EndOfGameObserver;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Model.Game.Events.GameEndedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Game.GameInterface;
import it.polimi.ingsw.is26am41.Network.Client.CModel.GameInfo;
import it.polimi.ingsw.is26am41.Network.Server.Server;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Controller implements EndOfGameObserver {
    private final ArrayList<GameInterface> games;
    private final BoardFactory boardFactory;
    private final LeaderboardService leaderboardService;

    public Controller(){
        this.games = new ArrayList<>();
        this.boardFactory = new BoardFactory();
        this.leaderboardService = new LeaderboardService();
    }

    /**
     * Returns the complete leaderboard for games with the given number of players.
     *
     * @param numPlayers number of players in the completed games
     * @return ordered leaderboard entries
     * @throws SQLException if the leaderboard cannot be read
     */
    public List<LeaderboardEntry> getLeaderboard(int numPlayers) throws SQLException {
        return leaderboardService.getLeaderboard(numPlayers);
    }

    public void createGame(String nicknameFirst, Totem totemFirst, int numPlayers, int newGameId, VirtualView virtualView, Server server) throws GameException {
        validateNickname(nicknameFirst);
        int prevSize = games.size();
        GameInterface game = new Game(newGameId, numPlayers, nicknameFirst, totemFirst, virtualView, boardFactory, this, server, leaderboardService);
        games.add(game);
        int currentSize = games.size();
        if (currentSize == prevSize) throw new CreateGameException("Failure: game was not created");
    }

    public void joinGame(int gameId, String nickname, Totem totem, VirtualView virtualView) throws GameException {
        GameInterface game = getGameById(gameId);

        validateNickname(nickname);
        if (game.isLobbyFull()) throw new JoinGameException("Game is already full");
        if (game.isNicknameTaken(nickname)) throw new JoinGameException("Nickname is already taken");
        if (game.isTotemTaken(totem)) throw new GameException("Totem is already taken");
        game.addPlayer(nickname, totem, virtualView);
    }

    private GameInterface getGameById(int gameId) throws GameNotFoundException {
        for (GameInterface game : games){
            if  (game.getId() == gameId) return game;
        }
        throw new GameNotFoundException("Game not found");
    }

    //TO DO: passare da nickname a token
    public void placeTotem(int gameId, String nickname, char tileId) throws GameException {
        GameInterface game = getGameById(gameId);

        if (! game.getCurrentPlayerByNickname().equals(nickname)) throw new PlaceTotemException("Not your turn");

        game.managePlaceTotem(nickname, tileId);
    }

    public void pickCard (int gameId, String nickname, int cardId) throws GameException {
        GameInterface game = getGameById(gameId);

        if (! game.getCurrentPlayerByNickname().equals(nickname)) throw new PickCardException("Not your turn");

        game.managePickCard(nickname, cardId);
    }

    public void skipExtraPick(int gameId, String nickname) throws GameException {
        GameInterface game = getGameById(gameId);

        if (! game.getCurrentPlayerByNickname().equals(nickname)) throw new GameException("Not your turn");

        game.manageSkipExtraPick();
    }

    public void skipTurn(int gameId, String nickname) throws GameException {
        GameInterface game = getGameById(gameId);

        if (!game.getCurrentPlayerByNickname().equals(nickname))
            throw new GameException("Not your turn");

        game.manageSkipTurn();
    }

    public ArrayList<GameInfo> getGames() {
        ArrayList<GameInfo> gameInfos = new ArrayList<>();
        for (GameInterface game : games){
            gameInfos.add(new GameInfo(game.getId(), game.getNumPlayers(), game.getCurrentPlayersNumber(), game.getAvailableTotems()  ));
        }
        return gameInfos;
    }

    private void validateNickname(String nickname) throws GameException {
        if (nickname == null || nickname.isBlank())
            throw new GameException("Nickname cannot be empty");
        if (nickname.length() < 3 || nickname.length() > 20)
            throw new GameException("Nickname must be between 3 and 20 characters");
        if (!nickname.matches("[a-zA-Z0-9_]+"))
            throw new GameException("Nickname can only contain letters, numbers and underscores");
    }

    public void endGame(int gameID, String nickname) throws GameException {
        GameInterface game = getGameById(gameID);
        game.end(nickname);
        games.remove(game);
    }

    @Override
    public void onEndOfGame(int gameID) {
        try {
            GameInterface game = getGameById(gameID);
            games.remove(game);
        } catch (GameNotFoundException ex) {
            System.out.println("Tried to end the game but the game was not found");
        }
    }

    public void removeView(int gameID, VirtualView view) {
        try {
            GameInterface game = getGameById(gameID);
            game.removeView(view);
        } catch (GameNotFoundException ignored) {}
    }
}
