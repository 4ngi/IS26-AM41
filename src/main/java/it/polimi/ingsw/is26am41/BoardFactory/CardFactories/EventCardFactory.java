package it.polimi.ingsw.is26am41.BoardFactory.CardFactories;

import it.polimi.ingsw.is26am41.BoardFactory.DTO.EventCardDTO;
import it.polimi.ingsw.is26am41.Model.Cards.Events.CavePainting;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.Hunt;
import it.polimi.ingsw.is26am41.Model.Cards.Events.ShamanicRitual;
import it.polimi.ingsw.is26am41.Model.Cards.Events.Sustenance;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Creates event card instances from their corresponding data transfer objects.
 */
public final class EventCardFactory {

    private static final Map<String, Function<EventParameters, EventInterface>> EVENT_CREATORS =
            Map.ofEntries(
                    Map.entry("Hunt",
                            parameters -> new Hunt(
                                    parameters.isFinal(),
                                    parameters.ppWinner(),
                                    parameters.ppLoser(),
                                    parameters.minArtistsToWin(),
                                    parameters.id(),
                                    parameters.era()
                            )),
                    Map.entry("CavePainting",
                            parameters -> new CavePainting(
                                    parameters.isFinal(),
                                    parameters.ppWinner(),
                                    parameters.ppLoser(),
                                    parameters.minArtistsToWin(),
                                    parameters.id(),
                                    parameters.era()
                            )),
                    Map.entry("ShamanicRitual",
                            parameters -> new ShamanicRitual(
                                    parameters.isFinal(),
                                    parameters.ppWinner(),
                                    parameters.ppLoser(),
                                    parameters.minArtistsToWin(),
                                    parameters.id(),
                                    parameters.era()
                            )),
                    Map.entry("Sustenance",
                            parameters -> new Sustenance(
                                    parameters.isFinal(),
                                    parameters.ppWinner(),
                                    parameters.ppLoser(),
                                    parameters.minArtistsToWin(),
                                    parameters.id(),
                                    parameters.era()
                            ))
            );

    private EventCardFactory() {
    }

    /**
     * Groups the common parameters required by all event card constructors.
     */
    private record EventParameters(
            boolean isFinal,
            int ppWinner,
            int ppLoser,
            int minArtistsToWin,
            int id,
            Era era
    ) {
    }

    /**
     * Creates an event card from its DTO.
     *
     * @param eventCardDto DTO containing the event card data
     * @return the corresponding event card instance
     * @throws IllegalArgumentException if the event type is not supported
     */
    public static EventInterface create(EventCardDTO eventCardDto) {
        EventParameters eventParameters = new EventParameters(
                eventCardDto.isFinal,
                eventCardDto.ppWinner,
                eventCardDto.ppLoser,
                eventCardDto.minArtistsToWin,
                eventCardDto.id,
                Era.valueOf(eventCardDto.era)
        );

        Function<EventParameters, EventInterface> eventCreator =
                EVENT_CREATORS.get(eventCardDto.eventType);

        if (eventCreator == null) {
            throw new IllegalArgumentException(
                    "Unknown eventType: " + eventCardDto.eventType
            );
        }

        return eventCreator.apply(eventParameters);
    }

    /**
     * Creates all event cards contained in the provided DTO collection.
     *
     * @param eventCardDtos DTOs of the event cards to create
     * @return a list containing all created event cards
     */
    public static List<EventInterface> createAllEventCards(
            List<EventCardDTO> eventCardDtos
    ) {
        List<EventInterface> eventCards = new ArrayList<>();

        for (EventCardDTO eventCardDto : eventCardDtos) {
            eventCards.add(create(eventCardDto));
        }

        return eventCards;
    }
}