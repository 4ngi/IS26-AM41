package it.polimi.ingsw.is26am41.BoardFactory.CardFactories;

import it.polimi.ingsw.is26am41.Model.Cards.Characters.*;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.*;

import java.util.ArrayList;
import java.util.List;

public class CharacterCardFactory {

    private CharacterCardFactory() {
    }

    public static CharacterInterface create(HunterCardDTO dto) {
        return new Hunter(
                dto.id,
                Era.valueOf(dto.era),
                dto.hunterHasHam,
                dto.minPlayers
        );
    }

    public static CharacterInterface create(ShamanCardDTO dto) {
        return new Shaman(
                dto.id,
                Era.valueOf(dto.era),
                dto.stars,
                dto.minPlayers
        );
    }

    public static CharacterInterface create(BuilderCardDTO dto) {
        return new Builder(
                dto.id,
                Era.valueOf(dto.era),
                dto.discount,
                dto.endGamePP,
                dto.minPlayers
        );
    }

    public static CharacterInterface create(InventorCardDTO dto) {
        return new Inventor(
                dto.id,
                Era.valueOf(dto.era),
                InventorIconType.fromId(dto.iconType),
                dto.minPlayers
        );
    }

    public static CharacterInterface create(ArtistCardDTO dto) {
        return new Artist(
                dto.id,
                Era.valueOf(dto.era),
                dto.minPlayers
        );
    }

    public static CharacterInterface create(GathererCardDTO dto) {
        return new Gatherer(
                dto.id,
                Era.valueOf(dto.era),
                dto.minPlayers
        );
    }

    public static List<CharacterInterface> createAllCharacterCards(GameDataDTO data) {
        List<CharacterInterface> result = new ArrayList<>();

        for (HunterCardDTO dto : data.HunterCard) {
            result.add(create(dto));
        }
        for (ShamanCardDTO dto : data.ShamanCard) {
            result.add(create(dto));
        }
        for (BuilderCardDTO dto : data.BuilderCard) {
            result.add(create(dto));
        }
        for (InventorCardDTO dto : data.InventorCard) {
            result.add(create(dto));
        }
        for (ArtistCardDTO dto : data.ArtistCard) {
            result.add(create(dto));
        }
        for (GathererCardDTO dto : data.GathererCard) {
            result.add(create(dto));
        }

        return result;
    }
}