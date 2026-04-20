package it.polimi.ingsw.is26am41.Client;

import it.polimi.ingsw.is26am41.View.ModelObserver;

import java.util.ArrayList;

public class ClientModel {
    private final ArrayList<ModelObserver> observers = new ArrayList<>();

    public void registerObserver(ModelObserver observer) {
        observers.add(observer);
    }

    public void update(){
    };
}
