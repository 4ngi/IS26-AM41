package it.polimi.ingsw.is26am41.Model.Game;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.*;
import it.polimi.ingsw.is26am41.Network.Server.VirtualView;

import java.util.List;

/**
 * Defines the public operations available for managing a game instance.
 */
public interface GameInterface {

    /**
     * Adds a player to the game.
     *
     * @param nickname the nickname selected by the player
     * @param totem the selected totem
     * @param virtualView the virtual view associated with the player
     * @throws GameException if the player cannot be added
     */
    void addPlayer(String nickname, Totem totem, VirtualView virtualView) throws GameException;

    /**
     * Handles a request to place a player's totem on an offer tile.
     *
     * @param nickname the requesting player's nickname
     * @param tileId the identifier of the selected offer tile
     * @throws GameException if the action cannot be completed
     */
    void managePlaceTotem(String nickname, char tileId) throws GameException;

    /**
     * Handles a request to pick a card from the board.
     *
     * @param nickname the requesting player's nickname
     * @param cardId the identifier of the selected card
     * @throws GameException if the card cannot be picked
     */
    void managePickCard(String nickname, int cardId) throws GameException;

    /**
     * Handles the current player's request to skip an extra pick.
     *
     * @throws GameException if the action cannot be completed
     */
    void manageSkipExtraPick() throws GameException;

    /**
     * Handles the current player's request to skip the turn.
     *
     * @throws GameException if the action cannot be completed
     */
    void manageSkipTurn() throws GameException;

    /**
     * Checks whether the required number of players has joined the game.
     *
     * @return {@code true} when the lobby is full
     */
    boolean isLobbyFull();

    /**
     * Checks whether a nickname is already used in the game.
     *
     * @param nickname the nickname to check
     * @return {@code true} when the nickname is already taken
     */
    boolean isNicknameTaken(String nickname);
    /**
     * Checks whether a totem is already assigned to a player.
     *
     * @param totem the totem to check
     * @return {@code true} when the totem is already taken
     */
    boolean isTotemTaken(Totem totem);

    /**
     * Returns the nickname of the player whose turn is currently active.
     *
     * @return the current player's nickname
     */
    String getCurrentPlayerByNickname();

    /**
     * Returns the unique identifier of the game.
     *
     * @return the game identifier
     */
    int getId();
    /**
     * Returns the required number of players for the game.
     *
     * @return the required number of players
     */
    int getNumPlayers();
    /**
     * Returns the number of players currently registered in the game.
     *
     * @return the current player count
     */
    int getCurrentPlayersNumber();
    /**
     * Returns the totems that have not yet been assigned to a player.
     *
     * @return the available totems
     */
    List<Totem> getAvailableTotems();

    /**
     * Ends the game after the specified player leaves.
     *
     * @param nickname the nickname of the player leaving the game
     * @throws GameException if the game cannot be ended
     */
    void end(String nickname) throws GameException;

    /**
     * Removes a virtual view associated with the game.
     *
     * @param view the virtual view to remove
     */
    void removeView(VirtualView view);
}
