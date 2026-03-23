package it.polimi.ingsw.is26am41.Board;

import it.polimi.ingsw.is26am41.Player.Totem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TurnOrderTile")
class TurnOrderTileTest {

    // ── helpers ───────────────────────────────────────────────────────────────

    /** Build a TurnOrderTile with N free slots (ham=1, pp=0 for all). */
    private TurnOrderTile buildTile(int numSlots) {
        List<TurnOrderSlot> slots = new ArrayList<>();
        for (int i = 0; i < numSlots; i++) {
            slots.add(new TurnOrderSlot(1, 0));
        }
        return new TurnOrderTile(slots);
    }

    /** Build a TurnOrderTile pre-populated with the given totems in order. */
    private TurnOrderTile buildTileWithTotems(Totem... totems) {
        List<TurnOrderSlot> slots = new ArrayList<>();
        for (Totem t : totems) {
            TurnOrderSlot slot = new TurnOrderSlot(1, 0);
            slot.setTotem(t);
            slots.add(slot);
        }
        return new TurnOrderTile(slots);
    }

    // ── fixtures ──────────────────────────────────────────────────────────────

    private TurnOrderTile allFree;    // 3 free slots
    private TurnOrderTile allBusy;    // 3 busy slots: RED, BLUE, GREEN in order
    private TurnOrderTile mixed;      // slot0=RED(busy), slot1=free, slot2=GREEN(busy)

    @BeforeEach
    void setUp() {
        allFree = buildTile(3);
        allBusy = buildTileWithTotems(Totem.RED, Totem.BLUE, Totem.WHITE);

        // mixed: manually set first and third
        List<TurnOrderSlot> mixedSlots = new ArrayList<>();
        TurnOrderSlot s0 = new TurnOrderSlot(2, 0); s0.setTotem(Totem.RED);
        TurnOrderSlot s1 = new TurnOrderSlot(1, 0);                          // free
        TurnOrderSlot s2 = new TurnOrderSlot(0, 0); s2.setTotem(Totem.WHITE);
        mixedSlots.add(s0);
        mixedSlots.add(s1);
        mixedSlots.add(s2);
        mixed = new TurnOrderTile(mixedSlots);
    }

    // ── getOrder() ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("getOrder()")
    class GetOrder {

        @Test
        @DisplayName("returns empty list when all slots are free")
        void emptyWhenAllFree() {
            assertTrue(allFree.getOrder().isEmpty());
        }

        @Test
        @DisplayName("returns all totems in insertion order when all slots are busy")
        void allTotemsInOrderWhenAllBusy() {
            ArrayList<Totem> order = allBusy.getOrder();
            assertEquals(3, order.size());
            assertEquals(Totem.RED,   order.get(0));
            assertEquals(Totem.BLUE,  order.get(1));
            assertEquals(Totem.WHITE, order.get(2));
        }

        @Test
        @DisplayName("returns only busy-slot totems in mixed state")
        void onlyBusySlotsIncluded() {
            ArrayList<Totem> order = mixed.getOrder();
            assertEquals(2, order.size());
            assertEquals(Totem.RED,   order.get(0));
            assertEquals(Totem.WHITE, order.get(1));
        }

        @Test
        @DisplayName("returns a new ArrayList instance each call (not aliased)")
        void returnsNewInstanceEachCall() {
            ArrayList<Totem> first  = allBusy.getOrder();
            ArrayList<Totem> second = allBusy.getOrder();
            assertNotSame(first, second);
        }

        @Test
        @DisplayName("mutating the returned list does not affect internal state")
        void mutatingReturnedListDoesNotAffectInternalState() {
            ArrayList<Totem> order = allBusy.getOrder();
            order.clear();
            assertEquals(3, allBusy.getOrder().size());
        }

