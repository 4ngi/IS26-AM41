package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.CaveArtFoodPerArtist;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakePlayer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per CaveArtFoodPerArtist.
 * Comportamento: onArtistEvent → il player guadagna food pari al suo artistCount.
 */
class CaveArtFoodPerArtistTest {

    private CaveArtFoodPerArtist strategy;
    private FakePlayer player;

    @BeforeEach
    void setUp() {
        strategy = new CaveArtFoodPerArtist();
        player   = new FakePlayer();
    }

    // ── onArtistEvent ─────────────────────────────────────────────────────────

    @Test
    void onArtistEvent_zeroArtisti_nessunFood() {
        player.getFakeTribe().setArtistCount(0);
        player.setFood(5);
        strategy.onArtistEvent(player);
        assertEquals(5, player.getFood());
    }

    @Test
    void onArtistEvent_unArtista_aggiunteUnFood() {
        player.getFakeTribe().setArtistCount(1);
        strategy.onArtistEvent(player);
        assertEquals(1, player.getFood());
    }

    @Test
    void onArtistEvent_treArtisti_aggiunteTreFood() {
        player.getFakeTribe().setArtistCount(3);
        player.setFood(10);
        strategy.onArtistEvent(player);
        assertEquals(13, player.getFood());
    }

    @Test
    void onArtistEvent_valoreGrande() {
        player.getFakeTribe().setArtistCount(20);
        strategy.onArtistEvent(player);
        assertEquals(20, player.getFood());
    }

    @Test
    void onArtistEvent_nonCambiaPP() {
        player.getFakeTribe().setArtistCount(5);
        player.setPP(7);
        strategy.onArtistEvent(player);
        assertEquals(7, player.getPP());
    }

    @Test
    void onArtistEvent_chiamataDueVolte_foodRaddoppiato() {
        player.getFakeTribe().setArtistCount(3);
        strategy.onArtistEvent(player);
        strategy.onArtistEvent(player);
        assertEquals(6, player.getFood());
    }

    // ── Hook no-op ────────────────────────────────────────────────────────────

    @Test
    void onCardAdded_noOp() {
        player.getFakeTribe().setArtistCount(5);
        player.setFood(2);
        strategy.onCardAdded(player);
        assertEquals(2, player.getFood());
        assertEquals(0, player.getPP());
    }

    @Test
    void onHunterEvent_noOp() {
        player.setFood(3);
        strategy.onHunterEvent(player);
        assertEquals(3, player.getFood());
    }

    @Test
    void onEndGame_noOp() {
        player.setPP(4);
        strategy.onEndGame(player);
        assertEquals(4, player.getPP());
    }
}
