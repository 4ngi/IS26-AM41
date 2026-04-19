//package it.polimi.ingsw.is26am41.Cards.Characters;
//
//import it.polimi.ingsw.is26am41.Model.Cards.Characters.Shaman;
//import it.polimi.ingsw.is26am41.Model.Enums.Era;
//import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
//import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class ShamanCardTest {
//
//    private PlayerInterface player;
//    private MyTribeInterface tribe;
//    private Shaman shamanCard;
//
//    @BeforeEach
//    void setUp() {
//        player = mock(PlayerInterface.class);
//        tribe = mock(MyTribeInterface.class);
//
//        when(player.getTribe()).thenReturn(tribe);
//
//        shamanCard = new Shaman(3, Era.I, 2, 2);
//    }
//
//    @Test
//    void constructorShouldSetFieldsCorrectly() {
//        assertEquals(Era.I, shamanCard.getEra());
//        assertEquals(2, shamanCard.getMinPlayers());
//        assertEquals(2, shamanCard.getStars());
//    }
//
//    @Test
//    void addToTribeShouldReturnTrue() {
//        boolean result = shamanCard.addToTribe(player);
//
//        assertTrue(result);
//    }
//
//    @Test
//    void addToTribeShouldAskPlayerForTribe() {
//        shamanCard.addToTribe(player);
//
//        verify(player).getTribe();
//    }
//
//    @Test
//    void addToTribeShouldIncrementTotCount() {
//        shamanCard.addToTribe(player);
//
//        verify(tribe).incrementTotCount();
//    }
//
//    @Test
//    void addToTribeShouldAddShamanStarsToTribe() {
//        shamanCard.addToTribe(player);
//
//        verify(tribe).addShamanStars(2);
//    }
//
//    @Test
//    void addToTribeShouldPerformAllExpectedUpdates() {
//        shamanCard.addToTribe(player);
//
//        verify(tribe).incrementTotCount();
//        verify(tribe).addShamanStars(2);
//        verifyNoMoreInteractions(tribe);
//    }
//
//    @Test
//    void shamanCardShouldSupportZeroStarsIfAllowed() {
//        Shaman zeroStarsShaman = new Shaman(4, Era.I, 0, 2);
//
//        boolean result = zeroStarsShaman.addToTribe(player);
//
//        assertTrue(result);
//        verify(tribe).incrementTotCount();
//        verify(tribe).addShamanStars(0);
//    }
//}