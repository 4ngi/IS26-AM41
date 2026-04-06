package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakePlayer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per DoubleBuilder.
 * Comportamento: onEndGame → aggiunge tribe.getBuildersPP() ai PP del player.
 */
class DoubleBuilderTest {

    private DoubleBuilder strategy;
    private FakePlayer player;

    @BeforeEach
    void setUp() {
        strategy = new DoubleBuilder();
        player   = new FakePlayer();
    }

    @Test
    void onEndGame_buildersPPZero_nessunPP() {
        player.getFakeTribe().setBuildersPP(0);
        player.setPP(10);
        strategy.onEndGame(player);
        assertEquals(10, player.getPP());
    }

    @Test
    void onEndGame_buildersPPPositivo_aggiuntoAiPP() {
        player.getFakeTribe().setBuildersPP(15);
        player.setPP(5);
        strategy.onEndGame(player);
        assertEquals(20, player.getPP());
    }

    @Test
    void onEndGame_valoreGrande() {
        player.getFakeTribe().setBuildersPP(100);
        strategy.onEndGame(player);
        assertEquals(100, player.getPP());
    }

    @Test
    void onEndGame_dueChiamate_PPRaddoppiati() {
        player.getFakeTribe().setBuildersPP(10);
        strategy.onEndGame(player);
        strategy.onEndGame(player);
        assertEquals(20, player.getPP());
    }

    @Test
    void onEndGame_nonCambiaFood() {
        player.getFakeTribe().setBuildersPP(10);
        player.setFood(8);
        strategy.onEndGame(player);
        assertEquals(8, player.getFood());
    }

    // ── Hook no-op ────────────────────────────────────────────────────────────

    @Test
    void onCardAdded_noOp() {
        player.getFakeTribe().setBuildersPP(10);
        strategy.onCardAdded(player);
        assertEquals(0, player.getPP());
    }

    @Test
    void onHunterEvent_noOp() {
        player.getFakeTribe().setBuildersPP(10);
        strategy.onHunterEvent(player);
        assertEquals(0, player.getPP());
    }

    @Test
    void onShamanEvent_noOp() {
        player.getFakeTribe().setBuildersPP(10);
        strategy.onShamanEvent(player);
        assertEquals(0, player.getPP());
    }
}
