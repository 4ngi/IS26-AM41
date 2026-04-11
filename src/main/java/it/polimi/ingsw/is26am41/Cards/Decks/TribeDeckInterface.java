package it.polimi.ingsw.is26am41.Cards.Decks;

import it.polimi.ingsw.is26am41.Cards.TribeCardInterface;

import java.util.ArrayList;

public interface TribeDeckInterface {
    ArrayList<TribeCardInterface> draw(int i);
    TribeCardInterface drawOne();
}
