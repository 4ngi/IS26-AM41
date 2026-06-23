package it.polimi.ingsw.is26am41.BoardFactory.CardFactories;

import it.polimi.ingsw.is26am41.BoardFactory.DTO.*;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.*;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;

import java.util.ArrayList;
import java.util.List;

/**
 * Creates character cards from their corresponding data transfer objects.
 */
public class CharacterCardFactory {

    private CharacterCardFactory() {
    }

    /**
     * Creates a hunter card from its DTO.
     *
     * @param dto the DTO containing the hunter card data
     * @return the corresponding hunter card
     */
    public static CharacterInterface create(HunterCardDTO dto) {
        return new Hunter(
                dto.id,
                Era.valueOf(dto.era),
                dto.hunterHasHam,
                dto.minPlayers
        );
    }

    /**
     * Creates a shaman card from its DTO.
     *
     * @param dto the DTO containing the shaman card data
     * @return the corresponding shaman card
     */
    public static CharacterInterface create(ShamanCardDTO dto) {
        return new Shaman(
                dto.id,
                Era.valueOf(dto.era),
                dto.stars,
                dto.minPlayers
        );
    }

    /**
     * Creates a builder card from its DTO.
     *
     * @param dto the DTO containing the builder card data
     * @return the corresponding builder card
     */
    public static CharacterInterface create(BuilderCardDTO dto) {
        return new Builder(
                dto.id,
                Era.valueOf(dto.era),
                dto.discount,
                dto.endGamePP,
                dto.minPlayers
        );
    }

    /**
     * Creates an inventor card from its DTO.
     *
     * @param dto the DTO containing the inventor card data
     * @return the corresponding inventor card
     */
    public static CharacterInterface create(InventorCardDTO dto) {
        return new Inventor(
                dto.id,
                Era.valueOf(dto.era),
                InventorIconType.fromId(dto.iconType),
                dto.minPlayers
        );
    }

    /**
     * Creates an artist card from its DTO.
     *
     * @param dto the DTO containing the artist card data
     * @return the corresponding artist card
     */
    public static CharacterInterface create(ArtistCardDTO dto) {
        return new Artist(
                dto.id,
                Era.valueOf(dto.era),
                dto.minPlayers
        );
    }

    /**
     * Creates a gatherer card from its DTO.
     *
     * @param dto the DTO containing the gatherer card data
     * @return the corresponding gatherer card
     */
    public static CharacterInterface create(GathererCardDTO dto) {
        return new Gatherer(
                dto.id,
                Era.valueOf(dto.era),
                dto.minPlayers
        );
    }

    /**
     * Creates all character cards contained in the game data.
     *
     * @param data the DTO containing all character card data
     * @return the created character cards
     */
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