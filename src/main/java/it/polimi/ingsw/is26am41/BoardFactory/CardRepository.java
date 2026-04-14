package it.polimi.ingsw.is26am41.BoardFactory;

import it.polimi.ingsw.is26am41.Model.Board.OfferTile;
import it.polimi.ingsw.is26am41.Model.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlot;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderTile;
import it.polimi.ingsw.is26am41.Model.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Buildings.BuildingInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Events.EventInterface;
import it.polimi.ingsw.is26am41.BoardFactory.CardFactories.BuildingCardFactory;
import it.polimi.ingsw.is26am41.BoardFactory.CardFactories.CharacterCardFactory;
import it.polimi.ingsw.is26am41.BoardFactory.CardFactories.EventCardFactory;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.GameDataDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.OfferTileDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.TurnOrderSlotDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.TurnOrderTileDTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CardRepository {

    private static List<CharacterInterface> allCharacterCards;
    private static List<EventInterface> allEventCards;
    private static List<BuildingInterface> allBuildingCards;
    private static List<OfferTileInterface> allOfferTiles;
    private static List<TurnOrderTileInterface> allTurnOrderTiles;

    private CardRepository() {

        GameDataDTO data =  GameDataLoader.load();

        allCharacterCards = CharacterCardFactory.createAllCharacterCards(data);
        allEventCards = EventCardFactory.createAllEventCards(data.EventCard);
        allBuildingCards = BuildingCardFactory.createAllBuildingCards(
                data.BuildingCard,
                data.TargetedBuildingCard
        );
        allOfferTiles = buildOfferTiles(data.OfferTile);
        allTurnOrderTiles = buildTurnOrderTiles(data.TurnOrderTile);
    }

    public static List<CharacterInterface> getAllCharacterCards() {
        return Collections.unmodifiableList(allCharacterCards);
    }


    public static List<EventInterface> getAllEventCards() {
        return Collections.unmodifiableList(allEventCards);
    }


    public static List<BuildingInterface> getAllBuildingCards() {
        return Collections.unmodifiableList(allBuildingCards);
    }


    public static List<OfferTileInterface> getAllOfferTiles() {
        return Collections.unmodifiableList(allOfferTiles);
    }


    public static List<TurnOrderTileInterface> getAllTurnOrderTiles() {
        return Collections.unmodifiableList(allTurnOrderTiles);
    }

    private static List<OfferTileInterface> buildOfferTiles(List<OfferTileDTO> dtos) {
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

    private static List<TurnOrderTileInterface> buildTurnOrderTiles(List<TurnOrderTileDTO> dtos) {
        List<TurnOrderTileInterface> result = new ArrayList<>();

        for (TurnOrderTileDTO dto : dtos) {
            result.add(new TurnOrderTile(buildTurnOrderSlots(dto.slots)));
        }

        return result;
    }

    private static List<TurnOrderSlotInterface> buildTurnOrderSlots(List<TurnOrderSlotDTO> dtos) {
        List<TurnOrderSlotInterface> result = new ArrayList<>();

        for (TurnOrderSlotDTO dto : dtos) {
            result.add(new TurnOrderSlot(
                    dto.ham,
                    dto.pp
            ));
        }

        return result;
    }
}