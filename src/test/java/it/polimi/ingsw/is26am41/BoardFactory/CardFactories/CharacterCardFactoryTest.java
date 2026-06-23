package it.polimi.ingsw.is26am41.BoardFactory.CardFactories;

import it.polimi.ingsw.is26am41.BoardFactory.DTO.*;
import it.polimi.ingsw.is26am41.BoardFactory.GameDataLoader;
import it.polimi.ingsw.is26am41.Model.Cards.Characters.CharacterInterface;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for {@link CharacterCardFactory}.
 *
 * <p>Covers all six {@code create()} overloads and {@code createAllCharacterCards()}.
 * For each overload, verifies that the DTO fields ({@code id}, {@code era},
 * {@code minPlayers}) are correctly propagated onto the produced
 * {@link CharacterInterface} instance.</p>
 *
 * <p>Type-specific fields (e.g. {@code stars} for Shaman, {@code discount} for Builder)
 * are not exposed by {@link CharacterInterface} and are therefore covered in the
 * concrete-class unit tests (e.g. {@code BuilderTest}).</p>
 */
@DisplayName("CharacterCardFactory")
class CharacterCardFactoryTest {

    private static GameDataDTO data;

    @BeforeAll
    static void loadData() {
        data = new GameDataLoader().load();
    }

    // =========================================================================
    // create(HunterCardDTO)
    // =========================================================================

    /**
     * Tests for {@link CharacterCardFactory#create(HunterCardDTO)}.
     *
     * <p>Verifies that {@code id}, {@code era}, and {@code minPlayers} are correctly
     * mapped from the DTO to the produced {@link CharacterInterface}, and that
     * all Hunter cards in the JSON retain distinct IDs after creation.</p>
     */
    @Nested
    @DisplayName("create(HunterCardDTO)")
    class CreateHunterTest {

        /**
         * Verifies that {@link CharacterCardFactory#create(HunterCardDTO)} correctly
         * propagates {@code id}, {@code era}, and {@code minPlayers} from the DTO
         * to the produced {@link CharacterInterface}.
         *
         * <p>Component under test: {@code CharacterCardFactory} — HunterCardDTO field mapping.</p>
         */
        @Test
        @DisplayName("create(HunterCardDTO) — id, era and minPlayers are correctly propagated")
        void create_WithHunterCardDto_FieldsArePropagatedCorrectly() {
            // Arrange
            HunterCardDTO dto = data.HunterCard.get(0);

            // Act
            CharacterInterface card = CharacterCardFactory.create(dto);

            // Assert
            assertEquals(dto.id,              card.getId(),          "id not propagated correctly");
            assertEquals(Era.valueOf(dto.era), card.getEra(),         "era not propagated correctly");
            assertEquals(dto.minPlayers,       card.getMinPlayers(),  "minPlayers not propagated correctly");
        }

        /**
         * Verifies that every Hunter card produced from the JSON retains its unique ID
         * after creation by {@link CharacterCardFactory#create(HunterCardDTO)}.
         *
         * <p>If {@code create()} mixed up IDs across instances, the distinct count
         * would be lower than the total card count.</p>
         *
         * <p>Component under test: {@code CharacterCardFactory} — Hunter ID uniqueness preservation.</p>
         */
        @Test
        @DisplayName("create(HunterCardDTO) — every Hunter in the JSON retains a distinct ID after creation")
        void create_WithAllHunterDtosFromJson_AllIdsRemainDistinct() {
            // Arrange & Act
            long distinctIds = data.HunterCard.stream()
                    .map(dto -> CharacterCardFactory.create(dto).getId())
                    .distinct()
                    .count();

            // Assert
            assertEquals(data.HunterCard.size(), distinctIds,
                    "Some Hunter cards lost their unique ID after creation");
        }
    }

    // =========================================================================
    // create(ShamanCardDTO)
    // =========================================================================

