package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakeCharacterCard;
import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.FakeStuff.FakePlayer;

import static org.junit.jupiter.api.Assertions.*;

class PPPerCardTypeTest {

    private FakePlayer player;

    @BeforeEach void setUp() { player = new FakePlayer(); }

    @Test void onEndGame_conteggioZero_nessunPP() {
        PPPerCardType s = new PPPerCardType(new FakeCharacterCard(t -> 0), 5);
        player.setPP(10); s.onEndGame(player); assertEquals(10, player.getPP());
    }
    @Test void onEndGame_conteggio1_pointsPP4_aggiunge4() {
        PPPerCardType s = new PPPerCardType(new FakeCharacterCard(t -> 1), 4);
        s.onEndGame(player); assertEquals(4, player.getPP());
    }
    @Test void onEndGame_conteggio3_points3_aggiunge9() {
        PPPerCardType s = new PPPerCardType(new FakeCharacterCard(t -> 3), 3);
        s.onEndGame(player); assertEquals(9, player.getPP());
    }
    @Test void onEndGame_usaConteggioReale_tribù() {
        player.getFakeTribe().setHunterCount(4);
        PPPerCardType s = new PPPerCardType(new FakeCharacterCard(t -> t.getHunterCount()), 2);
        s.onEndGame(player); assertEquals(8, player.getPP());
    }
    @Test void onEndGame_pointsZero_nessunPPAncheConConteggio() {
        PPPerCardType s = new PPPerCardType(new FakeCharacterCard(t -> 5), 0);
        s.onEndGame(player); assertEquals(0, player.getPP());
    }
    @Test void onEndGame_dueChiamate_PPRaddoppiati() {
        PPPerCardType s = new PPPerCardType(new FakeCharacterCard(t -> 3), 4);
        s.onEndGame(player); s.onEndGame(player); assertEquals(24, player.getPP());
    }
    @Test void onEndGame_nonCambiaFood() {
        PPPerCardType s = new PPPerCardType(new FakeCharacterCard(t -> 3), 4);
        player.setFood(7); s.onEndGame(player); assertEquals(7, player.getFood());
    }
    @Test void onCardAdded_noOp() {
        PPPerCardType s = new PPPerCardType(new FakeCharacterCard(t -> 5), 5);
        s.onCardAdded(player); assertEquals(0, player.getPP());
    }
    @Test void onHunterEvent_noOp() {
        PPPerCardType s = new PPPerCardType(new FakeCharacterCard(t -> 5), 5);
        s.onHunterEvent(player); assertEquals(0, player.getPP());
    }
}