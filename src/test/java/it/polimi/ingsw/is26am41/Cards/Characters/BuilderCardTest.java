package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BuilderCardTest {

    private PlayerInterface player;
    private MyTribeInterface tribe;
    private BuilderCard builderCard;

    @BeforeEach
    void setUp() {
        player = mock(PlayerInterface.class);
        tribe = mock(MyTribeInterface.class);

        when(player.getTribe()).thenReturn(tribe);

        builderCard = new BuilderCard(7, Era.FIRST, 2, 3, 2);
    }

    @Test
    void constructorShouldSetFieldsCorrectly() {
        assertEquals(2, builderCard.getDiscount());
        assertEquals(3, builderCard.getEndGamePP());
        assertEquals(CharacterType.BUILDER, builderCard.getCharacterType());
        assertEquals(Era.FIRST, builderCard.getEra());
        assertEquals(2, builderCard.getMinPlayers());
    }

    @Test
    void addToTribeShouldReturnTrue() {
        boolean result = builderCard.addToTribe(player);

        assertTrue(result);
    }

    @Test
    void addToTribeShouldAskPlayerForTribe() {
        builderCard.addToTribe(player);

        verify(player, times(1)).getTribe();
    }

    @Test
    void addToTribeShouldIncrementTotCount() {
        builderCard.addToTribe(player);

        verify(tribe, times(1)).incrementTotCount();
    }

    @Test
    void addToTribeShouldAddBuilderDiscountToTribe() {
        builderCard.addToTribe(player);

        verify(tribe, times(1)).addBuildersDiscount(2);
    }

    @Test
    void addToTribeShouldAddEndGamePPToTribe() {
        builderCard.addToTribe(player);

        verify(tribe, times(1)).addBuildersPP(3);
    }

    @Test
    void addToTribeShouldPerformAllExpectedUpdatesOnTribe() {
        builderCard.addToTribe(player);

        verify(tribe).incrementTotCount();
        verify(tribe).addBuildersDiscount(2);
        verify(tribe).addBuildersPP(3);
        verifyNoMoreInteractions(tribe);
    }

    @Test
    void builderCardShouldSupportZeroValues() {
        BuilderCard zeroBuilder = new BuilderCard(8, Era.SECOND, 0, 0, 3);

        boolean result = zeroBuilder.addToTribe(player);

        assertTrue(result);
        verify(tribe).incrementTotCount();
        verify(tribe).addBuildersDiscount(0);
        verify(tribe).addBuildersPP(0);
    }
}