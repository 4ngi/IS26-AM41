package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.SixTimesSix;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakePlayer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per SixTimesSix.
 * Comportamento: onEndGame → PP += min(tutti e 6 i contatori) * 6.
 */
class SixTimesSixTest {

    private SixTimesSix strategy;
    private FakePlayer player;

    @BeforeEach
    void setUp() {
        strategy = new SixTimesSix();
        player   = new FakePlayer();
    }

    // ── Tutti zero → 0 PP ────────────────────────────────────────────────────

    @Test
    void onEndGame_tuttiZero_nessunPP() {
        player.getFakeTribe().setAllCounts(0);
        strategy.onEndGame(player);
        assertEquals(0, player.getPP());
    }

    // ── Set completi ─────────────────────────────────────────────────────────

    @Test
    void onEndGame_unoDiOgnuno_aggiunge6PP() {
        player.getFakeTribe().setAllCounts(1);
        strategy.onEndGame(player);
        assertEquals(6, player.getPP());
    }

    @Test
    void onEndGame_treDiOgnuno_aggiunge18PP() {
        player.getFakeTribe().setAllCounts(3);
        strategy.onEndGame(player);
        assertEquals(18, player.getPP());
    }

    // ── Il minimo determina i set ─────────────────────────────────────────────

    @Test
    void onEndGame_unTipoAZero_nessunPP() {
        player.getFakeTribe().setAllCounts(5);
        player.getFakeTribe().setHunterCount(0); // min = 0
        strategy.onEndGame(player);
        assertEquals(0, player.getPP());
    }

    @Test
    void onEndGame_unTipoPiùBasso_PPLimitatiDalMin() {
        player.getFakeTribe().setAllCounts(4);
        player.getFakeTribe().setBuilderCount(2); // min = 2 → 12 PP
        strategy.onEndGame(player);
        assertEquals(12, player.getPP());
    }

    @Test
    void onEndGame_tuttiDiversi_usaMinimo() {
        player.getFakeTribe().setHunterCount(1);
        player.getFakeTribe().setArtistCount(2);
        player.getFakeTribe().setShamanCount(3);
        player.getFakeTribe().setBuilderCount(4);
        player.getFakeTribe().setGathererCount(5);
        player.getFakeTribe().setInventorIconCount(0, 6);
        strategy.onEndGame(player);
        assertEquals(6, player.getPP()); // min = 1
    }

    // ── Non idempotente (somma ogni chiamata) ─────────────────────────────────

    @Test
    void onEndGame_dueChiamate_PPRaddoppiati() {
        player.getFakeTribe().setAllCounts(2);
        strategy.onEndGame(player);
        strategy.onEndGame(player);
        assertEquals(24, player.getPP()); // 2*6 + 2*6
    }

    // ── Non tocca food ────────────────────────────────────────────────────────

    @Test
    void onEndGame_nonCambiaFood() {
        player.getFakeTribe().setAllCounts(2);
        player.setFood(9);
        strategy.onEndGame(player);
        assertEquals(9, player.getFood());
    }

    // ── Hook no-op ────────────────────────────────────────────────────────────

    @Test
    void onCardAdded_noOp() {
        player.getFakeTribe().setAllCounts(3);
        strategy.onCardAdded(player);
        assertEquals(0, player.getPP());
    }

    @Test
    void onHunterEvent_noOp() {
        player.getFakeTribe().setAllCounts(3);
        strategy.onHunterEvent(player);
        assertEquals(0, player.getPP());
    }

    @Test
    void onArtistEvent_noOp() {
        player.getFakeTribe().setAllCounts(3);
        strategy.onArtistEvent(player);
        assertEquals(0, player.getPP());
    }
}