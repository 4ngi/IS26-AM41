package it.polimi.ingsw.is26am41.Game;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Board.OfferTile;
import it.polimi.ingsw.is26am41.Cards.Pickable;
import it.polimi.ingsw.is26am41.Player.Player;

import javax.smartcardio.Card;

public class GameModel {
    public void init(){};
    public void addPlayer(String playerName) {};
    public void managePlaceTotem(Player player, OfferTile offerTile) {};
    public void managePickCard(Player player, Pickable pickable, CardRow row) {};
}
