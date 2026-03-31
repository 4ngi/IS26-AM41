package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ShamanStars Tests")
class ShamanStarsTest {

    @Test
    @DisplayName("adds 3 shaman stars on building added")
    void addsThreeStars() {
        ShamanStars strategy = new ShamanStars();
        Player p = new Player("p", Totem.PURPLE);

        strategy.onBuildingAdded(p);

        assertEquals(3, p.getTribe().getShamanStars());
    }

    @Test
    @DisplayName("calling twice stacks stars")
    void callingTwiceStacks() {
        ShamanStars strategy = new ShamanStars();
        Player p = new Player("p", Totem.PURPLE);

        strategy.onBuildingAdded(p);
        strategy.onBuildingAdded(p);

        assertEquals(6, p.getTribe().getShamanStars());
    }
}