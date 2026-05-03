package it.polimi.ingsw.is26am41.BoardFactory;

import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.BuildingDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Decks.TribeDeckInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.TribeCardInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("BoardFactory")
class BoardFactoryTest {

    private static BoardFactory factory;

    @BeforeAll
    static void init() {
        factory = new BoardFactory();
    }

    @Nested
    @DisplayName("buildTribeDeck")
    class BuildTribeDeckTest {

        private ArrayList<TribeCardInterface> drainDeck(TribeDeckInterface deck) {
            return deck.draw(Integer.MAX_VALUE);
        }

        @Test
        @DisplayName("nessun character con minPlayers > numPlayers è incluso nel deck")
        void noCharacterExceedsMinPlayers() {
            for (int p = 2; p <= 5; p++) {
                ArrayList<TribeCardInterface> cards = drainDeck(factory.buildTribeDeck(p));
                final int players = p;

                for (TribeCardInterface card : cards) {
                    if (card instanceof CharacterInterface character) {
                        assertTrue(
                                character.getMinPlayers() <= players,
                                "Character id=" + character.getId()
                                        + " ha minPlayers=" + character.getMinPlayers()
                                        + " ma il deck è per " + players + " giocatori"
                        );
                    }
                }
            }
        }

        @Test
        @DisplayName("il numero di character cards cresce o rimane uguale all'aumentare di numPlayers")
        void characterCountIsMonotoneInNumPlayers() {
            long previousCount = 0;

            for (int p = 2; p <= 5; p++) {
                long currentCount = drainDeck(factory.buildTribeDeck(p)).stream()
                        .filter(card -> card instanceof CharacterInterface)
                        .count();

                assertTrue(
                        currentCount >= previousCount,
                        "Deck per " + p + " giocatori ha " + currentCount
                                + " character cards, meno del deck precedente (" + previousCount + ")"
                );

                previousCount = currentCount;
            }
        }

        @Test
        @DisplayName("i 2 final event occupano esattamente le ultime 2 posizioni del deck")
        void finalEventsAreLastTwo() {
            for (int p = 2; p <= 5; p++) {
                ArrayList<TribeCardInterface> cards = drainDeck(factory.buildTribeDeck(p));
                int size = cards.size();

                assertTrue(size >= 2, "Deck troppo piccolo per " + p + " giocatori");

                TribeCardInterface secondLast = cards.get(size - 2);
                TribeCardInterface last = cards.get(size - 1);

                assertInstanceOf(EventInterface.class, secondLast);
                assertInstanceOf(EventInterface.class, last);

                assertTrue(((EventInterface) secondLast).isFinal());
                assertTrue(((EventInterface) last).isFinal());
            }
        }

        @Test
        @DisplayName("nessun final event compare prima delle ultime 2 posizioni")
        void noFinalEventBeforeLastTwo() {
            ArrayList<TribeCardInterface> cards = drainDeck(factory.buildTribeDeck(4));
            int size = cards.size();

            for (int i = 0; i < size - 2; i++) {
                if (cards.get(i) instanceof EventInterface event) {
                    assertFalse(
                            event.isFinal(),
                            "Final event trovato alla posizione " + i
                                    + ", ma i final event devono essere solo nelle ultime 2 posizioni"
                    );
                }
            }
        }

        @Test
        @DisplayName("le ere sono raggruppate nell'ordine I → II → III prima dei final event")
        void eraOrderingIsRespected() {
            ArrayList<TribeCardInterface> cards = drainDeck(factory.buildTribeDeck(4));
            List<TribeCardInterface> nonFinalCards = cards.subList(0, cards.size() - 2);

            int lastEraI = -1;
            int firstEraII = Integer.MAX_VALUE;
            int lastEraII = -1;
            int firstEraIII = Integer.MAX_VALUE;

            for (int i = 0; i < nonFinalCards.size(); i++) {
                Era era = nonFinalCards.get(i).getEra();

                switch (era) {
                    case I -> lastEraI = i;
                    case II -> {
                        firstEraII = Math.min(firstEraII, i);
                        lastEraII = i;
                    }
                    case III -> firstEraIII = Math.min(firstEraIII, i);
                }
            }

            if (lastEraI >= 0 && firstEraII < Integer.MAX_VALUE) {
                assertTrue(
                        lastEraI < firstEraII,
                        "Una carta Era I appare dopo una carta Era II"
                );
            }

            if (lastEraII >= 0 && firstEraIII < Integer.MAX_VALUE) {
                assertTrue(
                        lastEraII < firstEraIII,
                        "Una carta Era II appare dopo una carta Era III"
                );
            }
        }

