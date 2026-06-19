package it.polimi.ingsw.is26am41.Model.Player;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    private static final String NICKNAME = "Alice";
    private static final Totem TOTEM = Totem.values()[0];

    private static final int FOOD_AMOUNT = 8;
    private static final int PP_AMOUNT = 12;

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player(NICKNAME, TOTEM);
    }

    @Test
    @DisplayName("constructor_WhenCreated_InitializesNicknameAndTotem")
    void constructor_WhenCreated_InitializesNicknameAndTotem() {
        assertEquals(NICKNAME, player.getNickname());
        assertEquals(TOTEM, player.getTotem());
    }

    @Test
    @DisplayName("constructor_WhenCreated_InitializesFoodAndPPToZero")
    void constructor_WhenCreated_InitializesFoodAndPPToZero() {
        assertEquals(0, player.getFood());
        assertEquals(0, player.getPP());
    }

    @Test
    @DisplayName("constructor_WhenCreated_InitializesTribe")
    void constructor_WhenCreated_InitializesTribe() {
        assertNotNull(player.getTribe());
        assertInstanceOf(MyTribe.class, player.getTribe());
    }

    @Test
    @DisplayName("addFood_WhenPositiveAmount_AddsFood")
    void addFood_WhenPositiveAmount_AddsFood() {
        player.addFood(FOOD_AMOUNT);

        assertEquals(FOOD_AMOUNT, player.getFood());
    }

    @Test
    @DisplayName("addFood_WhenNegativeAmountWouldGoBelowZero_ClampsFoodToZero")
    void addFood_WhenNegativeAmountWouldGoBelowZero_ClampsFoodToZero() {
        player.addFood(FOOD_AMOUNT);
        player.addFood(-(FOOD_AMOUNT + 1));

        assertEquals(0, player.getFood());
    }

    @Test
    @DisplayName("addFood_WhenNegativeAmountDoesNotGoBelowZero_SubtractsFood")
    void addFood_WhenNegativeAmountDoesNotGoBelowZero_SubtractsFood() {
        player.addFood(FOOD_AMOUNT);
        player.addFood(-3);

        assertEquals(FOOD_AMOUNT - 3, player.getFood());
    }

    @Test
    @DisplayName("addPP_WhenPositiveAmount_AddsPrestigePoints")
    void addPP_WhenPositiveAmount_AddsPrestigePoints() {
        player.addPP(PP_AMOUNT);

        assertEquals(PP_AMOUNT, player.getPP());
    }

    @Test
    @DisplayName("addPP_WhenCalledMultipleTimes_AccumulatesPrestigePoints")
    void addPP_WhenCalledMultipleTimes_AccumulatesPrestigePoints() {
        player.addPP(PP_AMOUNT);
        player.addPP(PP_AMOUNT);

        assertEquals(PP_AMOUNT * 2, player.getPP());
    }

    @Test
    @DisplayName("canAfford_WhenFoodEqualsCost_ReturnsTrue")
    void canAfford_WhenFoodEqualsCost_ReturnsTrue() {
        player.addFood(FOOD_AMOUNT);

        assertTrue(player.canAfford(FOOD_AMOUNT));
    }

    @Test
    @DisplayName("canAfford_WhenFoodExceedsCost_ReturnsTrue")
    void canAfford_WhenFoodExceedsCost_ReturnsTrue() {
        player.addFood(FOOD_AMOUNT);

        assertTrue(player.canAfford(FOOD_AMOUNT - 1));
    }

    @Test
    @DisplayName("canAfford_WhenFoodIsLowerThanCost_ReturnsFalse")
    void canAfford_WhenFoodIsLowerThanCost_ReturnsFalse() {
        player.addFood(FOOD_AMOUNT - 1);

        assertFalse(player.canAfford(FOOD_AMOUNT));
    }

    @Test
    @DisplayName("getTribe_WhenCalledMultipleTimes_ReturnsSameTribeInstance")
    void getTribe_WhenCalledMultipleTimes_ReturnsSameTribeInstance() {
        assertSame(player.getTribe(), player.getTribe());
    }
}