package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DoubleBuilder Tests")
class DoubleBuilderTest {

    @Test
    @DisplayName("adds builder PP again at end game")
    void addsBuilderPPAgain() {
        DoubleBuilder strategy = new DoubleBuilder();
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().addBuildersPP(7);

        strategy.onEndGame(p);

        assertEquals(7, p.getPP());
    }

    @Test
    @DisplayName("zero builder PP adds nothing")
    void zeroBuilderPP() {
        DoubleBuilder strategy = new DoubleBuilder();
        Player p = new Player("p", Totem.PURPLE);

        strategy.onEndGame(p);

        assertEquals(0, p.getPP());
    }
}