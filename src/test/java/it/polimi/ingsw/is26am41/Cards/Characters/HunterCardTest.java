//package it.polimi.ingsw.is26am41.Cards.Characters;
//
//import it.polimi.ingsw.is26am41.Model.Cards.Characters.Hunter;
//import it.polimi.ingsw.is26am41.Model.Enums.Era;
//import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
//import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class HunterCardTest {
//
//    private PlayerInterface player;
//    private MyTribeInterface tribe;
//    private Hunter hunterWithoutHam;
//    private Hunter hunterWithHam;
//
//    @BeforeEach
//    void setUp() {
//        player = mock(PlayerInterface.class);
//        tribe = mock(MyTribeInterface.class);
//
//        when(player.getTribe()).thenReturn(tribe);
//
//        hunterWithoutHam = new Hunter(1, Era.I, false, 2);
//        hunterWithHam = new Hunter(2, Era.I, true, 2);
//    }
//
//    @Test
//    void constructorShouldSetFieldsCorrectly() {
//        assertEquals(Era.I, hunterWithoutHam.getEra());
//        assertEquals(2, hunterWithoutHam.getMinPlayers());
//        assertFalse(hunterWithoutHam.hasHam());
//    }
//
//    @Test
//    void constructorShouldSetHamFlagCorrectly() {
//        assertTrue(hunterWithHam.hasHam());
//    }
//
//    @Test
//    void addToTribeShouldReturnTrue() {
//        boolean result = hunterWithoutHam.addToTribe(player);
//
//        assertTrue(result);
//    }
//
//    @Test
//    void addToTribeShouldAskPlayerForTribe() {
//        hunterWithoutHam.addToTribe(player);
//
//        verify(player).getTribe();
//    }
//
//    @Test
//    void addToTribeShouldIncrementTotCount() {
//        hunterWithoutHam.addToTribe(player);
//
//        verify(tribe).incrementTotCount();
//    }
//
//    @Test
//    void addToTribeShouldIncrementHunterCount() {
//        hunterWithoutHam.addToTribe(player);
//
//        verify(tribe).incrementHunterCount();
//    }
//
//    @Test
//    void addToTribeWithoutHamShouldNotAddFood() {
//        hunterWithoutHam.addToTribe(player);
//
//        verify(player, never()).addFood(anyInt());
//    }
//
//    @Test
//    void addToTribeWithHamShouldAddFood() {
//        hunterWithHam.addToTribe(player);
//
//        verify(player, atLeastOnce()).addFood(anyInt());
//    }
//}