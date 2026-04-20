package it.polimi.ingsw.is26am41.Model.Game.States;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Pickable;
import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Game.Game;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public abstract class GameState {
    protected Game context;

    public GameState(Game context){
        this.context = context;
    }

    public void entry(){}
    public void exit(){}
    public void managePlaceTotem(PlayerInterface player, OfferTileInterface tile){}
    public void managePickCard(PlayerInterface player, Pickable card, CardRowInterface row) throws PickCardException {}
    public void addPlayer(String nickname, Totem totem){}

}
