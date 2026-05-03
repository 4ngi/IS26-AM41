package it.polimi.ingsw.is26am41.BoardFactory;

import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


@DisplayName("CardRepository")
class CardRepositoryTest {

    private static CardRepository repo;

    @BeforeAll
    static void init() {
        repo = new CardRepository();
    }

    // =========================================================================
    // getAllCharacterCards
    // =========================================================================

    @Nested
    @DisplayName("getAllCharacterCards")
    class GetAllCharacterCardsTest {

        @Test
        @DisplayName("la lista non è vuota")
        void listIsNotEmpty() {
            assertFalse(repo.getAllCharacterCards().isEmpty());
        }

        /**
         * Collections.unmodifiableList lancia UnsupportedOperationException su add().
         * Questo verifica che il contratto difensivo sia rispettato.
         */
        @Test
        @DisplayName("la lista è unmodifiable: add() lancia UnsupportedOperationException")
        void listIsUnmodifiable() {
            assertThrows(UnsupportedOperationException.class,
                    () -> repo.getAllCharacterCards().add(null));
        }

        /**
         * Ogni carattere deve avere un ID unico. Un duplicato significherebbe
         * due carte con lo stesso ID in gioco — bug silenzioso in CardRow.getCardById().
         */
        @Test
        @DisplayName("tutti gli ID dei character sono unici")
        void characterIdsAreUnique() {
            Set<Integer> seen = new HashSet<>();
            for (CharacterInterface c : repo.getAllCharacterCards()) {
                assertTrue(seen.add(c.getId()),
                        "ID duplicato trovato: " + c.getId());
            }
        }

        /**
         * Tutte e tre le ere devono essere rappresentate nel pool di caratteri.
         * Un'era mancante renderebbe impossibile costruire il tribe deck.
         */
        @Test
        @DisplayName("tutte e tre le ere sono rappresentate nei character cards")
        void allErasPresent() {
            Set<Era> eras = new HashSet<>();
            repo.getAllCharacterCards().forEach(c -> eras.add(c.getEra()));
            assertTrue(eras.contains(Era.I),   "Nessuna carta Era I nei characters");
            assertTrue(eras.contains(Era.II),  "Nessuna carta Era II nei characters");
            assertTrue(eras.contains(Era.III), "Nessuna carta Era III nei characters");
        }

        /**
         * Ogni character deve avere minPlayers nel range [2,5].
         * Valori fuori range renderebbero il filtro in BoardFactory inutile o rotto.
         */
        @Test
        @DisplayName("ogni character ha minPlayers in [2,5]")
        void minPlayersInValidRange() {
            repo.getAllCharacterCards().forEach(c ->
                    assertTrue(c.getMinPlayers() >= 2 && c.getMinPlayers() <= 5,
                            "Character id=" + c.getId()
                                    + " ha minPlayers=" + c.getMinPlayers() + " fuori da [2,5]"));
        }

        /**
         * Almeno alcuni character devono avere minPlayers==2 (disponibili per tutti).
         * Se tutti richiedessero più di 2 giocatori, un game 2-player non avrebbe character.
         */
        @Test
        @DisplayName("almeno un character ha minPlayers=2 (disponibile per tutti i numPlayers)")
        void atLeastOneCharacterAvailableForTwoPlayers() {
            long count = repo.getAllCharacterCards().stream()
                    .filter(c -> c.getMinPlayers() <= 2)
                    .count();
            assertTrue(count > 0,
                    "Nessun character disponibile per giochi a 2 giocatori");
        }
    }

    // =========================================================================
    // getAllEventCards
    // =========================================================================

    @Nested
    @DisplayName("getAllEventCards")
    class GetAllEventCardsTest {

        @Test
        @DisplayName("la lista non è vuota")
        void listIsNotEmpty() {
            assertFalse(repo.getAllEventCards().isEmpty());
        }

        @Test
        @DisplayName("la lista è unmodifiable: add() lancia UnsupportedOperationException")
        void listIsUnmodifiable() {
            assertThrows(UnsupportedOperationException.class,
                    () -> repo.getAllEventCards().add(null));
        }

