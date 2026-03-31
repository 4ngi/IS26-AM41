package it.polimi.ingsw.is26am41.Cards;

import it.polimi.ingsw.is26am41.Board.CardRowInterface;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingStrategy;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

public class BuildingCard implements BuildingCardInterface {
    private Era era;
    private int id;
    private int foodCost;
    private int pointsPP;
    BuildingStrategy buildingStrategy;

    //constructor
    public BuildingCard(Era era,int id, int foodCost, int pointsPP,BuildingStrategy buildingStrategy) {
        this.era= era;
        this.id = id;
        this.foodCost = foodCost;
        this.pointsPP = pointsPP;
        this.buildingStrategy = buildingStrategy;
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
    public void addToTribe(PlayerInterface playerInterface) {
        int discountedCost = Math.max(0, foodCost - playerInterface.getTribe().getBuildersDiscount());

        playerInterface.addFood(-discountedCost);
        playerInterface.getTribe().addBuilding(this);
        // TODO buildingstrat.onbuildingadded()
    }

    @Override
    public void removeFromRow(CardRowInterface cardRowInterface) {
        cardRowInterface.removeBuildingCard(this);
    }


    public void onEndRound(PlayerInterface player) { buildingStrategy.onEndRound(player); }
    public void onEndGame(PlayerInterface player) { buildingStrategy.onEndGame(player); }
    public void onEvent(PlayerInterface player, EventCard event) { buildingStrategy.onEvent(player, event); }
    public void onCardAdded(PlayerInterface player) { buildingStrategy.onCardAdded(player); }

// TODO: nota BuildingCard non ha ne getEra() ne getId()
}
