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
    public boolean addToTribe(PlayerInterface playerInterface) {
        int discountedCost = Math.max(0, foodCost - playerInterface.getTribe().getBuildersDiscount());

        playerInterface.addFood(-discountedCost);
        playerInterface.getTribe().addBuilding(this);
        // TODO buildingstrat.onbuildingadded()
        return false;
    }

    @Override
    public void removeFromRow(CardRowInterface cardRowInterface) {
        cardRowInterface.removeBuildingCard(this);
    }

    public void onCardAdded(PlayerInterface player) { buildingStrategy.onCardAdded(player); }
    public void onHunterEvent(PlayerInterface player) { buildingStrategy.onHunterEvent(player); }
    public void onArtistEvent(PlayerInterface player) { buildingStrategy.onArtistEvent(player); }
    public void onShamanEvent(PlayerInterface player) { buildingStrategy.onShamanEvent(player); }
    public void onSusEvent(PlayerInterface player) { buildingStrategy.onSusEvent(player); }
    public void onEndRound(PlayerInterface player) { buildingStrategy.onEndRound(player); }
    public void onEndGame(PlayerInterface player) { buildingStrategy.onEndGame(player); }



// TODO: nota BuildingCard non ha ne getEra() ne getId()
}