        @Test
        @DisplayName("reflects state after a slot is cleared mid-game")
        void reflectsStateAfterSlotCleared() {
            // allBusy: RED, BLUE, GREEN — clear BLUE's slot
            allBusy.getSlotByTotem(Totem.BLUE).clearOrderSlot();
            ArrayList<Totem> order = allBusy.getOrder();
            assertEquals(2, order.size());
            assertTrue(order.contains(Totem.RED));
            assertTrue(order.contains(Totem.WHITE));
            assertFalse(order.contains(Totem.BLUE));
        }

        @Test
        @DisplayName("single busy slot returns singleton list")
        void singleBusySlotReturnsSingleton() {
            TurnOrderTile tile = buildTile(1);
            tile.getSlots().get(0).setTotem(Totem.PURPLE);
            ArrayList<Totem> order = tile.getOrder();
            assertEquals(1, order.size());
            assertEquals(Totem.PURPLE, order.get(0));
        }
    }

    // ── getSlotByTotem() ──────────────────────────────────────────────────────

    @Nested
    @DisplayName("getSlotByTotem()")
    class GetSlotByTotem {

        @Test
        @DisplayName("returns the correct slot for an occupied totem")
        void returnsCorrectSlotForOccupiedTotem() {
            TurnOrderSlot slot = allBusy.getSlotByTotem(Totem.BLUE);
            assertNotNull(slot);
            assertEquals(Totem.BLUE, slot.getTotem());
        }

        @Test
        @DisplayName("throws IllegalStateException when totem is not present")
        void throwsWhenTotemNotPresent() {
            assertThrows(IllegalStateException.class,
                    () -> allFree.getSlotByTotem(Totem.RED));
        }

        @Test
        @DisplayName("throws after the totem's slot has been cleared")
        void throwsAfterSlotCleared() {
            allBusy.getSlotByTotem(Totem.RED).clearOrderSlot();
            assertThrows(IllegalStateException.class,
                    () -> allBusy.getSlotByTotem(Totem.RED));
        }

        @Test
        @DisplayName("returns the slot object that can be used to clear it")
        void returnedSlotCanBeCleared() {
            TurnOrderSlot slot = allBusy.getSlotByTotem(Totem.WHITE);
            slot.clearOrderSlot();
            assertFalse(slot.isBusy());
            assertNull(slot.getTotem());
        }

        @Test
        @DisplayName("works for every totem in a fully occupied tile")
        void worksForEveryTotemInFullyOccupiedTile() {
            for (Totem t : new Totem[]{Totem.RED, Totem.BLUE, Totem.WHITE}) {
                TurnOrderSlot slot = allBusy.getSlotByTotem(t);
                assertEquals(t, slot.getTotem());
            }
        }

        @Test
        @DisplayName("finds totem in mixed state (busy among free slots)")
        void findsTotemInMixedState() {
            TurnOrderSlot slot = mixed.getSlotByTotem(Totem.WHITE);
            assertEquals(Totem.WHITE, slot.getTotem());
        }
    }

    // ── getFirstFreeSlot() ────────────────────────────────────────────────────

    @Nested
    @DisplayName("getFirstFreeSlot()")
    class GetFirstFreeSlot {

        @Test
        @DisplayName("returns first slot when all are free")
        void returnsFirstSlotWhenAllFree() {
            TurnOrderSlot free = allFree.getFirstFreeSlot();
            assertFalse(free.isBusy());
        }

        @Test
        @DisplayName("throws when all slots are busy")
        void throwsWhenAllBusy() {
            assertThrows(IllegalStateException.class,
                    () -> allBusy.getFirstFreeSlot());
        }

        @Test
        @DisplayName("skips busy slots and returns first free in mixed tile")
        void skipsBusySlotsInMixedTile() {
            // mixed: slot0=RED(busy), slot1=free, slot2=GREEN(busy)
            TurnOrderSlot free = mixed.getFirstFreeSlot();
            assertFalse(free.isBusy());
        }

