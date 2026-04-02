package it.polimi.ingsw.is26am41.Player;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext;

public interface PlayerInterface {
    String getNickname();

    Totem getTotem();

    void addFood(int amount);

    void addPP(int amount);

    boolean canAfford(int cost);

    int getFood();

    int getPP();

    MyTribeInterface getTribe();

    BuildingContext getBContext();
}
