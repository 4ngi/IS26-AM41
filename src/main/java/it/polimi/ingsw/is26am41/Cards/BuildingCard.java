package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Player.Player;

public class BuildingCard implements Pickable{

    @Override
    public boolean addToTribe(Player player) {
        return false;
    }

    @Override
    public void removeFromRow(CardRow cardRow) {

    }
    public int getFoodCost(){
        return 0;
    };
    public int getPP(){
        return 0;
    };

    public void onCardAdded(Pickable pickable){};
    public void onEndRound(){};
    public void onEndGame(){};
    public void onEvent(){};
}
