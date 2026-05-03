package it.polimi.ingsw.is26am41.Model.Cards.Decks;

import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class BuildingDeckTest {

    private BuildingInterface building() {
        return mock(BuildingInterface.class);
    }

    @Nested
    @DisplayName("Reveal by era")
    class RevealByEraTest {

        @Test
        @DisplayName("revealEra returns Era I buildings in original order")
        void revealEraReturnsEraIBuildingsInOriginalOrder() {
            BuildingInterface first = building();
            BuildingInterface second = building();

            BuildingDeck deck = new BuildingDeck(
                    new ArrayList<>(List.of(first, second)),
                    new ArrayList<>(),
                    new ArrayList<>()
            );

            assertEquals(List.of(first, second), deck.revealEra(Era.I));
        }

        @Test
        @DisplayName("revealEra returns Era II buildings in original order")
        void revealEraReturnsEraIIBuildingsInOriginalOrder() {
            BuildingInterface first = building();
            BuildingInterface second = building();

            BuildingDeck deck = new BuildingDeck(
                    new ArrayList<>(),
                    new ArrayList<>(List.of(first, second)),
                    new ArrayList<>()
            );

            assertEquals(List.of(first, second), deck.revealEra(Era.II));
        }

        @Test
        @DisplayName("revealEra returns Era III buildings in original order")
        void revealEraReturnsEraIIIBuildingsInOriginalOrder() {
            BuildingInterface first = building();
            BuildingInterface second = building();

            BuildingDeck deck = new BuildingDeck(
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>(List.of(first, second))
            );

            assertEquals(List.of(first, second), deck.revealEra(Era.III));
        }

        @Test
        @DisplayName("revealEra returns empty list for an empty era")
        void revealEraReturnsEmptyListForEmptyEra() {
            BuildingInterface eraIBuilding = building();

            BuildingDeck deck = new BuildingDeck(
                    new ArrayList<>(List.of(eraIBuilding)),
                    new ArrayList<>(),
                    new ArrayList<>()
            );

            assertTrue(deck.revealEra(Era.II).isEmpty());
            assertTrue(deck.revealEra(Era.III).isEmpty());
        }
    }

    @Nested
    @DisplayName("Defensive copies")
    class DefensiveCopyTest {

        @Test
        @DisplayName("Constructor copies input lists so later external changes do not affect the deck")
        void constructorCopiesInputLists() {
            BuildingInterface first = building();
            BuildingInterface second = building();

            ArrayList<BuildingInterface> eraI = new ArrayList<>(List.of(first));
            ArrayList<BuildingInterface> eraII = new ArrayList<>();
            ArrayList<BuildingInterface> eraIII = new ArrayList<>();

            BuildingDeck deck = new BuildingDeck(eraI, eraII, eraIII);

            eraI.add(second);
            eraII.add(second);
            eraIII.add(second);

            assertEquals(List.of(first), deck.revealEra(Era.I));
            assertTrue(deck.revealEra(Era.II).isEmpty());
            assertTrue(deck.revealEra(Era.III).isEmpty());
        }

        @Test
        @DisplayName("revealEra returns a defensive copy so clearing returned list does not alter the deck")
        void revealEraReturnsDefensiveCopy() {
            BuildingInterface first = building();
            BuildingInterface second = building();

            BuildingDeck deck = new BuildingDeck(
                    new ArrayList<>(List.of(first, second)),
                    new ArrayList<>(),
                    new ArrayList<>()
            );

            ArrayList<BuildingInterface> revealed = deck.revealEra(Era.I);
            revealed.clear();

            assertEquals(List.of(first, second), deck.revealEra(Era.I));
        }

        @Test
        @DisplayName("Different revealEra calls return independent lists")
        void differentRevealCallsReturnIndependentLists() {
            BuildingInterface first = building();

            BuildingDeck deck = new BuildingDeck(
                    new ArrayList<>(List.of(first)),
                    new ArrayList<>(),
                    new ArrayList<>()
            );

            ArrayList<BuildingInterface> firstReveal = deck.revealEra(Era.I);
            ArrayList<BuildingInterface> secondReveal = deck.revealEra(Era.I);

            firstReveal.clear();

            assertEquals(List.of(first), secondReveal);
            assertEquals(List.of(first), deck.revealEra(Era.I));
        }
    }
}