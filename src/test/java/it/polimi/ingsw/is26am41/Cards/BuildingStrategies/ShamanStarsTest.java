package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext.AddedValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakePlayer;

import static org.junit.jupiter.api.Assertions.*;

class ShamanStarsTest {

    private ShamanStars strategy;
    private FakePlayer player;

    @BeforeEach void setUp() { strategy = new ShamanStars(); player = new FakePlayer(); }

    // ── onShamanEvent ────────────────────────────────────────────────────────────
    @Test void onShamanEvent_aggiungeShamanStarsBonus() {
        assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_STARS_BONUS));
        strategy.onShamanEvent(player);
        assertTrue(player.getBContext().hasAddedValue(AddedValue.SHAMAN_STARS_BONUS));
    }
    @Test void onShamanEvent_dueVolte_flagRimane() {
        strategy.onShamanEvent(player); strategy.onShamanEvent(player);
        assertTrue(player.getBContext().hasAddedValue(AddedValue.SHAMAN_STARS_BONUS));
    }
    @Test void onShamanEvent_nonAggiunteAltriValori() {
        strategy.onShamanEvent(player);
        assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_IMMUNITY));
        assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_DOUBLE_WIN));
        assertFalse(player.getBContext().hasAddedValue(AddedValue.EXTRA_PICK));
    }
    @Test void onShamanEvent_nonCambiaFood() { player.setFood(6); strategy.onShamanEvent(player); assertEquals(6, player.getFood()); }
    @Test void onShamanEvent_nonCambiaPP()  { player.setPP(9);  strategy.onShamanEvent(player); assertEquals(9, player.getPP()); }

    // ── no-op ────────────────────────────────────────────────────────────
    @Test void onHunterEvent_noOp() { strategy.onHunterEvent(player); assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_STARS_BONUS)); }
    @Test void onArtistEvent_noOp() { strategy.onArtistEvent(player); assertEquals(0, player.getFood()); assertEquals(0, player.getPP()); }
    @Test void onEndGame_noOp()     { strategy.onEndGame(player); assertEquals(0, player.getPP()); }
    @Test void onEndRound_noOp()    { strategy.onEndRound(player); assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_STARS_BONUS)); }
}
