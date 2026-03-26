package it.polimi.ingsw.is26am41.Game;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Cards.Pickable;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import it.polimi.ingsw.is26am41.Util.Observer;

public interface GameInterface {
    void addObserver(Observer observer);

    void addPlayer(String nickname, Totem totem);

    void managePickTotem(Player player, OfferTileInterface tile);

    void managePickCard(Player player, Pickable card, CardRowInterface row);

    //private methods
    default GameView getGameView() {
        return new GameView();
    }
}