        /**
         * Il regolamento richiede esattamente 2 final event cards.
         * Un numero diverso romperebbe la struttura del tribe deck in BoardFactory.
         */
        @Test
        @DisplayName("ci sono esattamente 2 event cards con isFinal()==true")
        void exactlyTwoFinalEvents() {
            long count = repo.getAllEventCards().stream()
                    .filter(EventInterface::isFinal)
                    .count();
            assertEquals(2, count,
                    "Il regolamento richiede esattamente 2 final event cards");
        }

        /**
         * Gli event non-final devono coprire tutte e tre le ere,
         * altrimenti un'era del tribe deck non avrebbe eventi.
         */
        @Test
        @DisplayName("gli event non-final coprono tutte e tre le ere")
        void regularEventsCoversAllEras() {
            Set<Era> eras = new HashSet<>();
            repo.getAllEventCards().stream()
                    .filter(e -> !e.isFinal())
                    .forEach(e -> eras.add(e.getEra()));
            assertTrue(eras.contains(Era.I),   "Nessun event non-final in Era I");
            assertTrue(eras.contains(Era.II),  "Nessun event non-final in Era II");
            assertTrue(eras.contains(Era.III), "Nessun event non-final in Era III");
        }

        @Test
        @DisplayName("tutti gli ID degli event sono unici")
        void eventIdsAreUnique() {
            Set<Integer> seen = new HashSet<>();
            repo.getAllEventCards().forEach(e ->
                    assertTrue(seen.add(e.getId()),
                            "ID duplicato trovato: " + e.getId()));
        }
    }

    // =========================================================================
    // getAllBuildingCards
    // =========================================================================

    @Nested
    @DisplayName("getAllBuildingCards")
    class GetAllBuildingCardsTest {

        @Test
        @DisplayName("la lista non è vuota")
        void listIsNotEmpty() {
            assertFalse(repo.getAllBuildingCards().isEmpty());
        }

        @Test
        @DisplayName("la lista è unmodifiable: add() lancia UnsupportedOperationException")
        void listIsUnmodifiable() {
            assertThrows(UnsupportedOperationException.class,
                    () -> repo.getAllBuildingCards().add(null));
        }

        @Test
        @DisplayName("tutte e tre le ere sono rappresentate nei building cards")
        void allErasPresent() {
            Set<Era> eras = new HashSet<>();
            repo.getAllBuildingCards().forEach(b -> eras.add(b.getEra()));
            assertTrue(eras.contains(Era.I));
            assertTrue(eras.contains(Era.II));
            assertTrue(eras.contains(Era.III));
        }

        @Test
        @DisplayName("tutti gli ID dei building sono unici")
        void buildingIdsAreUnique() {
            Set<Integer> seen = new HashSet<>();
            repo.getAllBuildingCards().forEach(b ->
                    assertTrue(seen.add(b.getId()),
                            "ID duplicato trovato: " + b.getId()));
        }

        /**
         * Devono esserci almeno 5 building di Era III: il caso più esigente è
         * 5 giocatori che richiedono 5 carte Era III (tabella BUILDING_COUNTS).
         * Se ce ne fossero meno, BoardFactory lancerebbe IllegalStateException.
         */
        @Test
        @DisplayName("ci sono almeno 5 building di Era III (per il caso 5 giocatori)")
        void enoughEraIIIBuildingsForFivePlayers() {
            long count = repo.getAllBuildingCards().stream()
                    .filter(b -> b.getEra() == Era.III)
                    .count();
            assertTrue(count >= 5,
                    "Servono almeno 5 building Era III per un game a 5 giocatori, trovati: " + count);
        }

        /**
         * Devono esserci almeno 2 building di Era I (per 3+ giocatori).
         */
        @Test
        @DisplayName("ci sono almeno 2 building di Era I (per il caso 3+ giocatori)")
        void enoughEraIBuildingsForThreePlusPlayers() {
            long count = repo.getAllBuildingCards().stream()
                    .filter(b -> b.getEra() == Era.I)
                    .count();
            assertTrue(count >= 2,
                    "Servono almeno 2 building Era I, trovati: " + count);
        }
    }

    // =========================================================================
    // getAllOfferTiles
    // =========================================================================

    @Nested
    @DisplayName("getAllOfferTiles")
    class GetAllOfferTilesTest {

        @Test
        @DisplayName("la lista non è vuota")
        void listIsNotEmpty() {
            assertFalse(repo.getAllOfferTiles().isEmpty());
        }

