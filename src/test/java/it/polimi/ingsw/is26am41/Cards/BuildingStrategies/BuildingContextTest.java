package it.polimi.ingsw.is26am41.Cards.BuildingStrategies;

import it.polimi.ingsw.is26am41.Cards.BuildingStrategies.BuildingContext.AddedValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for BuildingContext.
 *
 * Covers:
 *  - addAddedValue / hasAddedValue for every enum constant
 *  - addSusDiscount / getSusDiscount accumulation
 *  - reset clears both addedValues and susDiscount
 *  - idempotent add (Set semantics)
 *  - independent values do not interfere
 */
class BuildingContextTest {

    private BuildingContext ctx;

    @BeforeEach
    void setUp() {
        ctx = new BuildingContext();
    }

    // ── Initial state ─────────────────────────────────────────────────────────

    @Test
    void initialState_noAddedValues() {
        for (AddedValue av : AddedValue.values()) {
            assertFalse(ctx.hasAddedValue(av), "No value should be present initially: " + av);
        }
    }

    @Test
    void initialState_susDiscountIsZero() {
        assertEquals(0, ctx.getSusDiscount());
    }

    // ── addAddedValue / hasAddedValue ─────────────────────────────────────────

    @Test
    void addAddedValue_shamanImmunity() {
        ctx.addAddedValue(AddedValue.SHAMAN_IMMUNITY);
        assertTrue(ctx.hasAddedValue(AddedValue.SHAMAN_IMMUNITY));
    }

    @Test
    void addAddedValue_shamanDoubleWin() {
        ctx.addAddedValue(AddedValue.SHAMAN_DOUBLE_WIN);
        assertTrue(ctx.hasAddedValue(AddedValue.SHAMAN_DOUBLE_WIN));
    }

    @Test
    void addAddedValue_extraPick() {
        ctx.addAddedValue(AddedValue.EXTRA_PICK);
        assertTrue(ctx.hasAddedValue(AddedValue.EXTRA_PICK));
    }

    @Test
    void addAddedValue_shamanStarsBonus() {
        ctx.addAddedValue(AddedValue.SHAMAN_STARS_BONUS);
        assertTrue(ctx.hasAddedValue(AddedValue.SHAMAN_STARS_BONUS));
    }

    @Test
    void addAddedValue_isIdempotent() {
        ctx.addAddedValue(AddedValue.EXTRA_PICK);
        ctx.addAddedValue(AddedValue.EXTRA_PICK);
        assertTrue(ctx.hasAddedValue(AddedValue.EXTRA_PICK));
        // all others still absent
        assertFalse(ctx.hasAddedValue(AddedValue.SHAMAN_IMMUNITY));
        assertFalse(ctx.hasAddedValue(AddedValue.SHAMAN_DOUBLE_WIN));
        assertFalse(ctx.hasAddedValue(AddedValue.SHAMAN_STARS_BONUS));
    }

    @Test
    void addAddedValue_multipleValues_independentlyTracked() {
        ctx.addAddedValue(AddedValue.SHAMAN_IMMUNITY);
        ctx.addAddedValue(AddedValue.EXTRA_PICK);

        assertTrue(ctx.hasAddedValue(AddedValue.SHAMAN_IMMUNITY));
        assertTrue(ctx.hasAddedValue(AddedValue.EXTRA_PICK));
        assertFalse(ctx.hasAddedValue(AddedValue.SHAMAN_DOUBLE_WIN));
        assertFalse(ctx.hasAddedValue(AddedValue.SHAMAN_STARS_BONUS));
    }

    // ── addSusDiscount / getSusDiscount ───────────────────────────────────────

    @Test
    void addSusDiscount_single() {
        ctx.addSusDiscount(3);
        assertEquals(3, ctx.getSusDiscount());
    }

    @Test
    void addSusDiscount_accumulates() {
        ctx.addSusDiscount(2);
        ctx.addSusDiscount(5);
        assertEquals(7, ctx.getSusDiscount());
    }

    @Test
    void addSusDiscount_zero_hasNoEffect() {
        ctx.addSusDiscount(4);
        ctx.addSusDiscount(0);
        assertEquals(4, ctx.getSusDiscount());
    }

    // ── reset ─────────────────────────────────────────────────────────────────

    @Test
    void reset_clearsAllAddedValues() {
        ctx.addAddedValue(AddedValue.SHAMAN_IMMUNITY);
        ctx.addAddedValue(AddedValue.EXTRA_PICK);
        ctx.reset();

        for (AddedValue av : AddedValue.values()) {
            assertFalse(ctx.hasAddedValue(av), "After reset, no value should be present: " + av);
        }
    }

    @Test
    void reset_clearsSusDiscount() {
        ctx.addSusDiscount(10);
        ctx.reset();
        assertEquals(0, ctx.getSusDiscount());
    }

    @Test
    void reset_thenAddAgain_works() {
        ctx.addAddedValue(AddedValue.EXTRA_PICK);
        ctx.addSusDiscount(5);
        ctx.reset();

        ctx.addAddedValue(AddedValue.SHAMAN_DOUBLE_WIN);
        ctx.addSusDiscount(2);

        assertTrue(ctx.hasAddedValue(AddedValue.SHAMAN_DOUBLE_WIN));
        assertFalse(ctx.hasAddedValue(AddedValue.EXTRA_PICK));
        assertEquals(2, ctx.getSusDiscount());
    }
}