        @Test
        @DisplayName("la dimensione totale del deck è coerente con i dati del repository")
        void deckTotalSizeMatchesExpected() {
            int numPlayers = 3;
            CardRepository repository = new CardRepository();

            long eligibleCharacters = repository.getAllCharacterCards().stream()
                    .filter(character -> character.getMinPlayers() <= numPlayers)
                    .count();

            long regularEvents = repository.getAllEventCards().stream()
                    .filter(event -> !event.isFinal())
                    .count();

            long finalEvents = repository.getAllEventCards().stream()
                    .filter(EventInterface::isFinal)
                    .count();

            long expectedSize = eligibleCharacters + regularEvents + finalEvents;
            long actualSize = drainDeck(factory.buildTribeDeck(numPlayers)).size();

            assertEquals(expectedSize, actualSize);
        }

        @Test
        @DisplayName("numPlayers < 2 o > 5 lancia IllegalArgumentException")
        void invalidPlayerCountThrows() {
            assertThrows(IllegalArgumentException.class, () -> factory.buildTribeDeck(1));
            assertThrows(IllegalArgumentException.class, () -> factory.buildTribeDeck(6));
            assertThrows(IllegalArgumentException.class, () -> factory.buildTribeDeck(0));
            assertThrows(IllegalArgumentException.class, () -> factory.buildTribeDeck(-1));
        }

        @Test
        @DisplayName("numPlayers=2 e numPlayers=5 sono boundary validi")
        void boundaryPlayerCountsAreAccepted() {
            assertDoesNotThrow(() -> factory.buildTribeDeck(2));
            assertDoesNotThrow(() -> factory.buildTribeDeck(5));
        }
    }

    @Nested
    @DisplayName("buildBuildingDeck")
    class BuildBuildingDeckTest {

        @Test
        @DisplayName("2 giocatori: revealEra restituisce 1, 2, 3 carte")
        void twoPlayersExactCounts() {
            BuildingDeckInterface deck = factory.buildBuildingDeck(2);

            assertEquals(1, deck.revealEra(Era.I).size());
            assertEquals(2, deck.revealEra(Era.II).size());
            assertEquals(3, deck.revealEra(Era.III).size());
        }

        @Test
        @DisplayName("3 giocatori: revealEra restituisce 2, 2, 4 carte")
        void threePlayersExactCounts() {
            BuildingDeckInterface deck = factory.buildBuildingDeck(3);

            assertEquals(2, deck.revealEra(Era.I).size());
            assertEquals(2, deck.revealEra(Era.II).size());
            assertEquals(4, deck.revealEra(Era.III).size());
        }

        @Test
        @DisplayName("4 giocatori: revealEra restituisce 2, 3, 4 carte")
        void fourPlayersExactCounts() {
            BuildingDeckInterface deck = factory.buildBuildingDeck(4);

            assertEquals(2, deck.revealEra(Era.I).size());
            assertEquals(3, deck.revealEra(Era.II).size());
            assertEquals(4, deck.revealEra(Era.III).size());
        }

        @Test
        @DisplayName("5 giocatori: revealEra restituisce 2, 3, 5 carte")
        void fivePlayersExactCounts() {
            BuildingDeckInterface deck = factory.buildBuildingDeck(5);

            assertEquals(2, deck.revealEra(Era.I).size());
            assertEquals(3, deck.revealEra(Era.II).size());
            assertEquals(5, deck.revealEra(Era.III).size());
        }

        @Test
        @DisplayName("ogni carta rivelata appartiene all'era corretta")
        void noCrossEraContamination() {
            BuildingDeckInterface deck = factory.buildBuildingDeck(4);

            for (BuildingInterface building : deck.revealEra(Era.I)) {
                assertEquals(Era.I, building.getEra());
            }

            for (BuildingInterface building : deck.revealEra(Era.II)) {
                assertEquals(Era.II, building.getEra());
            }

            for (BuildingInterface building : deck.revealEra(Era.III)) {
                assertEquals(Era.III, building.getEra());
            }
        }

        @Test
        @DisplayName("i conteggi per era sono stabili tra due build consecutive")
        void countsAreStableAcrossShuffles() {
            BuildingDeckInterface first = factory.buildBuildingDeck(4);
            BuildingDeckInterface second = factory.buildBuildingDeck(4);

            assertEquals(first.revealEra(Era.I).size(), second.revealEra(Era.I).size());
            assertEquals(first.revealEra(Era.II).size(), second.revealEra(Era.II).size());
            assertEquals(first.revealEra(Era.III).size(), second.revealEra(Era.III).size());
        }

