package it.polimi.ingsw.is26am41.Model.Player;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Player} class.
 *
 * <p>Verifies the correct behavior of the constructor, food management,
 * prestige points (PP), affordability checks, and tribe initialization.</p>
 *
 * <p>Follows the AAA (Arrange, Act, Assert) pattern and uses named constants
 * to avoid magic strings and magic numbers.</p>
 */
class PlayerTest {

    /** Test nickname used to initialize the player. */
    private static final String NICKNAME = "Alice";

    /** Test totem assigned to the player. */
    private static final Totem TOTEM = Totem.values()[0];

    /** Food amount used in food-related tests. */
    private static final int FOOD_AMOUNT = 8;

    /** Amount subtracted in the partial food subtraction test. */
    private static final int FOOD_SUBTRACT_AMOUNT = 3;

    /** Prestige points amount used in PP-related tests. */
    private static final int PP_AMOUNT = 12;

    /** Player instance recreated before each test to ensure isolation. */
    private Player player;

    /**
     * Creates a fresh {@link Player} instance before each test,
     * ensuring full isolation between test cases.
     */
    @BeforeEach
    void setUp() {
        player = new Player(NICKNAME, TOTEM);
    }

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    /**
     * Verifies that the constructor correctly initializes the nickname and totem.
     */
    @Test
    @DisplayName("constructor_WhenCreated_InitializesNicknameAndTotem")
    void constructor_WhenCreated_InitializesNicknameAndTotem() {
        assertEquals(NICKNAME, player.getNickname());
        assertEquals(TOTEM, player.getTotem());
    }

    /**
     * Verifies that the constructor initializes food and PP to zero.
     */
    @Test
    @DisplayName("constructor_WhenCreated_InitializesFoodAndPPToZero")
    void constructor_WhenCreated_InitializesFoodAndPPToZero() {
        assertEquals(0, player.getFood());
        assertEquals(0, player.getPP());
    }

    /**
     * Verifies that the constructor creates a valid {@link MyTribe} instance.
     */
    @Test
    @DisplayName("constructor_WhenCreated_InitializesTribe")
    void constructor_WhenCreated_InitializesTribe() {
        assertNotNull(player.getTribe());
        assertInstanceOf(MyTribe.class, player.getTribe());
    }

    // -----------------------------------------------------------------------
    // addFood
    // -----------------------------------------------------------------------

    /**
     * Verifies that {@code addFood} with a positive amount correctly increases food.
     */
    @Test
    @DisplayName("addFood_WhenPositiveAmount_AddsFood")
    void addFood_WhenPositiveAmount_AddsFood() {
        // Act
        player.addFood(FOOD_AMOUNT);

        // Assert
        assertEquals(FOOD_AMOUNT, player.getFood());
    }

    /**
     * Verifies that {@code addFood} with a negative amount that would bring
     * food below zero clamps it to zero instead.
     */
    @Test
    @DisplayName("addFood_WhenNegativeAmountWouldGoBelowZero_ClampsFoodToZero")
    void addFood_WhenNegativeAmountWouldGoBelowZero_ClampsFoodToZero() {
        // Arrange
        player.addFood(FOOD_AMOUNT);

        // Act
        player.addFood(-(FOOD_AMOUNT + 1));

        // Assert
        assertEquals(0, player.getFood());
    }

    /**
     * Verifies that {@code addFood} with a negative amount that does not
     * bring food below zero correctly subtracts from the current food.
     */
    @Test
    @DisplayName("addFood_WhenNegativeAmountDoesNotGoBelowZero_SubtractsFood")
    void addFood_WhenNegativeAmountDoesNotGoBelowZero_SubtractsFood() {
        // Arrange
        player.addFood(FOOD_AMOUNT);

        // Act
        player.addFood(-FOOD_SUBTRACT_AMOUNT);

        // Assert
        assertEquals(FOOD_AMOUNT - FOOD_SUBTRACT_AMOUNT, player.getFood());
    }

    // -----------------------------------------------------------------------
    // addPP
    // -----------------------------------------------------------------------

    /**
     * Verifies that {@code addPP} with a positive amount correctly increases prestige points.
     */
    @Test
    @DisplayName("addPP_WhenPositiveAmount_AddsPrestigePoints")
    void addPP_WhenPositiveAmount_AddsPrestigePoints() {
        // Act
        player.addPP(PP_AMOUNT);

        // Assert
        assertEquals(PP_AMOUNT, player.getPP());
    }

    /**
     * Verifies that multiple calls to {@code addPP} correctly accumulate prestige points.
     */
    @Test
    @DisplayName("addPP_WhenCalledMultipleTimes_AccumulatesPrestigePoints")
    void addPP_WhenCalledMultipleTimes_AccumulatesPrestigePoints() {
        // Act
        player.addPP(PP_AMOUNT);
        player.addPP(PP_AMOUNT);

        // Assert
        assertEquals(PP_AMOUNT * 2, player.getPP());
    }

    // -----------------------------------------------------------------------
    // canAfford
    // -----------------------------------------------------------------------

    /**
     * Verifies that {@code canAfford} returns {@code true} when food equals the cost.
     */
    @Test
    @DisplayName("canAfford_WhenFoodEqualsCost_ReturnsTrue")
    void canAfford_WhenFoodEqualsCost_ReturnsTrue() {
        // Arrange
        player.addFood(FOOD_AMOUNT);

        // Assert
        assertTrue(player.canAfford(FOOD_AMOUNT));
    }

    /**
     * Verifies that {@code canAfford} returns {@code true} when food exceeds the cost.
     */
    @Test
    @DisplayName("canAfford_WhenFoodExceedsCost_ReturnsTrue")
    void canAfford_WhenFoodExceedsCost_ReturnsTrue() {
        // Arrange
        player.addFood(FOOD_AMOUNT);

        // Assert
        assertTrue(player.canAfford(FOOD_AMOUNT - 1));
    }

    /**
     * Verifies that {@code canAfford} returns {@code false} when food is less than the cost.
     */
    @Test
    @DisplayName("canAfford_WhenFoodIsLowerThanCost_ReturnsFalse")
    void canAfford_WhenFoodIsLowerThanCost_ReturnsFalse() {
        // Arrange
        player.addFood(FOOD_AMOUNT - 1);

        // Assert
        assertFalse(player.canAfford(FOOD_AMOUNT));
    }

    // -----------------------------------------------------------------------
    // getTribe
    // -----------------------------------------------------------------------

    /**
     * Verifies that {@code getTribe} always returns the same tribe instance.
     */
    @Test
    @DisplayName("getTribe_WhenCalledMultipleTimes_ReturnsSameTribeInstance")
    void getTribe_WhenCalledMultipleTimes_ReturnsSameTribeInstance() {
        assertSame(player.getTribe(), player.getTribe());
    }
}