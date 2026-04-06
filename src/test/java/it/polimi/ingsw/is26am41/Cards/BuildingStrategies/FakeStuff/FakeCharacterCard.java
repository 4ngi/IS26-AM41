package it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff;

import it.polimi.ingsw.is26am41.Cards.Characters.CharacterCard;
import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;

import java.util.function.ToIntFunction;

/**
 * Implementazione concreta di CharacterCard per i test.
 * Il getter getCountFromTribe è iniettato tramite lambda nel costruttore,
 * così ogni test può specificare esattamente quale contatore usare.
 */
public class FakeCharacterCard extends CharacterCard {

    private final ToIntFunction<MyTribeInterface> countGetter;

    public FakeCharacterCard(ToIntFunction<MyTribeInterface> countGetter) {
        super(0, Era.FIRST, 2);
        this.countGetter = countGetter;
    }

    @Override
    public int getCountFromTribe(MyTribeInterface tribe) {
        return countGetter.applyAsInt(tribe);
    }

    @Override
    public boolean addToTribe(PlayerInterface p) { return false; }
}