        @Test
        @DisplayName("after setting totem on returned slot it becomes busy")
        void afterSetTotemSlotIsBusy() {
            TurnOrderSlot free = allFree.getFirstFreeSlot();
            free.setTotem(Totem.PURPLE);
            assertTrue(free.isBusy());
        }

        @Test
        @DisplayName("successive calls return slots in order as each is filled")
        void successiveCallsReturnSlotsInOrder() {
            // PickCard scenario: first three calls should give slots 0, 1, 2
            TurnOrderSlot s0 = allFree.getFirstFreeSlot();
            s0.setTotem(Totem.RED);

            TurnOrderSlot s1 = allFree.getFirstFreeSlot();
            s1.setTotem(Totem.BLUE);

            TurnOrderSlot s2 = allFree.getFirstFreeSlot();
            s2.setTotem(Totem.WHITE);

            assertThrows(IllegalStateException.class,
                    () -> allFree.getFirstFreeSlot());
        }
    }

    // ── areAllSlotsFree() ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("areAllSlotsFree()")
    class AreAllSlotsFree {

        @Test
        @DisplayName("true when all slots are free")
        void trueWhenAllFree() {
            assertTrue(allFree.areAllSlotsFree());
        }

        @Test
        @DisplayName("false when all slots are busy")
        void falseWhenAllBusy() {
            assertFalse(allBusy.areAllSlotsFree());
        }

        @Test
        @DisplayName("false when at least one slot is busy")
        void falseWhenAtLeastOneBusy() {
            assertFalse(mixed.areAllSlotsFree());
        }

        @Test
        @DisplayName("becomes true after all busy slots are cleared (PlaceTotem end)")
        void trueAfterAllSlotsCleared() {
            allBusy.getSlotByTotem(Totem.RED).clearOrderSlot();
            allBusy.getSlotByTotem(Totem.BLUE).clearOrderSlot();
            allBusy.getSlotByTotem(Totem.WHITE).clearOrderSlot();
            assertTrue(allBusy.areAllSlotsFree());
        }

        @Test
        @DisplayName("single slot tile: true when free, false when busy")
        void singleSlotTile() {
            TurnOrderTile single = buildTile(1);
            assertTrue(single.areAllSlotsFree());
            single.getSlots().get(0).setTotem(Totem.RED);
            assertFalse(single.areAllSlotsFree());
        }
    }

    // ── getSlots() ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("getSlots()")
    class GetSlots {

        @Test
        @DisplayName("returns the full list with correct size")
        void returnsFullListWithCorrectSize() {
            assertEquals(3, allFree.getSlots().size());
        }

        @Test
        @DisplayName("returned list is live: mutations via slot objects are visible")
        void liveMutationsVisibleThroughGetSlots() {
            allFree.getSlots().get(0).setTotem(Totem.RED);
            assertEquals(Totem.RED, allFree.getSlots().get(0).getTotem());
        }
    }

    // ── Full PlaceTotem simulation ─────────────────────────────────────────────

    @Nested
    @DisplayName("PlaceTotem simulation (integration)")
    class PlaceTotemSimulation {

        @Test
        @DisplayName("full 3-player round: getOrder() → place → clearSlot → areAllSlotsFree")
        void fullThreePlayerRound() {
            // Game.init(): assign random order RED, BLUE, GREEN
            TurnOrderTile tile = buildTileWithTotems(Totem.RED, Totem.BLUE, Totem.WHITE);

            // PlaceTotemState: getOrder() once before the loop
            ArrayList<Totem> order = tile.getOrder();
            assertEquals(List.of(Totem.RED, Totem.BLUE, Totem.WHITE), order);

            // Simulate each player placing and slot clearing
            for (Totem t : order) {
                TurnOrderSlot slot = tile.getSlotByTotem(t);
                slot.clearOrderSlot();          // slot freed immediately
            }

            assertTrue(tile.areAllSlotsFree());
            assertTrue(tile.getOrder().isEmpty());
        }
    }
}