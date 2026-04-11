package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext.AddedValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakePlayer;

import static org.junit.jupiter.api.Assertions.*;

class ShamanDoubleWinTest {

    private ShamanDoubleWin strategy;
    private FakePlayer player;

    @BeforeEach void setUp() { strategy = new ShamanDoubleWin(); player = new FakePlayer(); }

    // ── onShamanEvent ────────────────────────────────────────────────────────────
    @Test void onShamanEvent_aggiungeShamanDoubleWin() {
        assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_DOUBLE_WIN));
        strategy.onShamanEvent(player);
        assertTrue(player.getBContext().hasAddedValue(AddedValue.SHAMAN_DOUBLE_WIN));
    }
    @Test void onShamanEvent_dueVolte_valoreRimane() {
        strategy.onShamanEvent(player); strategy.onShamanEvent(player);
        assertTrue(player.getBContext().hasAddedValue(AddedValue.SHAMAN_DOUBLE_WIN));
    }
    @Test void onShamanEvent_nonAggiunteAltriValori() {
        strategy.onShamanEvent(player);
        assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_IMMUNITY));
        assertFalse(player.getBContext().hasAddedValue(AddedValue.EXTRA_PICK));
        assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_STARS_BONUS));
    }
    @Test void onShamanEvent_nonCambiaFood() { player.setFood(5); strategy.onShamanEvent(player); assertEquals(5, player.getFood()); }
    @Test void onShamanEvent_nonCambiaPP()  { player.setPP(4);  strategy.onShamanEvent(player); assertEquals(4, player.getPP()); }

    // ── no-op ────────────────────────────────────────────────────────────
    @Test void onHunterEvent_noOp() { strategy.onHunterEvent(player); assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_DOUBLE_WIN)); }
    @Test void onEndGame_noOp() { strategy.onEndGame(player); assertEquals(0, player.getPP()); }
    @Test void onCardAdded_noOp() { strategy.onCardAdded(player); assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_DOUBLE_WIN)); }
}