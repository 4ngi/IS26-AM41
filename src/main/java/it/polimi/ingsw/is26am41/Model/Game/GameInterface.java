package it.polimi.ingsw.is26am41.Model.Game;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.JoinGameException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlaceTotemException;
import it.polimi.ingsw.is26am41.Model.Exceptions.PlayerNotFoundException;
import it.polimi.ingsw.is26am41.View.ModelObserver;

public interface GameInterface {
    void addObserver(ModelObserver modelObserver);

    void addPlayer(String nickname, Totem totem) throws JoinGameException;

    void managePlaceTotem(String nickname, char tileId) throws PlaceTotemException, PlayerNotFoundException;

    void managePickCard(String nickname, int cardId, boolean isUpperRow) throws PickCardException, PlayerNotFoundException;

    boolean isLobbyFull();

    boolean isNicknameTaken(String nickname);

    String getCurrentPlayerByNickname();

    int getId();
}
