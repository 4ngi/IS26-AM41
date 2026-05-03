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

@DisplayName("EventCardFactory")
class EventCardFactoryTest {

    private EventCardDTO eventDto(String eventType) {
        EventCardDTO dto = new EventCardDTO();
        dto.eventType = eventType;
        dto.isFinal = false;
        dto.ppWinner = 3;
        dto.ppLoser = -1;
        dto.minArtistsToWin = 2;
        dto.id = 10;
        dto.era = "I";
        return dto;
    }

    @Nested
    @DisplayName("create")
    class CreateTest {

        @Test
        @DisplayName("creates Hunt from DTO")
        void createBuildsHunt() {
            EventCardDTO dto = eventDto("Hunt");

            EventInterface event = EventCardFactory.create(dto);

            assertInstanceOf(Hunt.class, event);
            assertEquals(10, event.getId());
            assertEquals(Era.I, event.getEra());
            assertFalse(event.isFinal());
            assertEquals(3, event.getPPWinner());
            assertEquals(-1, event.getPPLoser());
            assertEquals(2, event.getMinArtistsToWin());
        }

        @Test
        @DisplayName("creates CavePainting from DTO")
        void createBuildsCavePainting() {
            EventCardDTO dto = eventDto("CavePainting");
            dto.id = 11;
            dto.era = "II";
            dto.isFinal = true;

            EventInterface event = EventCardFactory.create(dto);

            assertInstanceOf(CavePainting.class, event);
            assertEquals(11, event.getId());
            assertEquals(Era.II, event.getEra());
            assertTrue(event.isFinal());
            assertEquals(3, event.getPPWinner());
            assertEquals(-1, event.getPPLoser());
            assertEquals(2, event.getMinArtistsToWin());
        }

        @Test
        @DisplayName("creates ShamanicRitual from DTO")
        void createBuildsShamanicRitual() {
            EventCardDTO dto = eventDto("ShamanicRitual");
            dto.id = 12;
            dto.era = "III";

            EventInterface event = EventCardFactory.create(dto);

            assertInstanceOf(ShamanicRitual.class, event);
            assertEquals(12, event.getId());
            assertEquals(Era.III, event.getEra());
            assertFalse(event.isFinal());
            assertEquals(3, event.getPPWinner());
            assertEquals(-1, event.getPPLoser());
            assertEquals(2, event.getMinArtistsToWin());
        }

        @Test
        @DisplayName("creates Sustenance from DTO")
        void createBuildsSustenance() {
            EventCardDTO dto = eventDto("Sustenance");
            dto.id = 13;

            EventInterface event = EventCardFactory.create(dto);

            assertInstanceOf(Sustenance.class, event);
            assertEquals(13, event.getId());
            assertEquals(Era.I, event.getEra());
            assertFalse(event.isFinal());
            assertEquals(3, event.getPPWinner());
            assertEquals(-1, event.getPPLoser());
            assertEquals(2, event.getMinArtistsToWin());
        }

        @Test
        @DisplayName("throws when eventType is unknown")
        void createThrowsWhenEventTypeIsUnknown() {
            EventCardDTO dto = eventDto("UnknownEvent");

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> EventCardFactory.create(dto)
            );

            assertEquals("Unknown eventType: UnknownEvent", exception.getMessage());
        }

        @Test
        @DisplayName("throws when era is invalid")
        void createThrowsWhenEraIsInvalid() {
            EventCardDTO dto = eventDto("Hunt");
            dto.era = "INVALID_ERA";

            assertThrows(
                    IllegalArgumentException.class,
                    () -> EventCardFactory.create(dto)
            );
        }
    }

    @Nested
    @DisplayName("createAllEventCards")
    class CreateAllTest {

        @Test
        @DisplayName("creates all event cards preserving input order")
        void createAllPreservesOrderAndCreatesEveryEvent() {
            EventCardDTO hunt = eventDto("Hunt");
            hunt.id = 1;

            EventCardDTO cavePainting = eventDto("CavePainting");
            cavePainting.id = 2;

            EventCardDTO shamanicRitual = eventDto("ShamanicRitual");
            shamanicRitual.id = 3;

            EventCardDTO sustenance = eventDto("Sustenance");
            sustenance.id = 4;

            List<EventInterface> events = EventCardFactory.createAllEventCards(
                    List.of(hunt, cavePainting, shamanicRitual, sustenance)
            );

            assertEquals(4, events.size());
            assertInstanceOf(Hunt.class, events.get(0));
            assertInstanceOf(CavePainting.class, events.get(1));
            assertInstanceOf(ShamanicRitual.class, events.get(2));
            assertInstanceOf(Sustenance.class, events.get(3));
            assertEquals(List.of(1, 2, 3, 4), events.stream().map(EventInterface::getId).toList());
        }

        @Test
        @DisplayName("returns empty list for empty input")
        void createAllReturnsEmptyListForEmptyInput() {
            assertTrue(EventCardFactory.createAllEventCards(List.of()).isEmpty());
        }

        @Test
        @DisplayName("propagates exception from invalid DTO")
        void createAllPropagatesExceptionFromInvalidDto() {
            EventCardDTO invalid = eventDto("InvalidEvent");

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> EventCardFactory.createAllEventCards(List.of(invalid))
            );

            assertEquals("Unknown eventType: InvalidEvent", exception.getMessage());
        }
    }
}