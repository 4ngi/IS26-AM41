package it.polimi.ingsw.is26am41.Util;

import it.polimi.ingsw.is26am41.Board.OfferTile;
import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Board.TurnOrderSlot;
import it.polimi.ingsw.is26am41.Board.TurnOrderSlotInterface;
import it.polimi.ingsw.is26am41.Board.TurnOrderTile;
import it.polimi.ingsw.is26am41.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Cards.Buildings.BuildingCardInterface;
import it.polimi.ingsw.is26am41.Cards.Characters.CharacterCardInterface;
import it.polimi.ingsw.is26am41.Cards.Events.EventCardInterface;
import it.polimi.ingsw.is26am41.Util.Factory.BuildingCardFactory;
import it.polimi.ingsw.is26am41.Util.Factory.CharacterCardFactory;
import it.polimi.ingsw.is26am41.Util.Factory.EventCardFactory;
import it.polimi.ingsw.is26am41.Util.dto.GameDataDTO;
import it.polimi.ingsw.is26am41.Util.dto.OfferTileDTO;
import it.polimi.ingsw.is26am41.Util.dto.TurnOrderSlotDTO;
import it.polimi.ingsw.is26am41.Util.dto.TurnOrderTileDTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CardRepository {

    private static List<CharacterCardInterface> allCharacterCards;
    private static List<EventCardInterface> allEventCards;
    private static List<BuildingCardInterface> allBuildingCards;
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

    public static List<CharacterCardInterface> getAllCharacterCards() {
        return Collections.unmodifiableList(allCharacterCards);
    }


    public static List<EventCardInterface> getAllEventCards() {
        return Collections.unmodifiableList(allEventCards);
    }


    public static List<BuildingCardInterface> getAllBuildingCards() {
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