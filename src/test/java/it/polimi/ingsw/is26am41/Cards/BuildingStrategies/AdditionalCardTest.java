package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.AdditionalCard;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext.AddedValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakePlayer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per AdditionalCard.
 * Comportamento: onEndRound → aggiunge EXTRA_PICK al BuildingContext del player.
 */
class AdditionalCardTest {

    private AdditionalCard strategy;
    private FakePlayer player;

    @BeforeEach
    void setUp() {
        strategy = new AdditionalCard();
        player   = new FakePlayer();
    }

    // ── onEndRound ────────────────────────────────────────────────────────────

    @Test
    void onEndRound_aggiunge_EXTRA_PICK() {
        assertFalse(player.getBContext().hasAddedValue(AddedValue.EXTRA_PICK),
                "EXTRA_PICK non deve essere presente prima della chiamata");
        strategy.onEndRound(player);
        assertTrue(player.getBContext().hasAddedValue(AddedValue.EXTRA_PICK));
    }

    @Test
    void onEndRound_dueVolte_EXTRA_PICK_rimanePresente() {
        strategy.onEndRound(player);
        strategy.onEndRound(player); // Set: idempotente
        assertTrue(player.getBContext().hasAddedValue(AddedValue.EXTRA_PICK));
    }

    @Test
    void onEndRound_nonAggiunteAltriAddedValues() {
        strategy.onEndRound(player);
        assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_IMMUNITY));
        assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_DOUBLE_WIN));
        assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_STARS_BONUS));
    }

    @Test
    void onEndRound_nonCambiaFood() {
        player.setFood(10);
        strategy.onEndRound(player);
        assertEquals(10, player.getFood());
    }

    @Test
    void onEndRound_nonCambiaPP() {
        player.setPP(5);
        strategy.onEndRound(player);
        assertEquals(5, player.getPP());
    }

    // ── Hook no-op ────────────────────────────────────────────────────────────

    @Test
    void onCardAdded_noOp() {
        strategy.onCardAdded(player);
        assertFalse(player.getBContext().hasAddedValue(AddedValue.EXTRA_PICK));
        assertEquals(0, player.getFood());
        assertEquals(0, player.getPP());
    }

    @Test
    void onHunterEvent_noOp() {
        strategy.onHunterEvent(player);
        assertEquals(0, player.getFood());
        assertEquals(0, player.getPP());
    }

    @Test
    void onArtistEvent_noOp() {
        strategy.onArtistEvent(player);
        assertEquals(0, player.getFood());
        assertEquals(0, player.getPP());
    }

    @Test
    void onShamanEvent_noOp() {
        strategy.onShamanEvent(player);
        assertFalse(player.getBContext().hasAddedValue(AddedValue.SHAMAN_IMMUNITY));
        assertEquals(0, player.getFood());
        assertEquals(0, player.getPP());
    }

    @Test
    void onSusEvent_noOp() {
        strategy.onSusEvent(player);
        assertEquals(0, player.getFood());
        assertEquals(0, player.getPP());
    }

    @Test
    void onEndGame_noOp() {
        strategy.onEndGame(player);
        assertEquals(0, player.getFood());
        assertEquals(0, player.getPP());
    }
}
