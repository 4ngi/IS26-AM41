package it.polimi.ingsw.is26am41.Player;

import it.polimi.ingsw.is26am41.Cards.BuildingCard;

public class Player {
    public void addFood(int food){};
    public void addPP(int pp){};
    public boolean canAfford(int cost){
        return false;
    };
    public void incPeopleCount(){};
    public void incArtistCount(){};
    public void incInventorCount(){};
    public void incHunterCount(){};
    public void addShamanStars(int stars){};
    public void addGatherersDiscount(){};
    public void addBuildersDiscount(int discount){};
    public void addBuildersPP(int pp){};
    public void addInventorIcon(int icon){}

    //da modificare
    public int getBuildersDiscount(){
        return 3;
    };
    public int getHunterCount(){return 1;};
    public void addBuilding(BuildingCard buildingCard){};

}