        @Test
        @DisplayName("numPlayers < 2 o > 5 lancia IllegalArgumentException")
        void invalidPlayerCountThrows() {
            assertThrows(IllegalArgumentException.class, () -> factory.buildBuildingDeck(1));
            assertThrows(IllegalArgumentException.class, () -> factory.buildBuildingDeck(6));
            assertThrows(IllegalArgumentException.class, () -> factory.buildBuildingDeck(0));
            assertThrows(IllegalArgumentException.class, () -> factory.buildBuildingDeck(-1));
        }

        @Test
        @DisplayName("lancia IllegalStateException se non ci sono abbastanza building Era I")
        void throwsWhenEraIBuildingsAreNotEnough() {
            BoardFactory controlledFactory = new BoardFactory();
            CardRepository repository = mock(CardRepository.class);

            when(repository.getAllBuildingCards()).thenReturn(List.of());

            controlledFactory.cardRepository = repository;

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> controlledFactory.buildBuildingDeck(2)
            );

            assertEquals("Not enough I building cards: need 1, available 0", exception.getMessage());
        }

        @Test
        @DisplayName("lancia IllegalStateException se mancano building per una specifica era richiesta")
        void throwsWhenRequiredEraPoolIsTooSmall() {
            BoardFactory controlledFactory = new BoardFactory();
            CardRepository repository = mock(CardRepository.class);

            BuildingInterface eraIBuilding = mock(BuildingInterface.class);
            when(eraIBuilding.getEra()).thenReturn(Era.I);

            when(repository.getAllBuildingCards()).thenReturn(List.of(eraIBuilding));

            controlledFactory.cardRepository = repository;

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> controlledFactory.buildBuildingDeck(2)
            );