    /**
     * Tests for {@link CharacterCardFactory#create(ShamanCardDTO)}.
     *
     * <p>Verifies that {@code id}, {@code era}, and {@code minPlayers} are correctly
     * mapped from the DTO to the produced {@link CharacterInterface}.</p>
     */
    @Nested
    @DisplayName("create(ShamanCardDTO)")
    class CreateShamanTest {

        /**
         * Verifies that {@link CharacterCardFactory#create(ShamanCardDTO)} correctly
         * propagates {@code id}, {@code era}, and {@code minPlayers} from the DTO
         * to the produced {@link CharacterInterface}.
         *
         * <p>Component under test: {@code CharacterCardFactory} — ShamanCardDTO field mapping.</p>
         */
        @Test
        @DisplayName("create(ShamanCardDTO) — id, era and minPlayers are correctly propagated")
        void create_WithShamanCardDto_FieldsArePropagatedCorrectly() {
            // Arrange
            ShamanCardDTO dto = data.ShamanCard.get(0);

            // Act
            CharacterInterface card = CharacterCardFactory.create(dto);

            // Assert
            assertEquals(dto.id,              card.getId(),         "id not propagated correctly");
            assertEquals(Era.valueOf(dto.era), card.getEra(),        "era not propagated correctly");
            assertEquals(dto.minPlayers,       card.getMinPlayers(), "minPlayers not propagated correctly");
        }
    }

    // =========================================================================
    // create(BuilderCardDTO)
    // =========================================================================

    /**
     * Tests for {@link CharacterCardFactory#create(BuilderCardDTO)}.
     *
     * <p>Verifies that {@code id}, {@code era}, and {@code minPlayers} are correctly
     * mapped from the DTO to the produced {@link CharacterInterface}.</p>
     */
    @Nested
    @DisplayName("create(BuilderCardDTO)")
    class CreateBuilderTest {

        /**
         * Verifies that {@link CharacterCardFactory#create(BuilderCardDTO)} correctly
         * propagates {@code id}, {@code era}, and {@code minPlayers} from the DTO
         * to the produced {@link CharacterInterface}.
         *
         * <p>Component under test: {@code CharacterCardFactory} — BuilderCardDTO field mapping.</p>
         */
        @Test
        @DisplayName("create(BuilderCardDTO) — id, era and minPlayers are correctly propagated")
        void create_WithBuilderCardDto_FieldsArePropagatedCorrectly() {
            // Arrange
            BuilderCardDTO dto = data.BuilderCard.get(0);

            // Act
            CharacterInterface card = CharacterCardFactory.create(dto);

            // Assert
            assertEquals(dto.id,              card.getId(),         "id not propagated correctly");
            assertEquals(Era.valueOf(dto.era), card.getEra(),        "era not propagated correctly");
            assertEquals(dto.minPlayers,       card.getMinPlayers(), "minPlayers not propagated correctly");
        }
    }

    // =========================================================================
    // create(InventorCardDTO)
    // =========================================================================

    /**
     * Tests for {@link CharacterCardFactory#create(InventorCardDTO)}.
     *
     * <p>Verifies that {@code id}, {@code era}, and {@code minPlayers} are correctly
     * mapped, and that all Inventor cards in the JSON carry a valid {@code iconType}
     * recognised by {@code InventorIconType.fromId()}.</p>
     */
    @Nested
    @DisplayName("create(InventorCardDTO)")
    class CreateInventorTest {

