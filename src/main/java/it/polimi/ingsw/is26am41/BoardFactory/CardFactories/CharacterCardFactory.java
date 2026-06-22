package it.polimi.ingsw.is26am41.BoardFactory.CardFactories;

import it.polimi.ingsw.is26am41.BoardFactory.DTO.ArtistCardDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.BuilderCardDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.GameDataDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.GathererCardDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.HunterCardDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.InventorCardDTO;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.ShamanCardDTO;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.Artist;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.Builder;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.Gatherer;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.Hunter;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.Inventor;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.Shaman;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;

import java.util.ArrayList;
import java.util.List;

/**
 * Creates character card instances from the corresponding data transfer objects.
 */
public final class CharacterCardFactory {

    private CharacterCardFactory() {
    }

    /**
     * Creates a hunter character card.
     *
     * @param hunterCardDto DTO containing the hunter card data
     * @return the created hunter card
     */
    public static CharacterInterface create(HunterCardDTO hunterCardDto) {
        return new Hunter(
                hunterCardDto.id,
                Era.valueOf(hunterCardDto.era),
                hunterCardDto.hunterHasHam,
                hunterCardDto.minPlayers
        );
    }

    /**
     * Creates a shaman character card.
     *
     * @param shamanCardDto DTO containing the shaman card data
     * @return the created shaman card
     */
    public static CharacterInterface create(ShamanCardDTO shamanCardDto) {
        return new Shaman(
                shamanCardDto.id,
                Era.valueOf(shamanCardDto.era),
                shamanCardDto.stars,
                shamanCardDto.minPlayers
        );
    }

    /**
     * Creates a builder character card.
     *
     * @param builderCardDto DTO containing the builder card data
     * @return the created builder card
     */
    public static CharacterInterface create(BuilderCardDTO builderCardDto) {
        return new Builder(
                builderCardDto.id,
                Era.valueOf(builderCardDto.era),
                builderCardDto.discount,
                builderCardDto.endGamePP,
                builderCardDto.minPlayers
        );
    }

    /**
     * Creates an inventor character card.
     *
     * @param inventorCardDto DTO containing the inventor card data
     * @return the created inventor card
     */
    public static CharacterInterface create(InventorCardDTO inventorCardDto) {
        return new Inventor(
                inventorCardDto.id,
                Era.valueOf(inventorCardDto.era),
                InventorIconType.fromId(inventorCardDto.iconType),
                inventorCardDto.minPlayers
        );
    }

    /**
     * Creates an artist character card.
     *
     * @param artistCardDto DTO containing the artist card data
     * @return the created artist card
     */
    public static CharacterInterface create(ArtistCardDTO artistCardDto) {
        return new Artist(
                artistCardDto.id,
                Era.valueOf(artistCardDto.era),
                artistCardDto.minPlayers
        );
    }

    /**
     * Creates a gatherer character card.
     *
     * @param gathererCardDto DTO containing the gatherer card data
     * @return the created gatherer card
     */
    public static CharacterInterface create(GathererCardDTO gathererCardDto) {
        return new Gatherer(
                gathererCardDto.id,
                Era.valueOf(gathererCardDto.era),
                gathererCardDto.minPlayers
        );
    }

    /**
     * Creates all character cards contained in the provided game data.
     *
     * @param gameData DTO containing all character card collections
     * @return a list containing all created character cards
     */
    public static List<CharacterInterface> createAllCharacterCards(GameDataDTO gameData) {
        List<CharacterInterface> characterCards = new ArrayList<>();

        addHunterCards(gameData, characterCards);
        addShamanCards(gameData, characterCards);
        addBuilderCards(gameData, characterCards);
        addInventorCards(gameData, characterCards);
        addArtistCards(gameData, characterCards);
        addGathererCards(gameData, characterCards);

        return characterCards;
    }

    private static void addHunterCards(
            GameDataDTO gameData,
            List<CharacterInterface> characterCards
    ) {
        for (HunterCardDTO hunterCardDto : gameData.HunterCard) {
            characterCards.add(create(hunterCardDto));
        }
    }

    private static void addShamanCards(
            GameDataDTO gameData,
            List<CharacterInterface> characterCards
    ) {
        for (ShamanCardDTO shamanCardDto : gameData.ShamanCard) {
            characterCards.add(create(shamanCardDto));
        }
    }

    private static void addBuilderCards(
            GameDataDTO gameData,
            List<CharacterInterface> characterCards
    ) {
        for (BuilderCardDTO builderCardDto : gameData.BuilderCard) {
            characterCards.add(create(builderCardDto));
        }
    }

    private static void addInventorCards(
            GameDataDTO gameData,
            List<CharacterInterface> characterCards
    ) {
        for (InventorCardDTO inventorCardDto : gameData.InventorCard) {
            characterCards.add(create(inventorCardDto));
        }
    }

    private static void addArtistCards(
            GameDataDTO gameData,
            List<CharacterInterface> characterCards
    ) {
        for (ArtistCardDTO artistCardDto : gameData.ArtistCard) {
            characterCards.add(create(artistCardDto));
        }
    }

    private static void addGathererCards(
            GameDataDTO gameData,
            List<CharacterInterface> characterCards
    ) {
        for (GathererCardDTO gathererCardDto : gameData.GathererCard) {
            characterCards.add(create(gathererCardDto));
        }
    }
}