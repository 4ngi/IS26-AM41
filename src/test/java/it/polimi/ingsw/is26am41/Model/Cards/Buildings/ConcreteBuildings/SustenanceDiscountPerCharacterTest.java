package it.polimi.ingsw.is26am41.Model.Cards.Buildings.ConcreteBuildings;

import it.polimi.ingsw.is26am41.Model.Enums.CharacterType;
import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link SustenanceDiscountPerCharacter}.
 */
@ExtendWith(MockitoExtension.class)
class SustenanceDiscountPerCharacterTest {

    /** Mocked player affected by the building effect. */
    @Mock
    private PlayerInterface player;

    /** Mocked tribe associated with the player. */
    @Mock
    private MyTribeInterface tribe;

    /** System under test. */
    private SustenanceDiscountPerCharacter sustenanceDiscountPerCharacter;

    /** Era assigned to the building. */
    private static final Era ERA = Era.values()[0];

    /** Identifier assigned to the building. */
    private static final int BUILDING_ID = 1;

    /** Food cost assigned to the building. */
    private static final int FOOD_COST = 2;

    /** Prestige-point value assigned to the building. */
    private static final int PP = 5;

    /** Character type affected by the discount. */
    private static final CharacterType CHARACTER = CharacterType.ARTIST;

    /** Initial number of matching characters. */
    private static final int INITIAL_CHARACTER_COUNT = 2;

    /** Updated number of matching characters. */
    private static final int UPDATED_CHARACTER_COUNT = 5;

    /** Discount gained after the character count increases. */
    private static final int EXPECTED_DISCOUNT =
            UPDATED_CHARACTER_COUNT - INITIAL_CHARACTER_COUNT;

    /**
     * Creates a fresh building instance before each test.
     */
    @BeforeEach
    void setUp() {
        sustenanceDiscountPerCharacter =
                new SustenanceDiscountPerCharacter(
                        ERA,
                        BUILDING_ID,
                        FOOD_COST,
                        PP,
                        CHARACTER
                );
    }

    /**
     * Verifies that the first sustenance event applies a discount equal to
     * the current number of matching characters.
     */
    @Test
    @DisplayName("onSustenance_WhenFirstCalled_AddsDiscountEqualToCharacterCount")
    void onSustenance_WhenFirstCalled_AddsDiscountEqualToCharacterCount() {
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getCountByType(CHARACTER))
                .thenReturn(INITIAL_CHARACTER_COUNT);

        sustenanceDiscountPerCharacter.onSustenance(player);

        verify(tribe).addSusDiscount(INITIAL_CHARACTER_COUNT);
    }

    /**
     * Verifies that later sustenance events apply only the discount generated
     * by newly acquired matching characters.
     */
    @Test
    @DisplayName("onSustenance_WhenCharacterCountIncreases_AddsOnlyNewDiscount")
    void onSustenance_WhenCharacterCountIncreases_AddsOnlyNewDiscount() {
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getCountByType(CHARACTER))
                .thenReturn(INITIAL_CHARACTER_COUNT, UPDATED_CHARACTER_COUNT);

        sustenanceDiscountPerCharacter.onSustenance(player);
        sustenanceDiscountPerCharacter.onSustenance(player);

        verify(tribe).addSusDiscount(INITIAL_CHARACTER_COUNT);
        verify(tribe).addSusDiscount(EXPECTED_DISCOUNT);
    }

    /**
     * Verifies that no additional discount is applied when the number of
     * matching characters remains unchanged.
     */
    @Test
    @DisplayName("onSustenance_WhenCharacterCountDoesNotIncrease_DoesNotAddDiscount")
    void onSustenance_WhenCharacterCountDoesNotIncrease_DoesNotAddDiscount() {
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getCountByType(CHARACTER))
                .thenReturn(INITIAL_CHARACTER_COUNT, INITIAL_CHARACTER_COUNT);

        sustenanceDiscountPerCharacter.onSustenance(player);
        sustenanceDiscountPerCharacter.onSustenance(player);

        verify(tribe).addSusDiscount(INITIAL_CHARACTER_COUNT);
        verify(tribe, never()).addSusDiscount(0);
    }

    /**
     * Verifies that no discount is applied when the player has no matching
     * characters.
     */
    @Test
    @DisplayName("onSustenance_WhenPlayerHasNoMatchingCharacters_DoesNotAddDiscount")
    void onSustenance_WhenPlayerHasNoMatchingCharacters_DoesNotAddDiscount() {
        when(player.getTribe()).thenReturn(tribe);
        when(tribe.getCountByType(CHARACTER)).thenReturn(0);

        sustenanceDiscountPerCharacter.onSustenance(player);

        verify(tribe, never()).addSusDiscount(0);
    }
}