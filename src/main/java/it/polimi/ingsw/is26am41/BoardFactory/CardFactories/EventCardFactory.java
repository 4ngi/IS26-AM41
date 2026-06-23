package it.polimi.ingsw.is26am41.BoardFactory.CardFactories;

import it.polimi.ingsw.is26am41.BoardFactory.DTO.EventCardDTO;
import it.polimi.ingsw.is26am41.Model.Cards.Events.*;
import it.polimi.ingsw.is26am41.Model.Enums.Era;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


/**
 * Creates event cards from their corresponding data transfer objects.
 */
public class EventCardFactory {

    private EventCardFactory() {
    }

    /**
     * Groups the parameters required to create an event card.
     */
    private record Params(
            boolean isFinal,
            int ppWinner,
            int ppLoser,
            int minArtistsToWin,
            int id,
            Era era
    ) {}

    /**
     * Maps event type names to their creation functions.
     */
    private static final Map<String, Function<Params, EventInterface>> CREATORS = Map.ofEntries(
            Map.entry("Hunt",
                    p -> new Hunt(
                            p.isFinal(),
                            p.ppWinner(),
                            p.ppLoser(),
                            p.minArtistsToWin(),
                            p.id(),
                            p.era()
                    )),
            Map.entry("CavePainting",
                    p -> new CavePainting(
                            p.isFinal(),
                            p.ppWinner(),
                            p.ppLoser(),
                            p.minArtistsToWin(),
                            p.id(),
                            p.era()
                    )),
            Map.entry("ShamanicRitual",
                    p -> new ShamanicRitual(
                            p.isFinal(),
                            p.ppWinner(),
                            p.ppLoser(),
                            p.minArtistsToWin(),
                            p.id(),
                            p.era()
                    )),
            Map.entry("Sustenance",
                    p -> new Sustenance(
                            p.isFinal(),
                            p.ppWinner(),
                            p.ppLoser(),
                            p.minArtistsToWin(),
                            p.id(),
                            p.era()
                    ))
    );

    /**
     * Creates an event card from its DTO.
     *
     * @param dto the DTO containing the event card data
     * @return the corresponding event card
     * @throws IllegalArgumentException if the event type is unknown
     */
    public static EventInterface create(EventCardDTO dto) {
        Params params = new Params(
                dto.isFinal,
                dto.ppWinner,
                dto.ppLoser,
                dto.minArtistsToWin,
                dto.id,
                Era.valueOf(dto.era)
        );

        Function<Params, EventInterface> creator = CREATORS.get(dto.eventType);

        if (creator == null) {
            throw new IllegalArgumentException("Unknown eventType: " + dto.eventType);
        }

        return creator.apply(params);
    }

    /**
     * Creates all event cards contained in the provided DTO list.
     *
     * @param dtos the DTOs containing the event card data
     * @return the created event cards
     */
    public static List<EventInterface> createAllEventCards(List<EventCardDTO> dtos) {
        List<EventInterface> result = new ArrayList<>();

        for (EventCardDTO dto : dtos) {
            result.add(create(dto));
        }

        return result;
    }
}