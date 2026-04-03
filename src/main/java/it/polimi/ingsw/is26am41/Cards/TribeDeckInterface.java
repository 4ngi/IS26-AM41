package it.polimi.ingsw.is26am41.Cards;

import java.util.ArrayList;

public interface TribeDeckInterface {
    ArrayList<TribeCardInterface> draw(int i);
    TribeCardInterface drawOne();
}
