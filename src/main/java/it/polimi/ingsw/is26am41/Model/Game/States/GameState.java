package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.GameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Game.Events.TurnChangedEvent;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

/**
 * Base state for the game state machine.
 */
public abstract class GameState {
    /**
     * The game managed by this state.
     */
    protected final Game context;
    /**
     * Index of the current player in turn order.
     */
    protected int currentPlayerIndex;

    /**
     * Creates a game state associated with the specified game.
     *
     * @param context the game managed by this state
     */
    public GameState(Game context){
        this.context = context;
    }

    /**
     * Executes the actions required when this state becomes active.
     *
     * @throws GameException if the state cannot be entered
     */
    public void entry() throws GameException {}
    /**
     * Executes the actions required before leaving this state.
     *
     * @throws GameException if the state cannot be exited
     */
    public void exit() throws GameException {}

    /**
     * Handles a request to place a totem.
     *
     * @param player the player requesting the action
     * @param tile the selected offer tile
     * @throws GameException if placing a totem is not allowed in this state
     */
    public void managePlaceTotem(PlayerInterface player, OfferTileInterface tile) throws GameException {
        throw new PlaceTotemException("Place totem rejected: You cannot place a totem in the current game state.");
    }

    /**
     * Handles a request to pick a card.
     *
     * @param player the player requesting the action
     * @param card the selected card
     * @param row the row containing the card
     * @throws GameException if picking a card is not allowed in this state
     */
    public void managePickCard(PlayerInterface player, Pickable card, CardRowInterface row) throws GameException {
        throw new PickCardException("Pick card rejected: You cannot pick a card in the current game state.");
    }

    /**
     * Handles a request to add a player to the game.
     *
     * @param nickname the player's nickname
     * @param totem the totem selected by the player
     * @param virtualView the virtual view associated with the player
     * @throws GameException if joining the game is not allowed in this state
     */
    public void addPlayer(String nickname, Totem totem, VirtualView virtualView) throws GameException {
        throw new JoinGameException("Join Game rejected: You cannot add a player in the current game state.");
    }

    /**
     * Handles a request to skip an extra card pick.
     *
     * @throws GameException if skipping the extra pick is not allowed in this state
     */
    public void manageSkipExtraPick() throws GameException {
        throw new GameException("Skip rejected: You cannot skip your extra pick in the current game state");
    }

    /**
     * Advances to the next player or transitions to the specified state when the turn order ends.
     *
     * @param requiredAction the action required from the next player
     * @param nextState the state to enter after the last player
     * @throws GameException if the transition cannot be completed
     */
    void advanceOrTransition(String requiredAction, GameState nextState) throws GameException {
        currentPlayerIndex++;
        if (currentPlayerIndex >= context.getNumPlayers()) {
            context.changeState(nextState);
        } else {
            context.setCurrentPlayer(currentPlayerIndex);
            context.notifyObservers(new TurnChangedEvent(
                    context.getCurrentPlayer().getNickname(), requiredAction
            ));
        }
    }

    /**
     * Handles a request to skip the current turn.
     *
     * @param player the player requesting the action
     * @throws GameException if skipping the turn is not allowed in this state
     */
    public void manageSkipTurn(PlayerInterface player) throws GameException {
        throw new GameException("You can't skip now") {};
    }
}