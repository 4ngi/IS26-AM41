package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

public abstract class GameState {
    protected final Game context;

    public GameState(Game context){
        this.context = context;
    }

    public void entry() throws GameException {}
    public void exit() throws GameException {}

    public void managePlaceTotem(PlayerInterface player, OfferTileInterface tile) throws GameException {
        throw new PlaceTotemException("Place totem rejected: You cannot place a totem in the current game state.");
    }

    public void managePickCard(PlayerInterface player, Pickable card, CardRowInterface row) throws GameException {
        throw new PickCardException("Pick card rejected: You cannot pick a card in the current game state.");
    }

    public void addPlayer(String nickname, Totem totem, VirtualView virtualView) throws GameException {
        throw new JoinGameException("Join Game rejected: You cannot add a player in the current game state.");
    }

    public void manageSkipExtraPick() throws GameException {
        throw new GameException("Skip rejected: You cannot skip your extra pick in the current game state");
    }
}