package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class BuildingCard implements BuildingCardInterface {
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

    @Override
    public int getFoodCost(){
        return foodCost;
    }
    @Override
    public int getPP(){
        return pointsPP;
    }

    @Override
    public boolean addToTribe(PlayerInterface player) {
        int discountedCost = Math.max(0, foodCost - player.getTribe().getBuildersDiscount());
        if (!player.canAfford(discountedCost)) {
            return false;
        }
        player.addFood(-discountedCost);
        player.getTribe().addBuilding(this);
        return true;
    }

    @Override
    public void removeFromRow(CardRowInterface cardRowInterface) {
        cardRowInterface.removeBuildingCard(this);
    }


    @Override
    public void onCardAdded(Pickable pickable, PlayerInterface player) {};
    @Override
    public void onEndRound(){}
    @Override
    public void onEndGame(){};
    @Override
    public void onEvent(){};


}
