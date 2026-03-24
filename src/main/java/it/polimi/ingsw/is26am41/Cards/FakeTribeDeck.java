package it.polimi.ingsw.is26am41.Cards;

import java.util.ArrayList;

public class FakeTribeDeck implements TribeDeckInterface {

    @Override
    public ArrayList<TribeCard> draw(int i) {
        return new ArrayList<>();
    }
}
