package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakeCharacterCard;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakePlayer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test per SustenanceDiscount.
 * Comportamento: onSusEvent → aggiunge al BuildingContext uno sconto pari alla
 *                differenza tra il conteggio attuale e quello precedente.
 *                Se il conteggio non è cresciuto, non aggiunge nulla.
 */
class SustenanceDiscountTest {

    private FakePlayer player;

    @BeforeEach
    void setUp() { player = new FakePlayer(); }

    // helper: crea la strategia con una FakeCharacterCard che usa hunterCount
    private SustenanceDiscount hunterStrategy() {
        return new SustenanceDiscount(new FakeCharacterCard(t -> t.getHunterCount()));
    }

    // ── Prima chiamata ────────────────────────────────────────────────────────

    @Test
    void onSusEvent_primaChiamata_conteggioZero_nessunoSconto() {
        player.getFakeTribe().setHunterCount(0);
        SustenanceDiscount s = hunterStrategy();
        s.onSusEvent(player);
        assertEquals(0, player.getBContext().getSusDiscount());
    }

    @Test
    void onSusEvent_primaChiamata_conteggioDue_scontoAggiunto() {
        player.getFakeTribe().setHunterCount(2);
        SustenanceDiscount s = hunterStrategy();
        s.onSusEvent(player);
        assertEquals(2, player.getBContext().getSusDiscount());
    }

    // ── Seconda chiamata: delta ────────────────────────────────────────────────

    @Test
    void onSusEvent_conteggioIncrementato_aggiuntoDelta() {
        player.getFakeTribe().setHunterCount(2);
        SustenanceDiscount s = hunterStrategy();
        s.onSusEvent(player); // prev = 2, sconto = 2

        player.getFakeTribe().setHunterCount(5);
        s.onSusEvent(player); // delta = 3, sconto totale = 5
        assertEquals(5, player.getBContext().getSusDiscount());
    }

    @Test
    void onSusEvent_conteggioInvariato_nessunoScontoExtra() {
        player.getFakeTribe().setHunterCount(3);
        SustenanceDiscount s = hunterStrategy();
        s.onSusEvent(player);
        assertEquals(3, player.getBContext().getSusDiscount());

        s.onSusEvent(player); // stesso conteggio: toAdd = 0
        assertEquals(3, player.getBContext().getSusDiscount());
    }

    @Test
    void onSusEvent_conteggioDecresciuto_nessunoScontoExtra() {
        // Scenario anomalo: conta decresce (non dovrebbe accadere nel gioco,
        // ma la guardia toAdd > 0 lo gestisce correttamente)
        player.getFakeTribe().setHunterCount(4);
        SustenanceDiscount s = hunterStrategy();
        s.onSusEvent(player);
        assertEquals(4, player.getBContext().getSusDiscount());

        player.getFakeTribe().setHunterCount(2); // decrescita
        s.onSusEvent(player);
        assertEquals(4, player.getBContext().getSusDiscount()); // invariato
    }

    // ── Delega alla CharacterCard giusta ──────────────────────────────────────

    @Test
    void onSusEvent_usaGathererCount() {
        player.getFakeTribe().setGathererCount(3);
        SustenanceDiscount s = new SustenanceDiscount(
                new FakeCharacterCard(t -> t.getGathererCount()));
        s.onSusEvent(player);
        assertEquals(3, player.getBContext().getSusDiscount());
    }

    @Test
    void onSusEvent_usaArtistCount() {
        player.getFakeTribe().setArtistCount(5);
        SustenanceDiscount s = new SustenanceDiscount(
                new FakeCharacterCard(t -> t.getArtistCount()));
        s.onSusEvent(player);
        assertEquals(5, player.getBContext().getSusDiscount());
    }

    // ── Non tocca food / PP ───────────────────────────────────────────────────

    @Test
    void onSusEvent_nonCambiaFood() {
        player.setFood(7);
        player.getFakeTribe().setHunterCount(2);
        hunterStrategy().onSusEvent(player);
        assertEquals(7, player.getFood());
    }

    @Test
    void onSusEvent_nonCambiaPP() {
        player.setPP(5);
        player.getFakeTribe().setHunterCount(2);
        hunterStrategy().onSusEvent(player);
        assertEquals(5, player.getPP());
    }

    // ── Hook no-op ────────────────────────────────────────────────────────────

    @Test
    void onHunterEvent_noOp() {
        player.getFakeTribe().setHunterCount(5);
        hunterStrategy().onHunterEvent(player);
        assertEquals(0, player.getBContext().getSusDiscount());
    }

    @Test
    void onEndGame_noOp() {
        player.getFakeTribe().setHunterCount(5);
        hunterStrategy().onEndGame(player);
        assertEquals(0, player.getPP());
        assertEquals(0, player.getBContext().getSusDiscount());
    }
}