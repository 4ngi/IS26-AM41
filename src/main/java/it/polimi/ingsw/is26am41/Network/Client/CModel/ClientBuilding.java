package it.polimi.ingsw.is26am41.Network.Client.CModel;


import it.polimi.ingsw.is26am41.Model.Enums.BuildingType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;

import java.io.Serializable;

/**
 * Client-side representation of a building card.
 *
 * <p>Used by the card row and tribe views to display and manage building data.</p>
 */
public class ClientBuilding implements Serializable {

    private final int id;
    private final Era era;
    private final int foodCost;
    private final int pp;
    private final BuildingType buildingType;

    //constructor
    /**
     * Creates a client-side building card.
     *
     * @param id unique identifier of the card
     * @param era era associated with the building
     * @param foodCost food required to acquire the building
     * @param pp prestige points provided by the building
     * @param buildingType type and static information of the building
     */
    public ClientBuilding(int id, Era era, int foodCost, int pp, BuildingType buildingType) {
        this.id = id;
        this.era = era;
        this.foodCost = foodCost;
        this.pp = pp;
        this.buildingType = buildingType;
    }
    /**
     * Returns the unique identifier of this building.
     *
     * @return the building identifier
     */
    public int getId() { return id; }

    /**
     * Returns the food cost of this building.
     *
     * @return the food cost
     */
    public int getFoodCost() { return foodCost; }

    /**
     * Returns the prestige points associated with this building.
     *
     * @return the prestige points
     */
    public int getPP()       { return pp; }

    /**
     * Returns the era of this building.
     *
     * @return the building era
     */
    public Era getEra() { return era; }

    /**
     * Returns the descriptive text associated with this building type.
     *
     * @return the building description
     */
    public String getCliDetails() {
        return buildingType.getDescription();
    }

    /**
     * Returns the acronym associated with this building type.
     *
     * @return the building acronym
     */
    public String getAcronym() {
        return buildingType.getAcronym();
    }

    /**
     * Adds this building to the specified player's tribe after applying the builders discount.
     *
     * @param p player acquiring the building
     * @throws PickCardException if the player cannot afford the discounted food cost
     */
    public void addToTribe(ClientPlayer p) throws PickCardException {

        int discountedCost = Math.max(0, foodCost - p.getTribe().getBuildersDiscount());

        if (p.getFood() < discountedCost) throw new PickCardException("You cannot afford this building");

        p.addFood(discountedCost * (-1));
        p.getTribe().addBuilding(this);
    }

    /**
     * Returns the identifier used for generic card handling.
     *
     * @return the card identifier
     */
    public int getCardId() {
        return id;
    }
}