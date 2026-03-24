package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRow;
import it.polimi.ingsw.is26am41.Player.Player;

public class BuildingCard implements Pickable{
    private Era era;
    private int id;
    private int foodCost;
    private int pointsPP;
    // BuildingEffectStrategy buildingEffectStrategy;

    //constructor
    public BuildingCard(int foodCost, int pointsPP) {
        this.foodCost = foodCost;
        this.pointsPP = pointsPP;
    }

    public int getFoodCost(){
        return foodCost;
    }
    public int getPP(){
        return pointsPP;
    }

    @Override
    public boolean addToTribe(Player player) {
        int discountedCost = Math.max(0, foodCost - player.getBuildersDiscount());

        if (!player.canAfford(discountedCost)){
            return false;
        }

        player.addFood(-discountedCost);
        player.addBuilding(this);
        return true;
    }

    @Override
    public void removeFromRow(CardRow cardRow) {
        cardRow.removeBuildingCard(this);
    }

    /*
    public void onCardAdded(Pickable pickable){};
    public void onEndRound(){}
    public void onEndGame(){};
    public void onEvent(){};
    */

}
