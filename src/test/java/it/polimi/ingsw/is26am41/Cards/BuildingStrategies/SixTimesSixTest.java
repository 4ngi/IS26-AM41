package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.InventorIconType;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SixTimesSix Tests")
class SixTimesSixTest {

    private void addOneOfEach(Player p) {
        p.getTribe().incrementHunterCount();
        p.getTribe().incrementShamanCount();
        p.getTribe().incrementArtistCount();
        p.getTribe().incrementBuilderCount();
        p.getTribe().incrementGathererCount();
        p.getTribe().addInventorIcon(InventorIconType.BOWL);
    }

    @Test
    @DisplayName("one full set gives 6 PP")
    void oneFullSet() {
        SixTimesSix strategy = new SixTimesSix();
        Player p = new Player("p", Totem.PURPLE);

        addOneOfEach(p);

        strategy.onEndGame(p);

        assertEquals(6, p.getPP());
    }

    @Test
    @DisplayName("two full sets give 12 PP")
    void twoFullSets() {
        SixTimesSix strategy = new SixTimesSix();
        Player p = new Player("p", Totem.PURPLE);

        addOneOfEach(p);
        addOneOfEach(p);

        strategy.onEndGame(p);

        assertEquals(12, p.getPP());
    }

    @Test
    @DisplayName("no full set gives zero PP")
    void noFullSet() {
        SixTimesSix strategy = new SixTimesSix();
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().incrementHunterCount();
        p.getTribe().incrementArtistCount();

        strategy.onEndGame(p);

        assertEquals(0, p.getPP());
    }

    @Test
    @DisplayName("partial uneven counts use minimum")
    void partialUnevenCountsUseMinimum() {
        SixTimesSix strategy = new SixTimesSix();
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().incrementHunterCount();
        p.getTribe().incrementHunterCount();

        p.getTribe().incrementShamanCount();

        p.getTribe().incrementArtistCount();
        p.getTribe().incrementArtistCount();
        p.getTribe().incrementArtistCount();

        p.getTribe().incrementBuilderCount();

        p.getTribe().incrementGathererCount();

        p.getTribe().addInventorIcon(InventorIconType.BOWL);

        // min = 1
        strategy.onEndGame(p);

        assertEquals(6, p.getPP());
    }
}