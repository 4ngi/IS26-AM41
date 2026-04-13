package it.polimi.ingsw.is26am41.Util.Factory;

import it.polimi.ingsw.is26am41.Cards.Characters.*;
import it.polimi.ingsw.is26am41.Enums.Era;
import it.polimi.ingsw.is26am41.Enums.InventorIconType;
import it.polimi.ingsw.is26am41.Util.dto.*;

import java.util.ArrayList;
import java.util.List;

public class CharacterCardFactory {

    private CharacterCardFactory() {
    }

    public static CharacterCardInterface create(HunterCardDTO dto) {
        return new HunterCard(
                dto.id,
                Era.valueOf(dto.era),
                dto.hunterHasHam,
                dto.minPlayers
        );
    }

    public static CharacterCardInterface create(ShamanCardDTO dto) {
        return new ShamanCard(
                dto.id,
                Era.valueOf(dto.era),
                dto.stars,
                dto.minPlayers
        );
    }

    public static CharacterCardInterface create(BuilderCardDTO dto) {
        return new BuilderCard(
                dto.id,
                Era.valueOf(dto.era),
                dto.discount,
                dto.endGamePP,
                dto.minPlayers
        );
    }

    public static CharacterCardInterface create(InventorCardDTO dto) {
        return new InventorCard(
                dto.id,
                Era.valueOf(dto.era),
                InventorIconType.fromId(dto.iconType),
                dto.minPlayers
        );
    }

    public static CharacterCardInterface create(ArtistCardDTO dto) {
        return new ArtistCard(
                dto.id,
                Era.valueOf(dto.era),
                dto.minPlayers
        );
    }

    public static CharacterCardInterface create(GathererCardDTO dto) {
        return new GathererCard(
                dto.id,
                Era.valueOf(dto.era),
                dto.minPlayers
        );
    }

    public static List<CharacterCardInterface> createAllCharacterCards(GameDataDTO data) {
        List<CharacterCardInterface> result = new ArrayList<>();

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