package it.polimi.ingsw.is26am41.Network.Client.CModel;


import it.polimi.ingsw.is26am41.Model.Enums.BuildingType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;

import java.io.Serializable;

/** BuildingCards for client. Used in CardRowView and PlayerView.TribeView.*/
public class ClientBuilding implements Serializable {

    private final int id;
    private final Era era;
    private final int foodCost;
    private final int pp;
    private final BuildingType buildingType;

    //constructor
    public ClientBuilding(int id, Era era, int foodCost, int pp, BuildingType buildingType) {
        this.id = id;
        this.era = era;
        this.foodCost = foodCost;
        this.pp = pp;
        this.buildingType = buildingType;
    }
    public int getId() { return id; }
    public int getFoodCost() { return foodCost; }
    public int getPP()       { return pp; }
    public Era getEra() { return era; }
    public String getCliDetails() {
        return buildingType.getDescription();
    }
    public String getAcronym() {
        return buildingType.getAcronym();
    }

    public void addToTribe(ClientPlayer p) throws PickCardException {

        int discountedCost = Math.max(0, foodCost - p.getTribe().getBuildersDiscount());

        if (p.getFood() < discountedCost) throw new PickCardException("You cannot afford this building");

        p.addFood(discountedCost * (-1));
        p.getTribe().addBuilding(this);
    }

    public int getCardId() {
        return id;
    }
}