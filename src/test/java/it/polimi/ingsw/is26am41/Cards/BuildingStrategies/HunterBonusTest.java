package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per HunterBonus.
 * Comportamento: onHunterEvent → aggiunge hunterCount food E hunterCount PP.
 */
class HunterBonusTest {

    private HunterBonus strategy;
    private FakePlayer player;

    @BeforeEach
    void setUp() {
        strategy = new HunterBonus();
        player   = new FakePlayer();
    }

    @Test
    void onHunterEvent_zeroHunter_nessunBonus() {
        player.getFakeTribe().setHunterCount(0);
        player.setFood(5);
        player.setPP(3);
        strategy.onHunterEvent(player);
        assertEquals(5, player.getFood());
        assertEquals(3, player.getPP());
    }

    @Test
    void onHunterEvent_unHunter_aggiunteUnFoodUnPP() {
        player.getFakeTribe().setHunterCount(1);
        strategy.onHunterEvent(player);
        assertEquals(1, player.getFood());
        assertEquals(1, player.getPP());
    }

    @Test
    void onHunterEvent_cinqueHunter_aggiunteCinqueFoodCinquePP() {
        player.getFakeTribe().setHunterCount(5);
        player.setFood(10);
        player.setPP(2);
        strategy.onHunterEvent(player);
        assertEquals(15, player.getFood());
        assertEquals(7,  player.getPP());
    }

    @Test
    void onHunterEvent_foodEPPSempreUguali() {
        player.getFakeTribe().setHunterCount(4);
        strategy.onHunterEvent(player);
        assertEquals(player.getFood(), player.getPP(),
                "Food e PP devono essere uguali (entrambi = hunterCount)");
    }

    @Test
    void onHunterEvent_dueChiamate_effettoRaddoppiato() {
        player.getFakeTribe().setHunterCount(3);
        strategy.onHunterEvent(player);
        strategy.onHunterEvent(player);
        assertEquals(6, player.getFood());
        assertEquals(6, player.getPP());
    }

    // ── Hook no-op ────────────────────────────────────────────────────────────

    @Test
    void onCardAdded_noOp() {
        player.getFakeTribe().setHunterCount(5);
        strategy.onCardAdded(player);
        assertEquals(0, player.getFood());
        assertEquals(0, player.getPP());
    }

    @Test
    void onArtistEvent_noOp() {
        player.getFakeTribe().setHunterCount(5);
        strategy.onArtistEvent(player);
        assertEquals(0, player.getFood());
        assertEquals(0, player.getPP());
    }

    @Test
    void onEndGame_noOp() {
        player.getFakeTribe().setHunterCount(5);
        strategy.onEndGame(player);
        assertEquals(0, player.getFood());
        assertEquals(0, player.getPP());
    }
}
