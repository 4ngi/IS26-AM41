package it.polimi.ingsw.is26am41.Controller;

import it.polimi.ingsw.is26am41.BoardFactory.BoardFactory;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Game.GameInterface;
import it.polimi.ingsw.is26am41.Network.Client.CModel.GameInfo;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.util.ArrayList;

public class Controller {

    private final ArrayList<GameInterface> Games;
    private final BoardFactory boardFactory;

    public Controller(){
        this.Games = new ArrayList<>();
        this.boardFactory = new BoardFactory();
    }

    public void createGame(String nicknameFirst, Totem totemFirst, int numPlayers, int newGameId, VirtualView virtualView) throws CreateGameException{
        int prevSize = Games.size();
        GameInterface game = new Game(newGameId, numPlayers, nicknameFirst, totemFirst, virtualView, boardFactory);
        Games.add(game);
        int currentSize = Games.size();
        if (currentSize == prevSize) throw new CreateGameException("Failure: game was not created");
    }

    public void joinGame(int gameId, String nickname, Totem totem, VirtualView virtualView) throws GameException {
        GameInterface game = getGameById(gameId);

        if (nickname == null || nickname.isBlank()) throw new JoinGameException("Nickname cannot be empty");
        if (game.isLobbyFull()) throw new JoinGameException("Game is already full");
        if (game.isNicknameTaken(nickname)) throw new JoinGameException("Nickname is already taken");
        if (game.isTotemTaken(totem)) throw new GameException("Totem is already taken");
        game.addPlayer(nickname, totem, virtualView);
    }

    private GameInterface getGameById(int gameId) throws GameNotFoundException {
        for (GameInterface game : Games){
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

    public ArrayList<GameInfo> getGames() {
        ArrayList<GameInfo> games = new ArrayList<>();
        for (GameInterface game : Games){
            games.add(new GameInfo(game.getId(), game.getNumPlayers(), game.getCurrentPlayersNumber(), game.getAvailableTotems()  ));
        }
        return games;
    }
}
