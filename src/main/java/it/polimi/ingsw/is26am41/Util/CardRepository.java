
package it.polimi.ingsw.is26am41.Util;

import it.polimi.ingsw.is26am41.Board.OfferTileInterface;
import it.polimi.ingsw.is26am41.Board.TurnOrderTileInterface;
import it.polimi.ingsw.is26am41.Cards.*;
import it.polimi.ingsw.is26am41.Cards.Characters.*;
import it.polimi.ingsw.is26am41.Util.dto.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CardRepository implements CardRepositoryInterface {
    private final List<CharacterCardInterface> allCharacterCards;
    private final List<EventCardInterface> allEventCards;    // CharacterCard + EventCard insieme
    private final List<BuildingCardInterface> allBuildingCards;
    private final List<OfferTileInterface> allOfferTiles;
    private final List<TurnOrderTileInterface> allTurnOrderTiles;


    public CardRepository(GameDataDTO data) {
        this.allCharacterCards  = buildCharacterCards(data);
        this.allEventCards      = buildEventCards(data.EventCard);
        this.allBuildingCards   = buildBuildingCards(data.BuildingCard);
        this.allOfferTiles      = buildOfferTiles(data.OfferTile);
        this.allTurnOrderTiles  = buildTurnOrderTiles(data.TurnOrderTile);
    }

    // ── Public accessors ──────────────────────────────────────────────────────

    /** Returns all 84 character cards. */
    public List<CharacterCardInterface> getAllCharacterCards() {
        return Collections.unmodifiableList(allCharacterCards);
    }

    /** Returns all event cards (regular + final). */
    public List<EventCardInterface> getAllEventCards() {
        return Collections.unmodifiableList(allEventCards);
    }

    /** Returns all 21 building cards. */
    public List<BuildingCardInterface> getAllBuildingCards() {
        return Collections.unmodifiableList(allBuildingCards);
    }

    /** Returns offer tile DTOs (BoardFactory uses them to build the offer track). */
    public List<OfferTileInterface> getAllOfferTiles() {
        return Collections.unmodifiableList(allOfferTiles);
    }

    /** Returns turn order tile DTOs. */
    public List<TurnOrderTileInterface> getAllTurnOrderTiles() {
        return Collections.unmodifiableList(allTurnOrderTiles);
    }

    // ── Private conversion helpers ────────────────────────────────────────────

    private List<CharacterCardInterface> buildCharacterCards(GameDataDTO data) {
        List<CharacterCard> result = new ArrayList<>();
        // HunterCard
        for (HunterCardDTO dto : data.HunterCard) {
            result.add(new HunterCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.minPlayers,
                    dto.hunterHasHam,
                    dto.characterType
            ));
        }

        // ShamanCard
        for (ShamanCardDTO dto : data.ShamanCard) {
            result.add(new ShamanCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.minPlayers,
                    dto.stars,
                    dto.characterType
            ));
        }

        // BuilderCard
        for (BuilderCardDTO dto : data.BuilderCard) {
            result.add(new BuilderCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.minPlayers,
                    dto.discount,
                    dto.endGamePP,
                    dto.characterType
            ));
        }

        // InventorCard
        for (InventorCardDTO dto : data.InventorCard) {
            result.add(new InventorCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.minPlayers,
                    InventorIconType.fromId(dto.iconType),
                    dto.characterType
            ));
        }

        // ArtistCard
        for (ArtistCardDTO dto : data.ArtistCard) {
            result.add(new ArtistCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.minPlayers,
                    dto.characterType
            ));
        }

        // GathererCard
        for (GathererCardDTO dto : data.GathererCard) {
            result.add(new GathererCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.minPlayers,
                    dto.characterType
            ));
        }

        return result;
    }


    private List<EventCardInterface> buildEventCards(List<EventCardDTO> dtos) {
        List<EventCard> result = new ArrayList<>();
        for (EventCardDTO dto : dtos) {
            EventStrategy strategy = EventStrategyFactory.create(dto.eventStrategy);
            result.add(new EventCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.isFinal,
                    strategy,
                    dto.ppWinner,
                    dto.ppLoser,
                    dto.minArtistsToWin
            ));
        }
        return result;
    }

    private List<BuildingCardInterface> buildBuildingCards(List<BuildingCardDTO> dtos) {
        List<BuildingCard> result = new ArrayList<>();
        for (BuildingCardDTO dto : dtos) {
            BuildingEffectStrategy strategy =
                    BuildingEffectStrategyFactory.create(dto.buildingEffectStrategy,
                            dto.targetCharacterType);
            result.add(new BuildingCard(
                    dto.id,
                    Era.valueOf(dto.era),
                    dto.foodCost,
                    dto.pointsPP,
                    strategy,
                    dto.description
            ));
        }
        return result;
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
            result.add(new TurnOrderTile(
                    dto.numPlayers,
                    buildSlots(dto.slots)
            ));
        }
        return result;
    }
    private List<Slot> buildSlots(List<SlotDTO> dtos) {
        List<Slot> result = new ArrayList<>();

        for (SlotDTO dto : dtos) {
            result.add(new Slot(
                    dto.position,
                    dto.ham,
                    dto.pp
            ));
        }

        return result;
    }
}







/*
    @Override
    public List<TribeCardInterface> getTribeCards() { return Collections.unmodifiableList(tribeCardInterfaces); }
    @Override
    public List<BuildingCardInterface> getBuildingCards() { return Collections.unmodifiableList(buildingCardInterfaces); }
    @Override
    public List<OfferTileInterface> getOfferTiles() { return Collections.unmodifiableList(offerTileInterfaces); }
    @Override
    public List<TurnOrderTileInterface> getTurnOrderTiles() { return Collections.unmodifiableList(turnOrderTileInterfaces); }
*/
}

