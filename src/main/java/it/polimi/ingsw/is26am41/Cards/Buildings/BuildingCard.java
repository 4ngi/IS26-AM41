package it.polimi.ingsw.is26am41.Cards.Buildings;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public abstract class BuildingCard implements BuildingCardInterface {
    private Era era;
    private int id;
    private int foodCost;
    private int PP;

    //constructor
    public BuildingCard(Era era,int id, int foodCost, int PP) {
        this.era= era;
        this.id = id;
        this.foodCost = foodCost;
        this.PP = PP;
    }

    @Override
    public int getFoodCost(){
        return foodCost;
    }

    @Override
    public int getPP(){
        return PP;
    }

    @Override
    public Era getEra() {
        return era;
    }

    @Override
    public boolean addToTribe(PlayerInterface p) {

        int discountedCost = Math.max(0, foodCost - p.getTribe().getBuildersDiscount());

        if (p.getFood() > discountedCost) {
            p.addFood(discountedCost * (-1));
            p.getTribe().addBuilding(this);
            return true;
        }

        return false;
    }

    @Override
    public void removeFromRow(CardRowInterface cardRow) {
        cardRow.removeBuildingCard(this);
    }

}
