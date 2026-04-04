package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.SixTimesFive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakePlayer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per SixTimesFive.
 * Comportamento: onCardAdded → conta i "set" completi (uno di ogni tipo).
 * Un set = minimo tra i 6 contatori. Ogni nuovo set vale 5 food.
 * I set già conteggiati non vengono riassegnati.
 */
class SixTimesFiveTest {

    private SixTimesFive strategy;
    private FakePlayer player;

    @BeforeEach
    void setUp() {
        strategy = new SixTimesFive();
        player   = new FakePlayer();
    }

    // ── Tutti zero ────────────────────────────────────────────────────────────

    @Test
    void onCardAdded_tuttiZero_nessunFood() {
        player.getFakeTribe().setAllCounts(0);
        strategy.onCardAdded(player);
        assertEquals(0, player.getFood());
    }

    // ── Primo set completo ────────────────────────────────────────────────────

    @Test
    void onCardAdded_unoDiOgnuno_aggiunte5Food() {
        player.getFakeTribe().setAllCounts(1);
        strategy.onCardAdded(player);
        assertEquals(5, player.getFood());
    }

    @Test
    void onCardAdded_treDiOgnuno_aggiunte15Food() {
        player.getFakeTribe().setAllCounts(3);
        strategy.onCardAdded(player);
        assertEquals(15, player.getFood());
    }

    // ── Il minimo determina i set ─────────────────────────────────────────────

    @Test
    void onCardAdded_unTipoAZero_nessunaSet() {
        player.getFakeTribe().setAllCounts(2);
        player.getFakeTribe().setHunterCount(0); // min = 0
        strategy.onCardAdded(player);
        assertEquals(0, player.getFood());
    }

    @Test
    void onCardAdded_unTipoPiùBasso_setLimitatoDalMin() {
        player.getFakeTribe().setAllCounts(3);
        player.getFakeTribe().setShamanCount(1); // min = 1 → 1 set
        strategy.onCardAdded(player);
        assertEquals(5, player.getFood());
    }

    // ── Chiamate incrementali ─────────────────────────────────────────────────

    @Test
    void onCardAdded_stessoConteggioChiamataDueVolte_foodUnaVoltaSola() {
        player.getFakeTribe().setAllCounts(2);
        strategy.onCardAdded(player); // 2 set → +10
        assertEquals(10, player.getFood());
        strategy.onCardAdded(player); // nessun nuovo set
        assertEquals(10, player.getFood());
    }

    @Test
    void onCardAdded_incrementalmenteUnSet_foodCrescePer5OgniVolta() {
        player.getFakeTribe().setAllCounts(1);
        strategy.onCardAdded(player);
        assertEquals(5, player.getFood());

        player.getFakeTribe().setAllCounts(2);
        strategy.onCardAdded(player);
        assertEquals(10, player.getFood());

        player.getFakeTribe().setAllCounts(3);
        strategy.onCardAdded(player);
        assertEquals(15, player.getFood());
    }

    // ── Non tocca PP ─────────────────────────────────────────────────────────

    @Test
    void onCardAdded_nonCambiaPP() {
        player.getFakeTribe().setAllCounts(2);
        player.setPP(7);
        strategy.onCardAdded(player);
        assertEquals(7, player.getPP());
    }

    // ── Hook no-op ────────────────────────────────────────────────────────────

    @Test
    void onEndGame_noOp() {
        player.getFakeTribe().setAllCounts(3);
        strategy.onEndGame(player);
        assertEquals(0, player.getFood());
    }

    @Test
    void onHunterEvent_noOp() {
        player.getFakeTribe().setAllCounts(3);
        strategy.onHunterEvent(player);
        assertEquals(0, player.getFood());
    }
}