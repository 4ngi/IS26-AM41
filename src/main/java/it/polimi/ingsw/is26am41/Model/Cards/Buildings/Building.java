package it.polimi.ingsw.is26am41.Model.Cards.Buildings;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

public abstract class Building implements BuildingInterface {
    private Era era;
    private int id;
    private int foodCost;
    private int PP;

    //constructor
    public Building(Era era, int id, int foodCost, int PP) {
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
    public void addToTribe(PlayerInterface p) throws PickCardException{

        int discountedCost = Math.max(0, foodCost - p.getTribe().getBuildersDiscount());

        if (p.getFood() < discountedCost) throw new PickCardException("You cannot afford this building");

        p.addFood(discountedCost * (-1));
        p.getTribe().addBuilding(this);
    }

    @Override
    public void removeFromRow(CardRowInterface cardRow) {
        cardRow.removeBuildingCard(this);
    }

    @Override
    public int getId(){
        return id;
    }
}
