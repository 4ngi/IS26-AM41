package it.polimi.ingsw.is26am41.Model.Cards.Buildings;

import it.polimi.ingsw.is26am41.Model.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Exceptions.PickCardException;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;

/**
 * Base implementation for building cards.
 */
public abstract class Building implements BuildingInterface {
    private final Era era;
    private final int id;
    private final int foodCost;
    private final int PP;

    /**
     * Creates a building card with its immutable attributes.
     *
     * @param era the era of the building card
     * @param id the identifier of the building card
     * @param foodCost the food cost required to acquire the building
     * @param PP the prestige points associated with the building
     */
    public Building(Era era, int id, int foodCost, int PP) {
        this.era= era;
        this.id = id;
        this.foodCost = foodCost;
        this.PP = PP;
    }

    /**
     * Returns the food cost of this building.
     *
     * @return the food cost
     */
    @Override
    public int getFoodCost(){
        return foodCost;
    }

    /**
     * Returns the prestige points associated with this building.
     *
     * @return the prestige points
     */
    @Override
    public int getPP(){
        return PP;
    }

    /**
     * Returns the era of this building.
     *
     * @return the building era
     */
    @Override
    public Era getEra() {
        return era;
    }

    /**
     * Adds this building to a player's tribe after applying the builders discount.
     *
     * @param p the player acquiring the building
     * @throws PickCardException if the player cannot afford the building
     */
    @Override
    public void addToTribe(PlayerInterface p) throws PickCardException{

        int discountedCost = Math.max(0, foodCost - p.getTribe().getBuildersDiscount());

        if (p.getFood() < discountedCost) throw new PickCardException("You cannot afford this building");

        p.addFood(discountedCost * (-1));
        p.getTribe().addBuilding(this);
        onAdditionToTribe(p);
    }

    /**
     * Removes this building from the specified card row.
     *
     * @param cardRow the row containing this building
     */
    @Override
    public void removeFromRow(CardRowInterface cardRow) {
        cardRow.removeBuildingCard(this);
    }

    /**
     * Returns the identifier of this building.
     *
     * @return the building identifier
     */
    @Override
    public int getId(){
        return id;
    }
}
