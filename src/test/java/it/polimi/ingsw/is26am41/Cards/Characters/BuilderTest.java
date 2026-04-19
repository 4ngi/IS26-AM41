//package it.polimi.ingsw.is26am41.Cards.Characters;
//
//import it.polimi.ingsw.is26am41.Model.Cards.Characters.Builder;
//import it.polimi.ingsw.is26am41.Model.Enums.Era;
//import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
//import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class BuilderTest {
//
//    private PlayerInterface player;
//    private MyTribeInterface tribe;
//    private Builder builder;
//
//    @BeforeEach
//    void setUp() {
//        player = mock(PlayerInterface.class);
//        tribe = mock(MyTribeInterface.class);
//
//        when(player.getTribe()).thenReturn(tribe);
//
//        builder = new Builder(7, Era.I, 2, 3, 2);
//    }
//
//    @Test
//    void constructorShouldSetFieldsCorrectly() {
//        assertEquals(2, builder.getDiscount());
//        assertEquals(3, builder.getEndGamePP());
//        assertEquals(Era.I, builder.getEra());
//        assertEquals(2, builder.getMinPlayers());
//    }
//
//    @Test
//    void addToTribeShouldReturnTrue() {
//        boolean result = builder.addToTribe(player);
//
//        assertTrue(result);
//    }
//
//    @Test
//    void addToTribeShouldAskPlayerForTribe() {
//        builder.addToTribe(player);
//
//        verify(player, times(1)).getTribe();
//    }
//
//    @Test
//    void addToTribeShouldIncrementTotCount() {
//        builder.addToTribe(player);
//
//        verify(tribe, times(1)).incrementTotCount();
//    }
//
//    @Test
//    void addToTribeShouldAddBuilderDiscountToTribe() {
//        builder.addToTribe(player);
//
//        verify(tribe, times(1)).addBuildersDiscount(2);
//    }
//
//    @Test
//    void addToTribeShouldAddEndGamePPToTribe() {
//        builder.addToTribe(player);
//
//        verify(tribe, times(1)).addBuildersPP(3);
//    }
//
//    @Test
//    void addToTribeShouldPerformAllExpectedUpdatesOnTribe() {
//        builder.addToTribe(player);
//
//        verify(tribe).incrementTotCount();
//        verify(tribe).addBuildersDiscount(2);
//        verify(tribe).addBuildersPP(3);
//        verifyNoMoreInteractions(tribe);
//    }
//
//    @Test
//    void builderCardShouldSupportZeroValues() {
//        Builder zeroBuilder = new Builder(8, Era.II, 0, 0, 3);
//
//        boolean result = zeroBuilder.addToTribe(player);
//
//        assertTrue(result);
//        verify(tribe).incrementTotCount();
//        verify(tribe).addBuildersDiscount(0);
//        verify(tribe).addBuildersPP(0);
//    }
//}