        /**
         * Verifies that {@link CharacterCardFactory#create(InventorCardDTO)} correctly
         * propagates {@code id}, {@code era}, and {@code minPlayers} from the DTO
         * to the produced {@link CharacterInterface}.
         *
         * <p>Component under test: {@code CharacterCardFactory} — InventorCardDTO field mapping.</p>
         */
        @Test
        @DisplayName("create(InventorCardDTO) — id, era and minPlayers are correctly propagated")
        void create_WithInventorCardDto_FieldsArePropagatedCorrectly() {
            // Arrange
            InventorCardDTO dto = data.InventorCard.get(0);

            // Act
            CharacterInterface card = CharacterCardFactory.create(dto);

            // Assert
            assertEquals(dto.id,              card.getId(),         "id not propagated correctly");
            assertEquals(Era.valueOf(dto.era), card.getEra(),        "era not propagated correctly");
            assertEquals(dto.minPlayers,       card.getMinPlayers(), "minPlayers not propagated correctly");
        }

        /**
         * Verifies that every Inventor card in the JSON has an {@code iconType} value
         * recognised by {@code InventorIconType.fromId()}, so that
         * {@link CharacterCardFactory#create(InventorCardDTO)} never throws during
         * real data loading.
         *
         * <p>Component under test: {@code CharacterCardFactory} — InventorIconType validation against JSON data.</p>
         */
        @Test
        @DisplayName("create(InventorCardDTO) — all Inventor cards in JSON have a valid iconType")
        void create_WithAllInventorDtosFromJson_NoneHasUnrecognisedIconType() {
            // Arrange & Act & Assert
            assertDoesNotThrow(
                    () -> data.InventorCard.forEach(dto -> CharacterCardFactory.create(dto)),
                    "At least one Inventor card has an iconType not recognised by InventorIconType.fromId()"
            );
        }
    }

    // =========================================================================
    // create(ArtistCardDTO)
    // =========================================================================

    /**
     * Tests for {@link CharacterCardFactory#create(ArtistCardDTO)}.
     *
     * <p>Verifies that {@code id}, {@code era}, and {@code minPlayers} are correctly
     * mapped from the DTO to the produced {@link CharacterInterface}.</p>
     */
    @Nested
    @DisplayName("create(ArtistCardDTO)")
    class CreateArtistTest {

        /**
         * Verifies that {@link CharacterCardFactory#create(ArtistCardDTO)} correctly
         * propagates {@code id}, {@code era}, and {@code minPlayers} from the DTO
         * to the produced {@link CharacterInterface}.
         *
         * <p>Component under test: {@code CharacterCardFactory} — ArtistCardDTO field mapping.</p>
         */
        @Test
        @DisplayName("create(ArtistCardDTO) — id, era and minPlayers are correctly propagated")
        void create_WithArtistCardDto_FieldsArePropagatedCorrectly() {
            // Arrange
            ArtistCardDTO dto = data.ArtistCard.get(0);

            // Act
            CharacterInterface card = CharacterCardFactory.create(dto);

            // Assert
            assertEquals(dto.id,              card.getId(),         "id not propagated correctly");
            assertEquals(Era.valueOf(dto.era), card.getEra(),        "era not propagated correctly");
            assertEquals(dto.minPlayers,       card.getMinPlayers(), "minPlayers not propagated correctly");
        }
    }

    // =========================================================================
    // create(GathererCardDTO)
    // =========================================================================

    /**
     * Tests for {@link CharacterCardFactory#create(GathererCardDTO)}.
     *
     * <p>Verifies that {@code id}, {@code era}, and {@code minPlayers} are correctly
     * mapped from the DTO to the produced {@link CharacterInterface}.</p>
     */
    @Nested
    @DisplayName("create(GathererCardDTO)")
    class CreateGathererTest {

        /**
         * Verifies that {@link CharacterCardFactory#create(GathererCardDTO)} correctly
         * propagates {@code id}, {@code era}, and {@code minPlayers} from the DTO
         * to the produced {@link CharacterInterface}.
         *
         * <p>Component under test: {@code CharacterCardFactory} — GathererCardDTO field mapping.</p>
         */
        @Test
        @DisplayName("create(GathererCardDTO) — id, era and minPlayers are correctly propagated")
        void create_WithGathererCardDto_FieldsArePropagatedCorrectly() {
            // Arrange
            GathererCardDTO dto = data.GathererCard.get(0);

            // Act
            CharacterInterface card = CharacterCardFactory.create(dto);

            // Assert
            assertEquals(dto.id,              card.getId(),         "id not propagated correctly");
            assertEquals(Era.valueOf(dto.era), card.getEra(),        "era not propagated correctly");
            assertEquals(dto.minPlayers,       card.getMinPlayers(), "minPlayers not propagated correctly");
        }
    }

