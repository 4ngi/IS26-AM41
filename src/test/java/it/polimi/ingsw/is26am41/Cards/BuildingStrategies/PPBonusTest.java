package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext.AddedValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakePlayer;

import static org.junit.jupiter.api.Assertions.*;

class PPBonusTest {

    private PPBonus strategy;
    private FakePlayer player;

    @BeforeEach void setUp() { strategy = new PPBonus(); player = new FakePlayer(); }

    // ── onEndGame ────────────────────────────────────────────────────────────
    @Test void onEndGame_aggiunte25PP() { strategy.onEndGame(player); assertEquals(25, player.getPP()); }
    @Test void onEndGame_conPPEsistenti_aggiunte25() { player.setPP(10); strategy.onEndGame(player); assertEquals(35, player.getPP()); }
    @Test void onEndGame_PPNegativi_aggiunte25() { player.setPP(-10); strategy.onEndGame(player); assertEquals(15, player.getPP()); }
    @Test void onEndGame_dueChiamate_50Totali() { strategy.onEndGame(player); strategy.onEndGame(player); assertEquals(50, player.getPP()); }
    @Test void onEndGame_nonCambiaFood() { player.setFood(8); strategy.onEndGame(player); assertEquals(8, player.getFood()); }
    @Test void onEndGame_nonToccaContext() {
        strategy.onEndGame(player);
        for (AddedValue av : AddedValue.values()) assertFalse(player.getBContext().hasAddedValue(av));
    }

    // ── no-op ────────────────────────────────────────────────────────────
    @Test void onCardAdded_noOp() { strategy.onCardAdded(player); assertEquals(0, player.getPP()); }
    @Test void onHunterEvent_noOp() { strategy.onHunterEvent(player); assertEquals(0, player.getPP()); assertEquals(0, player.getFood()); }
    @Test void onEndRound_noOp() { strategy.onEndRound(player); assertEquals(0, player.getPP()); }
}