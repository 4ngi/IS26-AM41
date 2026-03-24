package it.polimi.ingsw.is26am41.Game.States;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Board.OfferTile;
import it.polimi.ingsw.is26am41.Cards.Pickable;
import it.polimi.ingsw.is26am41.Game.Game;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;

public abstract class GameState {
    protected Game context;

    public GameState(Game context){
        this.context = context;
    }

    public void entry(){}
    public void exit(){}
    public void managePlaceTotem(Player player, OfferTile tile){}
    public void managePickCard(Player player, Pickable card, CardRow row){}
    public void addPlayer(String nickname, Totem totem){}

}
