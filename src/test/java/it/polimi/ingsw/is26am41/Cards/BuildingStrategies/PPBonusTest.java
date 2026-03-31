package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PPBonus Tests")
class PPBonusTest {

    @Test
    @DisplayName("adds 25 PP at end game")
    void adds25PP() {
        PPBonus strategy = new PPBonus();
        Player p = new Player("p", Totem.PURPLE);

        strategy.onEndGame(p);

        assertEquals(25, p.getPP());
    }

    @Test
    @DisplayName("calling twice stacks")
    void callingTwiceStacks() {
        PPBonus strategy = new PPBonus();
        Player p = new Player("p", Totem.PURPLE);

        strategy.onEndGame(p);
        strategy.onEndGame(p);

        assertEquals(50, p.getPP());
    }
}