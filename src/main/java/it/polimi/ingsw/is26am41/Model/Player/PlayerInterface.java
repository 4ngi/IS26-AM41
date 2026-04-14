package it.polimi.ingsw.is26am41.Model.Player;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;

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
