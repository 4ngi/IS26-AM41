package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.TotemFood;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakePlayer;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakeTurnOrderSlot;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakeTurnOrderTile;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per TotemFood.
 * Comportamento: onEndRound →
 *   - se slot è null → lancia IllegalStateException
 *   - se slot.getHam() > 0 → aggiunge 1 food al player
 *   - se slot.getHam() == 0 → nessuna modifica
 */
class TotemFoodTest {

    private FakeTurnOrderTile tile;
    private TotemFood strategy;
    private FakePlayer player;

    @BeforeEach
    void setUp() {
        tile     = new FakeTurnOrderTile();
        strategy = new TotemFood(tile);
        player   = new FakePlayer();
    }

    // ── Branch: slot null → eccezione ────────────────────────────────────────

    @Test
    void onEndRound_slotNull_lanciaIllegalStateException() {
        tile.setSlotToReturn(null);
        assertThrows(IllegalStateException.class,
                () -> strategy.onEndRound(player),
                "Deve lanciare IllegalStateException se il player non ha uno slot");
    }

    // ── Branch: ham == 0 → nessun food ───────────────────────────────────────

    @Test
    void onEndRound_hamZero_nessunFoodAggiunto() {
        tile.setSlotToReturn(new FakeTurnOrderSlot(0));
        player.setFood(5);
        strategy.onEndRound(player);
        assertEquals(5, player.getFood());
    }

    // ── Branch: ham > 0 → +1 food ────────────────────────────────────────────

    @Test
    void onEndRound_hamUno_aggiunteUnFood() {
        tile.setSlotToReturn(new FakeTurnOrderSlot(1));
        player.setFood(3);
        strategy.onEndRound(player);
        assertEquals(4, player.getFood());
    }

    @Test
    void onEndRound_hamGrande_aggiunteSoloUnFood() {
        tile.setSlotToReturn(new FakeTurnOrderSlot(10));
        player.setFood(0);
        strategy.onEndRound(player);
        assertEquals(1, player.getFood());
    }

    @Test
    void onEndRound_hamNegativo_comportamentoConservativo_nessunFood() {
        // ham negativo: slot.getHam() > 0 è false, nessun food
        FakeTurnOrderSlot slot = new FakeTurnOrderSlot(-1);
        tile.setSlotToReturn(slot);
        player.setFood(5);
        strategy.onEndRound(player);
        assertEquals(5, player.getFood());
    }

    // ── Chiamate multiple ─────────────────────────────────────────────────────

    @Test
    void onEndRound_dueChiamateConHam_aggiunteDueFood() {
        tile.setSlotToReturn(new FakeTurnOrderSlot(3));
        player.setFood(0);
        strategy.onEndRound(player);
        strategy.onEndRound(player);
        assertEquals(2, player.getFood());
    }

    // ── Non tocca PP / context ────────────────────────────────────────────────

    @Test
    void onEndRound_nonCambiaPP() {
        tile.setSlotToReturn(new FakeTurnOrderSlot(5));
        player.setPP(8);
        strategy.onEndRound(player);
        assertEquals(8, player.getPP());
    }

    // ── Hook no-op ────────────────────────────────────────────────────────────

    @Test
    void onCardAdded_noOp() {
        strategy.onCardAdded(player);
        assertEquals(0, player.getFood());
        assertEquals(0, player.getPP());
    }

    @Test
    void onHunterEvent_noOp() {
        strategy.onHunterEvent(player);
        assertEquals(0, player.getFood());
    }

    @Test
    void onEndGame_noOp() {
        strategy.onEndGame(player);
        assertEquals(0, player.getPP());
    }
}