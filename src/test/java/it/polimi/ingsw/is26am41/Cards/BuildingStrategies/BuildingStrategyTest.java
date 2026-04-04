package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Player.Player;
import org.junit.jupiter.api.Test;

import static it.polimi.ingsw.is26am41.Player.Totem.PURPLE;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for BuildingStrategy interface default (no-op) methods.
 *
 * Every default method must leave player state completely unchanged.
 * We use an anonymous implementation that overrides nothing, verifying
 * that the defaults are safe no-ops.
 */
class BuildingStrategyTest {

    /** Minimal concrete implementation — overrides nothing. */
    private static final BuildingStrategy NO_OP = new BuildingStrategy() {};

    private Player player() {
        Player p = new Player("", PURPLE);
        p.addFood(10);
        p.addPP(5);
        return p;
    }

    @Test
    void onCardAdded_default_isNoOp() {
        Player p = player();
        NO_OP.onCardAdded(p);
        assertEquals(10, p.getFood());
        assertEquals(5,  p.getPP());
    }

    @Test
    void onHunterEvent_default_isNoOp() {
        Player p = player();
        NO_OP.onHunterEvent(p);
        assertEquals(10, p.getFood());
        assertEquals(5,  p.getPP());
    }

    @Test
    void onArtistEvent_default_isNoOp() {
        Player p = player();
        NO_OP.onArtistEvent(p);
        assertEquals(10, p.getFood());
        assertEquals(5,  p.getPP());
    }

    @Test
    void onShamanEvent_default_isNoOp() {
        Player p = player();
        NO_OP.onShamanEvent(p);
        assertEquals(10, p.getFood());
        assertEquals(5,  p.getPP());
    }

    @Test
    void onSusEvent_default_isNoOp() {
        Player p = player();
        NO_OP.onSusEvent(p);
        assertEquals(10, p.getFood());
        assertEquals(5,  p.getPP());
    }

    @Test
    void onEndRound_default_isNoOp() {
        Player p = player();
        NO_OP.onEndRound(p);
        assertEquals(10, p.getFood());
        assertEquals(5,  p.getPP());
    }

    @Test
    void onEndGame_default_isNoOp() {
        Player p = player();
        NO_OP.onEndGame(p);
        assertEquals(10, p.getFood());
        assertEquals(5,  p.getPP());
    }

    @Test
    void defaultMethods_doNotTouchBuildingContext() {
        Player p = player();
        NO_OP.onCardAdded(p);
        NO_OP.onHunterEvent(p);
        NO_OP.onArtistEvent(p);
        NO_OP.onShamanEvent(p);
        NO_OP.onSusEvent(p);
        NO_OP.onEndRound(p);
        NO_OP.onEndGame(p);

        for (it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext.AddedValue av
                : it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext.AddedValue.values()) {
            assertFalse(p.getBContext().hasAddedValue(av));
        }
        assertEquals(0, p.getBContext().getSusDiscount());
    }
}
