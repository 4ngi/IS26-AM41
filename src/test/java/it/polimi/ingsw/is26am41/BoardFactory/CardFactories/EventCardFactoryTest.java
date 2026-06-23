package it.polimi.ingsw.is26am41.BoardFactory.CardFactories;

import it.polimi.ingsw.is26am41.BoardFactory.DTO.EventCardDTO;
import it.polimi.ingsw.is26am41.Model.Cards.Events.CavePainting;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.Hunt;
import it.polimi.ingsw.is26am41.Model.Cards.Events.ShamanicRitual;
import it.polimi.ingsw.is26am41.Model.Cards.Events.Sustenance;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for {@link EventCardFactory}.
 *
 * <p>Covers {@code create(EventCardDTO)} for every known event type and
 * {@code createAllEventCards(List)} for list assembly, ordering, empty input,
 * and exception propagation. Verifies that all DTO fields are correctly mapped
 * to the produced {@link EventInterface} instances.</p>
 */
@DisplayName("EventCardFactory")
class EventCardFactoryTest {

    // ─────────────────────────────────────────────────────────────────────────
    // DTO builder helper
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Builds a minimal {@link EventCardDTO} with the given {@code eventType}
     * and sensible default values for all other fields.
     *
     * @param eventType the value to assign to {@link EventCardDTO#eventType}
     * @return a fully populated {@link EventCardDTO} ready for use in tests
     */
    private EventCardDTO eventDto(String eventType) {
        EventCardDTO dto    = new EventCardDTO();
        dto.eventType       = eventType;
        dto.isFinal         = false;
        dto.ppWinner        = 3;
        dto.ppLoser         = -1;
        dto.minArtistsToWin = 2;
        dto.id              = 10;
        dto.era             = "I";
        return dto;
    }

    // =========================================================================
    // create
    // =========================================================================

    /**
     * Tests for {@link EventCardFactory#create(EventCardDTO)}.
     *
     * <p>Verifies that each known event type is instantiated as the correct concrete
     * class with all DTO fields correctly mapped, and that unknown or invalid inputs
     * are rejected with descriptive exceptions.</p>
     */
    @Nested
    @DisplayName("create")
    class CreateTest {

        /**
         * Verifies that {@link EventCardFactory#create(EventCardDTO)} produces a
         * {@link Hunt} instance with all fields ({@code id}, {@code era},
         * {@code isFinal}, {@code ppWinner}, {@code ppLoser}, {@code minArtistsToWin})
         * correctly mapped from the DTO.
         *
         * <p>Component under test: {@code EventCardFactory} — Hunt instantiation and field mapping.</p>
         */
        @Test
        @DisplayName("create — Hunt eventType produces correct instance with all fields mapped")
        void create_WithHuntEventType_ProducesCorrectInstanceWithAllFieldsMapped() {
            // Arrange
            final int    EXPECTED_ID               = 10;
            final int    EXPECTED_PP_WINNER        = 3;
            final int    EXPECTED_PP_LOSER         = -1;
            final int    EXPECTED_MIN_ARTISTS      = 2;
            EventCardDTO dto = eventDto("Hunt");

            // Act
            EventInterface event = EventCardFactory.create(dto);

            // Assert
            assertInstanceOf(Hunt.class, event);
            assertEquals(EXPECTED_ID,          event.getId());
            assertEquals(Era.I,                event.getEra());
            assertFalse(event.isFinal());
            assertEquals(EXPECTED_PP_WINNER,   event.getPPWinner());
            assertEquals(EXPECTED_PP_LOSER,    event.getPPLoser());
            assertEquals(EXPECTED_MIN_ARTISTS, event.getMinArtistsToWin());
        }

        /**
         * Verifies that {@link EventCardFactory#create(EventCardDTO)} produces a
         * {@link CavePainting} instance with all fields correctly mapped from the DTO,
         * including {@code isFinal=true} and a non-default {@code era}.
         *
         * <p>Component under test: {@code EventCardFactory} — CavePainting instantiation and field mapping.</p>
         */
        @Test
        @DisplayName("create — CavePainting eventType produces correct instance with all fields mapped")
        void create_WithCavePaintingEventType_ProducesCorrectInstanceWithAllFieldsMapped() {
            // Arrange
            final int    EXPECTED_ID          = 11;
            final int    EXPECTED_PP_WINNER   = 3;
            final int    EXPECTED_PP_LOSER    = -1;
            final int    EXPECTED_MIN_ARTISTS = 2;
            EventCardDTO dto = eventDto("CavePainting");
            dto.id      = EXPECTED_ID;
            dto.era     = "II";
            dto.isFinal = true;

            // Act
            EventInterface event = EventCardFactory.create(dto);

            // Assert
            assertInstanceOf(CavePainting.class, event);
            assertEquals(EXPECTED_ID,          event.getId());
            assertEquals(Era.II,               event.getEra());
            assertTrue(event.isFinal());
            assertEquals(EXPECTED_PP_WINNER,   event.getPPWinner());
            assertEquals(EXPECTED_PP_LOSER,    event.getPPLoser());
            assertEquals(EXPECTED_MIN_ARTISTS, event.getMinArtistsToWin());
        }

        /**
         * Verifies that {@link EventCardFactory#create(EventCardDTO)} produces a
         * {@link ShamanicRitual} instance with all fields correctly mapped from the DTO,
         * including {@code era=III}.
         *
         * <p>Component under test: {@code EventCardFactory} — ShamanicRitual instantiation and field mapping.</p>
         */
        @Test
        @DisplayName("create — ShamanicRitual eventType produces correct instance with all fields mapped")
        void create_WithShamanicRitualEventType_ProducesCorrectInstanceWithAllFieldsMapped() {
            // Arrange
            final int    EXPECTED_ID          = 12;
            final int    EXPECTED_PP_WINNER   = 3;
            final int    EXPECTED_PP_LOSER    = -1;
            final int    EXPECTED_MIN_ARTISTS = 2;
            EventCardDTO dto = eventDto("ShamanicRitual");
            dto.id  = EXPECTED_ID;
            dto.era = "III";

            // Act
            EventInterface event = EventCardFactory.create(dto);

            // Assert
            assertInstanceOf(ShamanicRitual.class, event);
            assertEquals(EXPECTED_ID,          event.getId());
            assertEquals(Era.III,              event.getEra());
            assertFalse(event.isFinal());
            assertEquals(EXPECTED_PP_WINNER,   event.getPPWinner());
            assertEquals(EXPECTED_PP_LOSER,    event.getPPLoser());
            assertEquals(EXPECTED_MIN_ARTISTS, event.getMinArtistsToWin());
        }

        /**
         * Verifies that {@link EventCardFactory#create(EventCardDTO)} produces a
         * {@link Sustenance} instance with all fields correctly mapped from the DTO.
         *
         * <p>Component under test: {@code EventCardFactory} — Sustenance instantiation and field mapping.</p>
         */
        @Test
        @DisplayName("create — Sustenance eventType produces correct instance with all fields mapped")
        void create_WithSustenanceEventType_ProducesCorrectInstanceWithAllFieldsMapped() {
            // Arrange
            final int    EXPECTED_ID          = 13;
            final int    EXPECTED_PP_WINNER   = 3;
            final int    EXPECTED_PP_LOSER    = -1;
            final int    EXPECTED_MIN_ARTISTS = 2;
            EventCardDTO dto = eventDto("Sustenance");
            dto.id = EXPECTED_ID;

            // Act
            EventInterface event = EventCardFactory.create(dto);

            // Assert
            assertInstanceOf(Sustenance.class, event);
            assertEquals(EXPECTED_ID,          event.getId());
            assertEquals(Era.I,                event.getEra());
            assertFalse(event.isFinal());
            assertEquals(EXPECTED_PP_WINNER,   event.getPPWinner());
            assertEquals(EXPECTED_PP_LOSER,    event.getPPLoser());
            assertEquals(EXPECTED_MIN_ARTISTS, event.getMinArtistsToWin());
        }

        /**
         * Verifies that {@link EventCardFactory#create(EventCardDTO)} throws
         * {@link IllegalArgumentException} with a descriptive message when
         * {@code eventType} is not a recognised event type.
         *
         * <p>Component under test: {@code EventCardFactory} — unknown eventType rejection.</p>
         */
        @Test
        @DisplayName("create — unknown eventType throws IllegalArgumentException with descriptive message")
        void create_WithUnknownEventType_ThrowsIllegalArgumentException() {
            // Arrange
            final String UNKNOWN_TYPE = "UnknownEvent";
            EventCardDTO dto = eventDto(UNKNOWN_TYPE);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> EventCardFactory.create(dto)
            );
            assertEquals("Unknown eventType: " + UNKNOWN_TYPE, exception.getMessage());
        }

        /**
         * Verifies that {@link EventCardFactory#create(EventCardDTO)} throws
         * {@link IllegalArgumentException} when the {@code era} field of the DTO
         * does not match any value in the {@link Era} enum.
         *
         * <p>Component under test: {@code EventCardFactory} — invalid era field rejection.</p>
         */
        @Test
        @DisplayName("create — invalid era in DTO throws IllegalArgumentException")
        void create_WithInvalidEraInDto_ThrowsIllegalArgumentException() {
            // Arrange
            EventCardDTO dto = eventDto("Hunt");
            dto.era = "INVALID_ERA";

            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                    () -> EventCardFactory.create(dto));
        }
    }

    // =========================================================================
    // createAllEventCards
    // =========================================================================

    /**
     * Tests for {@link EventCardFactory#createAllEventCards(List)}.
     *
     * <p>Verifies that the method assembles the full event card list in the correct
     * order, handles empty input gracefully, and propagates exceptions from invalid DTOs.</p>
     */
    @Nested
    @DisplayName("createAllEventCards")
    class CreateAllTest {

        /**
         * Verifies that {@link EventCardFactory#createAllEventCards(List)} produces a list
         * containing all four event types in the same order as the input DTO list,
         * with IDs correctly preserved.
         *
         * <p>Component under test: {@code EventCardFactory} — event list assembly and insertion order.</p>
         */
        @Test
        @DisplayName("createAllEventCards — produces all event types in input order with correct IDs")
        void createAllEventCards_WithAllFourEventTypes_PreservesOrderAndIds() {
            // Arrange
            EventCardDTO hunt = eventDto("Hunt");
            hunt.id = 1;

            EventCardDTO cavePainting = eventDto("CavePainting");
            cavePainting.id = 2;

            EventCardDTO shamanicRitual = eventDto("ShamanicRitual");
            shamanicRitual.id = 3;

            EventCardDTO sustenance = eventDto("Sustenance");
            sustenance.id = 4;

            // Act
            List<EventInterface> events = EventCardFactory.createAllEventCards(
                    List.of(hunt, cavePainting, shamanicRitual, sustenance)
            );

            // Assert
            assertEquals(4, events.size());
            assertInstanceOf(Hunt.class,           events.get(0));
            assertInstanceOf(CavePainting.class,   events.get(1));
            assertInstanceOf(ShamanicRitual.class, events.get(2));
            assertInstanceOf(Sustenance.class,     events.get(3));
            assertEquals(List.of(1, 2, 3, 4),
                    events.stream().map(EventInterface::getId).toList());
        }

        /**
         * Verifies that {@link EventCardFactory#createAllEventCards(List)} returns
         * an empty list when the input list is empty.
         *
         * <p>Component under test: {@code EventCardFactory} — empty input handling.</p>
         */
        @Test
        @DisplayName("createAllEventCards — returns empty list for empty input")
        void createAllEventCards_WithEmptyInput_ReturnsEmptyList() {
            // Arrange & Act
            List<EventInterface> result = EventCardFactory.createAllEventCards(List.of());

            // Assert
            assertTrue(result.isEmpty());
        }

        /**
         * Verifies that {@link EventCardFactory#createAllEventCards(List)} propagates
         * the {@link IllegalArgumentException} thrown by an invalid DTO, including
         * the original descriptive message.
         *
         * <p>Component under test: {@code EventCardFactory} — exception propagation from invalid DTO.</p>
         */
        @Test
        @DisplayName("createAllEventCards — propagates IllegalArgumentException from invalid DTO")
        void createAllEventCards_WithInvalidEventTypeDto_PropagatesIllegalArgumentException() {
            // Arrange
            final String INVALID_TYPE = "InvalidEvent";
            EventCardDTO invalid = eventDto(INVALID_TYPE);

            // Act & Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> EventCardFactory.createAllEventCards(List.of(invalid))
            );
            assertEquals("Unknown eventType: " + INVALID_TYPE, exception.getMessage());
        }
    }
}