            assertEquals("Not enough II building cards: need 2, available 0", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("buildOfferTrack")
    class BuildOfferTrackTest {

        @Test
        @DisplayName("solo tile con minPlayers <= numPlayers sono incluse nel track")
        void onlyEligibleTilesIncluded() {
            for (int p = 2; p <= 5; p++) {
                List<OfferTileInterface> tiles = factory.buildOfferTrack(p).getTilesInOrder();
                final int players = p;

                for (OfferTileInterface tile : tiles) {
                    assertTrue(
                            tile.getMinPlayers() <= players,
                            "Tile " + tile.getId() + " ha minPlayers=" + tile.getMinPlayers()
                                    + " ma il track è per " + players + " giocatori"
                    );
                }
            }
        }

        @Test
        @DisplayName("le tile sono ordinate per id crescente")
        void tilesAreSortedById() {
            List<OfferTileInterface> tiles = factory.buildOfferTrack(5).getTilesInOrder();

            for (int i = 0; i < tiles.size() - 1; i++) {
                assertTrue(
                        tiles.get(i).getId() < tiles.get(i + 1).getId(),
                        "Tile fuori ordine alla posizione " + i
                );
            }
        }

        @Test
        @DisplayName("il numero di tile è monotono crescente con numPlayers")
        void tileCountIsMonotoneInNumPlayers() {
            int previousCount = 0;

            for (int p = 2; p <= 5; p++) {
                int currentCount = factory.buildOfferTrack(p).getTilesInOrder().size();

                assertTrue(
                        currentCount >= previousCount,
                        "Track per " + p + " giocatori ha meno tile del precedente"
                );

                previousCount = currentCount;
            }
        }

        @Test
        @DisplayName("le tile sono copie indipendenti tra track diversi")
        void tilesAreIndependentCopies() {
            List<OfferTileInterface> firstTrack = factory.buildOfferTrack(3).getTilesInOrder();
            List<OfferTileInterface> secondTrack = factory.buildOfferTrack(3).getTilesInOrder();

            assertEquals(firstTrack.size(), secondTrack.size());

            for (int i = 0; i < firstTrack.size(); i++) {
                assertNotSame(
                        firstTrack.get(i),
                        secondTrack.get(i),
                        "Tile alla posizione " + i + " condivisa tra due track diversi"
                );
            }
        }

        @Test
        @DisplayName("numPlayers < 2 o > 5 lancia IllegalArgumentException")
        void invalidPlayerCountThrows() {
            assertThrows(IllegalArgumentException.class, () -> factory.buildOfferTrack(1));
            assertThrows(IllegalArgumentException.class, () -> factory.buildOfferTrack(6));
            assertThrows(IllegalArgumentException.class, () -> factory.buildOfferTrack(0));
            assertThrows(IllegalArgumentException.class, () -> factory.buildOfferTrack(-1));
        }
    }

    @Nested
    @DisplayName("buildTurnOrderTile")
    class BuildTurnOrderTileTest {

        @Test
        @DisplayName("il tile restituito ha esattamente numPlayers slot")
        void tileHasCorrectSlotCount() {
            for (int p = 2; p <= 5; p++) {
                TurnOrderTileInterface tile = factory.buildTurnOrderTile(p);

                assertEquals(
                        p,
                        tile.getSlots().size(),
                        "Tile per " + p + " giocatori ha un numero di slot sbagliato"
                );
            }
        }

        @Test
        @DisplayName("il tile restituito ha tutti gli slot liberi")
        void tileIsInitiallyFree() {
            assertTrue(factory.buildTurnOrderTile(3).areAllSlotsFree());
        }

        @Test
        @DisplayName("ogni chiamata restituisce un oggetto distinto")
        void returnedTileIsAFreshCopy() {
            TurnOrderTileInterface first = factory.buildTurnOrderTile(3);
            TurnOrderTileInterface second = factory.buildTurnOrderTile(3);

            assertNotSame(first, second);
        }

        @Test
        @DisplayName("gli slot del tile hanno posizioni distinte")
        void slotPositionsAreDistinct() {
            for (int p = 2; p <= 5; p++) {
                List<TurnOrderSlotInterface> slots = factory.buildTurnOrderTile(p).getSlots();

                long distinctPositions = slots.stream()
                        .map(TurnOrderSlotInterface::getPosition)
                        .distinct()
                        .count();

                assertEquals(slots.size(), distinctPositions);
            }
        }

        @Test
        @DisplayName("numPlayers < 2 o > 5 lancia IllegalArgumentException")
        void invalidPlayerCountThrows() {
            assertThrows(IllegalArgumentException.class, () -> factory.buildTurnOrderTile(1));
            assertThrows(IllegalArgumentException.class, () -> factory.buildTurnOrderTile(6));
            assertThrows(IllegalArgumentException.class, () -> factory.buildTurnOrderTile(0));
            assertThrows(IllegalArgumentException.class, () -> factory.buildTurnOrderTile(-1));
        }

        @Test
        @DisplayName("numPlayers=2 e numPlayers=5 sono boundary validi")
        void boundaryValuesAreAccepted() {
            assertDoesNotThrow(() -> factory.buildTurnOrderTile(2));
            assertDoesNotThrow(() -> factory.buildTurnOrderTile(5));
        }

        @Test
        @DisplayName("lancia IllegalStateException se il repository non contiene turn order tile")
        void throwsWhenRepositoryHasNoTurnOrderTiles() {
            BoardFactory controlledFactory = new BoardFactory();
            CardRepository repository = mock(CardRepository.class);

            when(repository.getAllTurnOrderTiles()).thenReturn(List.of());

            controlledFactory.cardRepository = repository;

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> controlledFactory.buildTurnOrderTile(4)
            );

            assertEquals("No turn order tile found for 4 players", exception.getMessage());
        }

        @Test
        @DisplayName("lancia IllegalStateException se nessun tile ha il numero corretto di slot")
        void throwsWhenNoTileMatchesSlotCount() {
            BoardFactory controlledFactory = new BoardFactory();
            CardRepository repository = mock(CardRepository.class);

            TurnOrderTileInterface wrongTile = mock(TurnOrderTileInterface.class);
            TurnOrderSlotInterface onlySlot = mock(TurnOrderSlotInterface.class);

            when(wrongTile.getSlots()).thenReturn(List.of(onlySlot));
            when(repository.getAllTurnOrderTiles()).thenReturn(List.of(wrongTile));

            controlledFactory.cardRepository = repository;

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> controlledFactory.buildTurnOrderTile(4)
            );

            assertEquals("No turn order tile found for 4 players", exception.getMessage());
            verify(wrongTile, never()).copy();
        }

        @Test
        @DisplayName("restituisce la copy del turn order tile corretto")
        void returnsCopyOfMatchingTile() {
            BoardFactory controlledFactory = new BoardFactory();
            CardRepository repository = mock(CardRepository.class);

            TurnOrderTileInterface matchingTile = mock(TurnOrderTileInterface.class);
            TurnOrderTileInterface copiedTile = mock(TurnOrderTileInterface.class);

            when(matchingTile.getSlots()).thenReturn(List.of(
                    mock(TurnOrderSlotInterface.class),
                    mock(TurnOrderSlotInterface.class),
                    mock(TurnOrderSlotInterface.class)
            ));
            when(matchingTile.copy()).thenReturn(copiedTile);
            when(repository.getAllTurnOrderTiles()).thenReturn(List.of(matchingTile));

            controlledFactory.cardRepository = repository;

            TurnOrderTileInterface result = controlledFactory.buildTurnOrderTile(3);

            assertSame(copiedTile, result);
            verify(matchingTile).copy();
        }
    }
}