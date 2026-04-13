package it.polimi.ingsw.is26am41.Util.Factory;

import it.polimi.ingsw.is26am41.Cards.Events.CavePainting;
import it.polimi.ingsw.is26am41.Cards.Events.EventCardInterface;
import it.polimi.ingsw.is26am41.Cards.Events.Hunt;
import it.polimi.ingsw.is26am41.Cards.Events.ShamanicRitual;
import it.polimi.ingsw.is26am41.Cards.Events.Sustenance;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Util.dto.EventCardDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class EventCardFactory {

    private EventCardFactory() {
    }

    private record Params(
            boolean isFinal,
            int ppWinner,
            int ppLoser,
            int minArtistsToWin,
            int id,
            Era era
    ) {}

    private static final Map<String, Function<Params, EventCardInterface>> CREATORS = Map.ofEntries(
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

    public static EventCardInterface create(EventCardDTO dto) {
        Params params = new Params(
                dto.isFinal,
                dto.ppWinner,
                dto.ppLoser,
                dto.minArtistsToWin,
                dto.id,
                Era.valueOf(dto.era)
        );

        Function<Params, EventCardInterface> creator = CREATORS.get(dto.eventType);

        if (creator == null) {
            throw new IllegalArgumentException("Unknown eventType: " + dto.eventType);
        }

        return creator.apply(params);
    }

    public static List<EventCardInterface> createAllEventCards(List<EventCardDTO> dtos) {
        List<EventCardInterface> result = new ArrayList<>();

        for (EventCardDTO dto : dtos) {
            result.add(create(dto));
        }

        return result;
    }
}