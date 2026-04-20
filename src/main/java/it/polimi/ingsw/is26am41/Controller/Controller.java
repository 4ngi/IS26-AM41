package it.polimi.ingsw.is26am41.Controller;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameNotFoundException;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Game.GameInterface;

import java.util.ArrayList;

public class Controller {

    private ArrayList<GameInterface> Games;
    private int id;

    public Controller(){
        this.Games = new ArrayList<>();
        this.id = 0;
    }

    public void createGame(String nicknameFirst, Totem totemFirst, int numPlayers){
        GameInterface game = new Game(id, numPlayers, nicknameFirst, totemFirst);
        id++;
        Games.add(game);
    }

    public void joinGame(int gameId, String nicknameFirst, Totem totemFirst) throws JoinGameException, GameNotFoundException {
        GameInterface game = getGameById(gameId);

        if (game.isLobbyFull()) throw new JoinGameException("Game is already full");
        if (game.isNicknameTaken(nicknameFirst)) throw new JoinGameException("Nickname is already taken");

        game.addPlayer(nicknameFirst, totemFirst);
    }

    private GameInterface getGameById(int gameId) throws GameNotFoundException {
        for (GameInterface game : Games){
            if  (game.getId() == gameId) return game;
        }
        throw new GameNotFoundException("Game not found");
    }

    public void placeTotem(int gameId, String nickname, char tileId) throws PlaceTotemException, GameNotFoundException {
        GameInterface game = getGameById(gameId);

        if (! game.getCurrentPlayerByNickname().equals(nickname)) throw new PlaceTotemException("Not your turn");

        game.managePlaceTotem(nickname, tileId);
    }

    public void pickCard (int gameId, String nickname, int cardId, boolean isUpperRow) throws PickCardException, GameNotFoundException {
        GameInterface game = getGameById(gameId);

        if (! game.getCurrentPlayerByNickname().equals(nickname)) throw new PickCardException("Not your turn");

        game.managePickCard(nickname, cardId, isUpperRow);
    }
}
