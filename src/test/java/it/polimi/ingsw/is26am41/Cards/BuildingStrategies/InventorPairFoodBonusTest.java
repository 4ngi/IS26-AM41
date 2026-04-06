package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.InventorPairFoodBonus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakePlayer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per InventorPairFoodBonus.
 * Comportamento: onCardAdded → per ogni nuova coppia completa dello stesso InventorIcon
 *                assegna 3 food. Le coppie già conteggiate NON vengono riassegnate.
 */
class InventorPairFoodBonusTest {

    private InventorPairFoodBonus strategy;
    private FakePlayer player;

    @BeforeEach
    void setUp() {
        strategy = new InventorPairFoodBonus();
        player   = new FakePlayer();
    }

    // ── Tutti zero ────────────────────────────────────────────────────────────

    @Test
    void onCardAdded_tuttiZero_nessunFood() {
        strategy.onCardAdded(player);
        assertEquals(0, player.getFood());
    }

    // ── Singolo slot ─────────────────────────────────────────────────────────

    @Test
    void onCardAdded_unaCartaSlot0_nessunaCoppia_nessunFood() {
        player.getFakeTribe().setInventorIconCount(0, 1);
        strategy.onCardAdded(player);
        assertEquals(0, player.getFood());
    }

    @Test
    void onCardAdded_dueCarte_primaCoppia_treciFood() {
        player.getFakeTribe().setInventorIconCount(0, 2);
        strategy.onCardAdded(player);
        assertEquals(3, player.getFood());
    }

    @Test
    void onCardAdded_treCarte_solounaCoppia_treciFood() {
        player.getFakeTribe().setInventorIconCount(0, 3);
        strategy.onCardAdded(player);
        assertEquals(3, player.getFood());
    }

    @Test
    void onCardAdded_quattroCard_dueCoppie_seiFood() {
        player.getFakeTribe().setInventorIconCount(0, 4);
        strategy.onCardAdded(player);
        assertEquals(6, player.getFood());
    }

    // ── Chiamate incrementali (simula flusso di gioco reale) ─────────────────

    @Test
    void onCardAdded_incrementale_coppia_rilevataNellaSecondaChiamata() {
        player.getFakeTribe().setInventorIconCount(0, 1);
        strategy.onCardAdded(player);
        assertEquals(0, player.getFood());

        player.getFakeTribe().setInventorIconCount(0, 2);
        strategy.onCardAdded(player);
        assertEquals(3, player.getFood());
    }

    @Test
    void onCardAdded_coppiaGiaConteggiata_nonAssegnataUnAltraVolta() {
        player.getFakeTribe().setInventorIconCount(0, 2);
        strategy.onCardAdded(player);
        assertEquals(3, player.getFood());

        // Stessa chiamata: nessuna nuova coppia
        strategy.onCardAdded(player);
        assertEquals(3, player.getFood());
    }

    @Test
    void onCardAdded_terzaCartaAgginta_nessunaCoppiaExtra() {
        player.getFakeTribe().setInventorIconCount(0, 2);
        strategy.onCardAdded(player);

        player.getFakeTribe().setInventorIconCount(0, 3);
        strategy.onCardAdded(player);
        assertEquals(3, player.getFood()); // ancora 1 coppia totale
    }

    @Test
    void onCardAdded_quartaCartaAggiunta_secondaCoppia() {
        player.getFakeTribe().setInventorIconCount(0, 2);
        strategy.onCardAdded(player);

        player.getFakeTribe().setInventorIconCount(0, 4);
        strategy.onCardAdded(player);
        assertEquals(6, player.getFood());
    }

    // ── Più slot ─────────────────────────────────────────────────────────────

    @Test
    void onCardAdded_dueSlotsConUnaCoppia_seiFood() {
        player.getFakeTribe().setInventorIconCount(0, 2);
        player.getFakeTribe().setInventorIconCount(1, 2);
        strategy.onCardAdded(player);
        assertEquals(6, player.getFood());
    }

    @Test
    void onCardAdded_tuttiDieciSlotUnaCoppiaOgnuno_30Food() {
        for (int i = 0; i < 10; i++) {
            player.getFakeTribe().setInventorIconCount(i, 2);
        }
        strategy.onCardAdded(player);
        assertEquals(30, player.getFood());
    }

    @Test
    void onCardAdded_conteggioMisto() {
        player.getFakeTribe().setInventorIconCount(0, 1); // 0 coppie
        player.getFakeTribe().setInventorIconCount(1, 2); // 1 coppia → 3 food
        player.getFakeTribe().setInventorIconCount(2, 4); // 2 coppie → 6 food
        strategy.onCardAdded(player);
        assertEquals(9, player.getFood());
    }

    // ── Non tocca PP ─────────────────────────────────────────────────────────

    @Test
    void onCardAdded_nonCambiaPP() {
        player.getFakeTribe().setInventorIconCount(0, 6);
        player.setPP(10);
        strategy.onCardAdded(player);
        assertEquals(10, player.getPP());
    }

    // ── Hook no-op ────────────────────────────────────────────────────────────

    @Test
    void onEndGame_noOp() {
        player.getFakeTribe().setInventorIconCount(0, 6);
        strategy.onEndGame(player);
        assertEquals(0, player.getFood());
    }

    @Test
    void onHunterEvent_noOp() {
        strategy.onHunterEvent(player);
        assertEquals(0, player.getFood());
    }
}