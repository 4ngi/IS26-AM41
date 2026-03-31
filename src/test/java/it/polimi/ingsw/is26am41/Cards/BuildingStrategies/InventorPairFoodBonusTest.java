package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.InventorIconType;
import it.polimi.ingsw.is26am41.Player.Player;
import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("InventorPairFoodBonus Tests")
class InventorPairFoodBonusTest {

    @Test
    @DisplayName("first pair gives 3 food")
    void firstPairGivesFood() {
        InventorPairFoodBonus strategy = new InventorPairFoodBonus();
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().addInventorIcon(InventorIconType.LEAF);
        strategy.onCardAdded(p);
        assertEquals(0, p.getFood());

        p.getTribe().addInventorIcon(InventorIconType.LEAF);
        strategy.onCardAdded(p);
        assertEquals(3, p.getFood());
    }

    @Test
    @DisplayName("third card of same icon gives no new food")
    void thirdCardNoNewFood() {
        InventorPairFoodBonus strategy = new InventorPairFoodBonus();
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().addInventorIcon(InventorIconType.LEAF);
        strategy.onCardAdded(p);
        p.getTribe().addInventorIcon(InventorIconType.LEAF);
        strategy.onCardAdded(p);
        p.getTribe().addInventorIcon(InventorIconType.LEAF);
        strategy.onCardAdded(p);

        assertEquals(3, p.getFood());
    }

    @Test
    @DisplayName("fourth card completes second pair and gives more food")
    void secondPairGivesMoreFood() {
        InventorPairFoodBonus strategy = new InventorPairFoodBonus();
        Player p = new Player("p", Totem.PURPLE);

        for (int i = 0; i < 4; i++) {
            p.getTribe().addInventorIcon(InventorIconType.LEAF);
            strategy.onCardAdded(p);
        }

        assertEquals(6, p.getFood());
    }

    @Test
    @DisplayName("pairs on different icons are counted independently")
    void differentIconsIndependent() {
        InventorPairFoodBonus strategy = new InventorPairFoodBonus();
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().addInventorIcon(InventorIconType.LEAF);
        strategy.onCardAdded(p);
        p.getTribe().addInventorIcon(InventorIconType.LEAF);
        strategy.onCardAdded(p);

        p.getTribe().addInventorIcon(InventorIconType.FLOWER);
        strategy.onCardAdded(p);
        p.getTribe().addInventorIcon(InventorIconType.FLOWER);
        strategy.onCardAdded(p);

        assertEquals(6, p.getFood());
    }

    @Test
    @DisplayName("multiple pairs formed at once are rewarded")
    void multiplePairsAtOnce() {
        InventorPairFoodBonus strategy = new InventorPairFoodBonus();
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().addInventorIcon(InventorIconType.LEAF);
        p.getTribe().addInventorIcon(InventorIconType.LEAF);
        p.getTribe().addInventorIcon(InventorIconType.FLOWER);
        p.getTribe().addInventorIcon(InventorIconType.FLOWER);

        strategy.onCardAdded(p);

        assertEquals(6, p.getFood());
    }

    @Test
    @DisplayName("calling again without changes gives no extra food")
    void noDoubleRewardWithoutChanges() {
        InventorPairFoodBonus strategy = new InventorPairFoodBonus();
        Player p = new Player("p", Totem.PURPLE);

        p.getTribe().addInventorIcon(InventorIconType.LEAF);
        p.getTribe().addInventorIcon(InventorIconType.LEAF);

        strategy.onCardAdded(p);
        strategy.onCardAdded(p);

        assertEquals(3, p.getFood());
    }
}