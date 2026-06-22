package it.polimi.ingsw.is26am41.BoardFactory;

import it.polimi.ingsw.is26am41.BoardFactory.CardFactories.BuildingCardFactory;
import it.polimi.ingsw.is26am41.BoardFactory.CardFactories.CharacterCardFactory;
import it.polimi.ingsw.is26am41.BoardFactory.CardFactories.EventCardFactory;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.GameDataDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.OfferTileDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.TurnOrderSlotDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.TurnOrderTileDTO;
import it.polimi.ingsw.is26am41.Model.Board.*;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CardRepository {

    private final List<CharacterInterface> allCharacterCards;
    private final List<EventInterface> allEventCards;
    private final List<BuildingInterface> allBuildingCards;
    private final List<OfferTileInterface> allOfferTiles;
    private final List<TurnOrderTileInterface> allTurnOrderTiles;

    public CardRepository() {
        GameDataLoader gameDataLoader = new GameDataLoader();
        GameDataDTO data =  gameDataLoader.load();

        allCharacterCards = CharacterCardFactory.createAllCharacterCards(data);
        allEventCards = EventCardFactory.createAllEventCards(data.EventCard);
        allBuildingCards = BuildingCardFactory.createAllBuildingCards(
                data.BuildingCard,
                data.TargetedBuildingCard
        );
        allOfferTiles = buildOfferTiles(data.OfferTile);
        allTurnOrderTiles = buildTurnOrderTiles(data.TurnOrderTile);
    }

    public List<CharacterInterface> getAllCharacterCards() {
        return Collections.unmodifiableList(allCharacterCards);
    }


    public List<EventInterface> getAllEventCards() {
        return Collections.unmodifiableList(allEventCards);
    }


    public List<BuildingInterface> getAllBuildingCards() {
        return Collections.unmodifiableList(allBuildingCards);
    }


    public List<OfferTileInterface> getAllOfferTiles() {
        return Collections.unmodifiableList(allOfferTiles);
    }


    public List<TurnOrderTileInterface> getAllTurnOrderTiles() {
        return Collections.unmodifiableList(allTurnOrderTiles);
    }

    private List<OfferTileInterface> buildOfferTiles(List<OfferTileDTO> dtos) {
        List<OfferTileInterface> result = new ArrayList<>();

        for (OfferTileDTO dto : dtos) {
            result.add(new OfferTile(
                    dto.letter,
                    dto.ham,
                    dto.numUpArrows,
                    dto.numDownArrows,
                    dto.minPlayers
            ));
        }

        return result;
    }

    private List<TurnOrderTileInterface> buildTurnOrderTiles(List<TurnOrderTileDTO> dtos) {
        List<TurnOrderTileInterface> result = new ArrayList<>();

        for (TurnOrderTileDTO dto : dtos) {
            result.add(new TurnOrderTile(buildTurnOrderSlots(dto.slots)));
        }

        return result;
    }

    private List<TurnOrderSlotInterface> buildTurnOrderSlots(List<TurnOrderSlotDTO> dtos) {
        List<TurnOrderSlotInterface> result = new ArrayList<>();

        for (TurnOrderSlotDTO dto : dtos) {
            result.add(new TurnOrderSlot(
                    dto.position,
                    dto.ham,
                    dto.pp
            ));
        }

        return result;
    }
}