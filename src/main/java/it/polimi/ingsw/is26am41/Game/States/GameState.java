package it.polimi.ingsw.is26am41.Game.States;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Cards.Pickable;
import it.polimi.ingsw.is26am41.Game.Game;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;
import it.polimi.ingsw.is26am41.Player.Totem;

public abstract class GameState {
    protected Game context;

    public GameState(Game context){
        this.context = context;
    }

    public void entry(){}
    public void exit(){}
    public void managePlaceTotem(PlayerInterface player, OfferTileInterface tile){}
    public void managePickCard(PlayerInterface player, Pickable card, CardRowInterface row){}
    public void addPlayer(String nickname, Totem totem){}

}