    // =========================================================================
    // createAllCharacterCards
    // =========================================================================

    /**
     * Tests for {@link CharacterCardFactory#createAllCharacterCards(GameDataDTO)}.
     *
     * <p>Verifies that the returned list size equals the sum of all DTO lists,
     * that insertion order is preserved (first Hunter first), and that all three
     * eras are represented in the final result.</p>
     */
    @Nested
    @DisplayName("createAllCharacterCards")
    class CreateAllTest {

        /**
         * Verifies that the size of the list returned by
         * {@link CharacterCardFactory#createAllCharacterCards(GameDataDTO)} equals
         * the sum of all individual character DTO list sizes.
         *
         * <p>A size mismatch would indicate that one or more character type loops
         * were skipped during assembly.</p>
         *
         * <p>Component under test: {@code CharacterCardFactory} — total card count in assembled list.</p>
         */
        @Test
        @DisplayName("createAllCharacterCards — size equals sum of all DTO list sizes")
        void createAllCharacterCards_WithFullGameData_SizeEqualsSumOfAllDtoLists() {
            // Arrange
            int expectedSize = data.HunterCard.size()   + data.ShamanCard.size()
                    + data.BuilderCard.size()  + data.InventorCard.size()
                    + data.ArtistCard.size()   + data.GathererCard.size();

            // Act
            int actualSize = CharacterCardFactory.createAllCharacterCards(data).size();

            // Assert
            assertEquals(expectedSize, actualSize,
                    "createAllCharacterCards size differs from the sum of all DTO lists");
        }

        /**
         * Verifies that the first element of the list returned by
         * {@link CharacterCardFactory#createAllCharacterCards(GameDataDTO)} corresponds
         * to the first Hunter card in the JSON, confirming that the Hunter loop runs first
         * and insertion order is preserved.
         *
         * <p>Component under test: {@code CharacterCardFactory} — card insertion order.</p>
         */
        @Test
        @DisplayName("createAllCharacterCards — first element matches first Hunter in JSON")
        void createAllCharacterCards_WithFullGameData_FirstElementIsFirstHunter() {
            // Arrange
            int expectedFirstId = data.HunterCard.get(0).id;

            // Act
            List<CharacterInterface> all = CharacterCardFactory.createAllCharacterCards(data);

            // Assert
            assertEquals(expectedFirstId, all.get(0).getId(),
                    "First element of createAllCharacterCards is not the first Hunter from JSON");
        }

        /**
         * Verifies that the list returned by
         * {@link CharacterCardFactory#createAllCharacterCards(GameDataDTO)} contains
         * cards from all three eras (I, II, III).
         *
         * <p>Component under test: {@code CharacterCardFactory} — era coverage in assembled list.</p>
         */
        @Test
        @DisplayName("createAllCharacterCards — all three eras are represented in the result")
        void createAllCharacterCards_WithFullGameData_AllErasAreRepresented() {
            // Arrange & Act
            List<CharacterInterface> all = CharacterCardFactory.createAllCharacterCards(data);

            // Assert
            assertTrue(all.stream().anyMatch(c -> c.getEra() == Era.I),   "Era I is missing from result");
            assertTrue(all.stream().anyMatch(c -> c.getEra() == Era.II),  "Era II is missing from result");
            assertTrue(all.stream().anyMatch(c -> c.getEra() == Era.III), "Era III is missing from result");
        }
    }
}