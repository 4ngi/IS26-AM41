//
//package it.polimi.ingsw.is26am41.Cards.Characters;
//
//import it.polimi.ingsw.is26am41.Model.Cards.Characters.Inventor;
//import it.polimi.ingsw.is26am41.Model.Enums.Era;
//import it.polimi.ingsw.is26am41.Model.Enums.InventorIconType;
//import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
//import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class InventorCardTest {
//
//    private PlayerInterface player;
//    private MyTribeInterface tribe;
//    private Inventor inventorCard;
//
//    @BeforeEach
//    void setUp() {
//        player = mock(PlayerInterface.class);
//        tribe = mock(MyTribeInterface.class);
//
//        when(player.getTribe()).thenReturn(tribe);
//
//        inventorCard = new Inventor(
//                13,
//                Era.I,
//                InventorIconType.LEAF, // cambia se necessario
//                2
//        );
//    }
//
//    @Test
//    void constructorShouldSetFieldsCorrectly() {
//        assertEquals(Era.I, inventorCard.getEra());
//        assertEquals(2, inventorCard.getMinPlayers());
//    }
//
//    @Test
//    void addToTribeShouldReturnTrue() {
//        boolean result = inventorCard.addToTribe(player);
//
//        assertTrue(result);
//    }
//
//    @Test
//    void addToTribeShouldAskPlayerForTribe() {
//        inventorCard.addToTribe(player);
//
//        verify(player, times(1)).getTribe();
//    }
//
//    @Test
//    void addToTribeShouldIncrementTotCount() {
//        inventorCard.addToTribe(player);
//
//        verify(tribe, times(1)).incrementTotCount();
//    }
//
//    @Test
//    void addToTribeShouldAddCorrectInventorIcon() {
//        inventorCard.addToTribe(player);
//
//        verify(tribe, times(1)).addInventorIcon(InventorIconType.LEAF);
//    }
//
//    @Test
//    void addToTribeShouldPerformAllExpectedUpdates() {
//        inventorCard.addToTribe(player);
//
//        verify(tribe).incrementTotCount();
//        verify(tribe).addInventorIcon(InventorIconType.LEAF);
//        verifyNoMoreInteractions(tribe);
//    }
//
//    @Test
//    void inventorCardShouldWorkWithDifferentIconTypes() {
//        Inventor anotherCard = new Inventor(
//                14,
//                Era.II,
//                InventorIconType.ARROW,
//                3
//        );
//
//        when(player.getTribe()).thenReturn(tribe);
//
//        anotherCard.addToTribe(player);
//
//        verify(tribe).addInventorIcon(InventorIconType.ARROW);
//    }
//}