        @Test
        @DisplayName("la lista è unmodifiable: add() lancia UnsupportedOperationException")
        void listIsUnmodifiable() {
            assertThrows(UnsupportedOperationException.class,
                    () -> repo.getAllOfferTiles().add(null));
        }

        /**
         * getId() su OfferTileInterface restituisce char (non int).
         * Ogni tile deve avere un ID (lettera) distinto.
         */
        @Test
        @DisplayName("tutti gli ID (char) delle offer tile sono unici")
        void tileIdsAreUnique() {
            Set<Character> seen = new HashSet<>();
            repo.getAllOfferTiles().forEach(t ->
                    assertTrue(seen.add(t.getId()),
                            "ID duplicato trovato: '" + t.getId() + "'"));
        }

        /**
         * Almeno una tile deve essere disponibile per giochi a 2 giocatori,
         * altrimenti buildOfferTrack(2) restituirebbe un track vuoto.
         */
        @Test
        @DisplayName("almeno una offer tile ha minPlayers <= 2")
        void atLeastOneTileForTwoPlayers() {
            long count = repo.getAllOfferTiles().stream()
                    .filter(t -> t.getMinPlayers() <= 2)
                    .count();
            assertTrue(count >= 1,
                    "Nessuna offer tile disponibile per giochi a 2 giocatori");
        }

        /**
         * Ogni tile deve avere minPlayers nel range [2,5].
         */
        @Test
        @DisplayName("ogni offer tile ha minPlayers in [2,5]")
        void minPlayersInValidRange() {
            repo.getAllOfferTiles().forEach(t ->
                    assertTrue(t.getMinPlayers() >= 2 && t.getMinPlayers() <= 5,
                            "Tile '" + t.getId() + "' ha minPlayers=" + t.getMinPlayers()));
        }
    }

    // =========================================================================
    // getAllTurnOrderTiles
    // =========================================================================

    @Nested
    @DisplayName("getAllTurnOrderTiles")
    class GetAllTurnOrderTilesTest {

        @Test
        @DisplayName("la lista non è vuota")
        void listIsNotEmpty() {
            assertFalse(repo.getAllTurnOrderTiles().isEmpty());
        }

        @Test
        @DisplayName("la lista è unmodifiable: add() lancia UnsupportedOperationException")
        void listIsUnmodifiable() {
            assertThrows(UnsupportedOperationException.class,
                    () -> repo.getAllTurnOrderTiles().add(null));
        }

        /**
         * Deve esistere esattamente un tile per ogni numPlayers valido [2,5].
         * BoardFactory usa findFirst() su questo filtro — se mancasse un tile
         * per un certo numPlayers, lancerebbe IllegalStateException in produzione.
         */
        @Test
        @DisplayName("esiste esattamente un tile per ogni numPlayers in [2,5]")
        void oneTilePerPlayerCount() {
            List<TurnOrderTileInterface> tiles = repo.getAllTurnOrderTiles();
            for (int p = 2; p <= 5; p++) {
                final int players = p;
                long count = tiles.stream()
                        .filter(t -> t.getSlots().size() == players)
                        .count();
                assertEquals(1, count,
                        "Atteso esattamente 1 tile per " + players
                                + " giocatori, trovati: " + count);
            }
        }

        /**
         * Ogni tile deve avere slot con posizioni distinte.
         * getPosition() è il metodo reale di TurnOrderSlotInterface.
         */
        @Test
        @DisplayName("ogni turn order tile ha slot con posizioni distinte")
        void slotsHaveDistinctPositions() {
            repo.getAllTurnOrderTiles().forEach(tile -> {
                Set<Integer> positions = new HashSet<>();
                tile.getSlots().forEach(slot ->
                        assertTrue(positions.add(slot.getPosition()),
                                "Posizione duplicata " + slot.getPosition()
                                        + " nello stesso tile"));
            });
        }

        /**
         * Ogni tile appena caricato deve avere tutti gli slot liberi
         * (nessun giocatore assegnato al momento del caricamento).
         */
        @Test
        @DisplayName("ogni turn order tile ha tutti gli slot liberi al caricamento")
        void allSlotsAreFreeAfterLoad() {
            repo.getAllTurnOrderTiles().forEach(tile ->
                    assertTrue(tile.areAllSlotsFree(),
                            "Tile con " + tile.getSlots().size()
                                    + " slot non ha tutti gli slot liberi al caricamento"));
        }
    }
}