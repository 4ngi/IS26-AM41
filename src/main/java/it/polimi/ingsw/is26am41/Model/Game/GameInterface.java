package it.polimi.ingsw.is26am41.Model.Game;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.View.ModelObserver;

public interface GameInterface {
    void addObserver(ModelObserver modelObserver);

    void addPlayer(String nickname, Totem totem);

    void managePlaceTotem(String nickname, char tileId);

    void managePickCard(String nickname, int cardId, boolean isUpperRow);

    boolean isLobbyFull();

    boolean isNicknameTaken(String nickname);

    String getCurrentPlayerByNickname();

    int getId();
}
