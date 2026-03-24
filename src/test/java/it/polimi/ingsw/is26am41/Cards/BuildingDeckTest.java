package it.polimi.ingsw.is26am41.Cards;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BuildingDeckTest {

    @Test
    void testAllEras() {
        // Creo tre carte diverse, una per era
        BuildingCard b1 = new BuildingCard(1,1);
        BuildingCard b2 = new BuildingCard(1,1);
        BuildingCard b3 = new BuildingCard(1,1);

        // Creo il deck mettendo una carta diversa in ogni era
        BuildingDeck deck = new BuildingDeck(
                new ArrayList<>(List.of(b1)),
                new ArrayList<>(List.of(b2)),
                new ArrayList<>(List.of(b3))
        );

        // Controllo che restituisca la carta giusta
        assertTrue(deck.revealEra(Era.FIRST).contains(b1));
        assertTrue(deck.revealEra(Era.SECOND).contains(b2));
        assertTrue(deck.revealEra(Era.THIRD).contains(b3));
    }
}