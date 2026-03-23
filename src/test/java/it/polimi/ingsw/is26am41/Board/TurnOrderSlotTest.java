package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TurnOrderSlot")
class TurnOrderSlotTest {

    // ── fixtures ──────────────────────────────────────────────────────────────

    private TurnOrderSlot normalSlot;   // ham=2,  pp=0  — standard bonus slot
    private TurnOrderSlot lastSlot;     // ham=-1, pp=-2 — sentinel last slot
    private TurnOrderSlot zeroSlot;     // ham=0,  pp=0  — no bonus, not last

    @BeforeEach
    void setUp() {
        normalSlot = new TurnOrderSlot(2,  0);
        lastSlot   = new TurnOrderSlot(-1, -2);
        zeroSlot   = new TurnOrderSlot(0,  0);
    }

    // ── Construction ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Initial state after construction")
    class InitialState {

        @Test
        @DisplayName("new slot is not busy")
        void newSlotIsNotBusy() {
            assertFalse(normalSlot.isBusy());
        }

        @Test
        @DisplayName("new slot has null totem")
        void newSlotHasNullTotem() {
            assertNull(normalSlot.getTotem());
        }

        @Test
        @DisplayName("ham is stored correctly for normal slot")
        void hamIsStoredCorrectly() {
            assertEquals(2, normalSlot.getHam());
        }

        @Test
        @DisplayName("pp is stored correctly for normal slot")
        void ppIsStoredCorrectly() {
            assertEquals(0, normalSlot.getPP());
        }

        @Test
        @DisplayName("ham=-1 stored correctly for last slot")
        void hamMinusOneStoredForLastSlot() {
            assertEquals(-1, lastSlot.getHam());
        }

        @Test
        @DisplayName("pp=-2 stored correctly for last slot")
        void ppMinusTwoStoredForLastSlot() {
            assertEquals(-2, lastSlot.getPP());
        }

        @Test
        @DisplayName("ham=0 stored correctly for zero-bonus slot")
        void hamZeroStoredCorrectly() {
            assertEquals(0, zeroSlot.getHam());
        }
    }

    // ── setTotem ──────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("setTotem()")
    class SetTotem {

        @Test
        @DisplayName("slot becomes busy after setTotem")
        void slotBecomesBusyAfterSetTotem() {
            normalSlot.setTotem(Totem.RED);
            assertTrue(normalSlot.isBusy());
        }

        @Test
        @DisplayName("getTotem returns the assigned totem")
        void getTotemReturnsAssignedTotem() {
            normalSlot.setTotem(Totem.BLUE);
            assertEquals(Totem.BLUE, normalSlot.getTotem());
        }

        @Test
        @DisplayName("setTotem on last slot also sets busy")
        void setTotemOnLastSlotSetsBusy() {
            lastSlot.setTotem(Totem.WHITE);
            assertTrue(lastSlot.isBusy());
            assertEquals(Totem.WHITE, lastSlot.getTotem());
        }

        @Test
        @DisplayName("overwriting totem replaces previous value")
        void overwritingTotemReplacesPreviousValue() {
            normalSlot.setTotem(Totem.RED);
            normalSlot.setTotem(Totem.YELLOW);
            assertEquals(Totem.YELLOW, normalSlot.getTotem());
            assertTrue(normalSlot.isBusy());
        }

        @Test
        @DisplayName("all totem values can be set without error")
        void allTotemValuesCanBeSet() {
            for (Totem t : Totem.values()) {
                TurnOrderSlot slot = new TurnOrderSlot(1, 0);
                slot.setTotem(t);
                assertEquals(t, slot.getTotem());
                assertTrue(slot.isBusy());
            }
        }
    }

    // ── clearOrderSlot ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("clearOrderSlot()")
    class ClearOrderSlot {

        @Test
        @DisplayName("slot becomes free after clear")
        void slotBecomesNotBusyAfterClear() {
            normalSlot.setTotem(Totem.RED);
            normalSlot.clearOrderSlot();
            assertFalse(normalSlot.isBusy());
        }

        @Test
        @DisplayName("totem is null after clear")
        void totemIsNullAfterClear() {
            normalSlot.setTotem(Totem.RED);
            normalSlot.clearOrderSlot();
            assertNull(normalSlot.getTotem());
        }

        @Test
        @DisplayName("clear on already-free slot is idempotent (no exception)")
        void clearOnFreeSlotIsIdempotent() {
            assertDoesNotThrow(() -> normalSlot.clearOrderSlot());
            assertFalse(normalSlot.isBusy());
            assertNull(normalSlot.getTotem());
        }

        @Test
        @DisplayName("repeated clears remain idempotent")
        void repeatedClearsAreIdempotent() {
            normalSlot.setTotem(Totem.PURPLE);
            normalSlot.clearOrderSlot();
            assertDoesNotThrow(() -> normalSlot.clearOrderSlot());
            assertFalse(normalSlot.isBusy());
            assertNull(normalSlot.getTotem());
        }

        @Test
        @DisplayName("slot can be reused after clear")
        void slotCanBeReusedAfterClear() {
            normalSlot.setTotem(Totem.RED);
            normalSlot.clearOrderSlot();
            normalSlot.setTotem(Totem.BLUE);
            assertTrue(normalSlot.isBusy());
            assertEquals(Totem.BLUE, normalSlot.getTotem());
        }
    }

    // ── ham sentinel / last-slot logic ────────────────────────────────────────

    @Nested
    @DisplayName("ham sentinel (last-slot detection)")
    class HamSentinel {

        @Test
        @DisplayName("ham==-1 identifies the last slot sentinel")
        void hamMinusOneIsLastSlotSentinel() {
            // isLastSlot() is currently commented out in production;
            // we test the sentinel value via getHam() so the test is ready
            // to migrate once the method is uncommented.
            assertEquals(-1, lastSlot.getHam());
        }

        @Test
        @DisplayName("ham>0 is a food bonus, not the last-slot sentinel")
        void hamPositiveIsNotLastSlot() {
            assertTrue(normalSlot.getHam() > 0);
        }

        @Test
        @DisplayName("ham==0 is neither a bonus nor the last-slot sentinel")
        void hamZeroIsNeutral() {
            assertEquals(0, zeroSlot.getHam());
        }

        @Test
        @DisplayName("pp==-2 accompanies ham==-1 on the last slot")
        void ppMinusTwoAccompaniesLastSlot() {
            assertEquals(-1, lastSlot.getHam());
            assertEquals(-2, lastSlot.getPP());
        }
    }
}