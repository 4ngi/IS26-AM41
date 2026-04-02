package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.InventorIconType;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SixTimesFive Tests")
class SixTimesFiveTest {

    private void addOneOfEach(Player p) {
        p.getTribe().incrementHunterCount();
        p.getTribe().incrementShamanCount();
        p.getTribe().incrementArtistCount();
        p.getTribe().incrementBuilderCount();
        p.getTribe().incrementGathererCount();
        p.getTribe().addInventorIcon(InventorIconType.BOWL);
    }

    @Test
    @DisplayName("first full set gives 5 food")
    void firstSet() {
        SixTimesFive strategy = new SixTimesFive();
        Player p = new Player("p", Totem.PURPLE);

        addOneOfEach(p);
        strategy.onCardAdded(p);

        assertEquals(5, p.getFood());
    }

    @Test
    @DisplayName("no complete set gives no food")
    void noCompleteSet() {
        SixTimesFive strategy = new SixTimesFive();
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().incrementHunterCount();
        p.getTribe().incrementArtistCount();
        p.getTribe().incrementBuilderCount();

        strategy.onCardAdded(p);

        assertEquals(0, p.getFood());
    }

    @Test
    @DisplayName("calling twice without new set gives no extra food")
    void noExtraFoodWithoutNewSet() {
        SixTimesFive strategy = new SixTimesFive();
        Player p = new Player("p", Totem.PURPLE);

        addOneOfEach(p);
        strategy.onCardAdded(p);
        strategy.onCardAdded(p);

        assertEquals(5, p.getFood());
    }

    @Test
    @DisplayName("second full set gives another 5 food")
    void secondSet() {
        SixTimesFive strategy = new SixTimesFive();
        Player p = new Player("p", Totem.PURPLE);

        addOneOfEach(p);
        strategy.onCardAdded(p);

        addOneOfEach(p);
        strategy.onCardAdded(p);

        assertEquals(10, p.getFood());
    }
}