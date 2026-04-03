package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShamanCardTest {

    private PlayerInterface player;
    private MyTribeInterface tribe;
    private ShamanCard shamanCard;

    @BeforeEach
    void setUp() {
        player = mock(PlayerInterface.class);
        tribe = mock(MyTribeInterface.class);

        when(player.getTribe()).thenReturn(tribe);

        shamanCard = new ShamanCard(3, Era.FIRST, 2, 2);
    }

    @Test
    void constructorShouldSetFieldsCorrectly() {
        assertEquals(CharacterType.SHAMAN, shamanCard.getCharacterType());
        assertEquals(Era.FIRST, shamanCard.getEra());
        assertEquals(2, shamanCard.getMinPlayers());
        assertEquals(2, shamanCard.getStars());
    }

    @Test
    void addToTribeShouldReturnTrue() {
        boolean result = shamanCard.addToTribe(player);

        assertTrue(result);
    }

    @Test
    void addToTribeShouldAskPlayerForTribe() {
        shamanCard.addToTribe(player);

        verify(player).getTribe();
    }

    @Test
    void addToTribeShouldIncrementTotCount() {
        shamanCard.addToTribe(player);

        verify(tribe).incrementTotCount();
    }

    @Test
    void addToTribeShouldAddShamanStarsToTribe() {
        shamanCard.addToTribe(player);

        verify(tribe).addShamanStars(2);
    }

    @Test
    void addToTribeShouldPerformAllExpectedUpdates() {
        shamanCard.addToTribe(player);

        verify(tribe).incrementTotCount();
        verify(tribe).addShamanStars(2);
        verifyNoMoreInteractions(tribe);
    }

    @Test
    void shamanCardShouldSupportZeroStarsIfAllowed() {
        ShamanCard zeroStarsShaman = new ShamanCard(4, Era.FIRST, 0, 2);

        boolean result = zeroStarsShaman.addToTribe(player);

        assertTrue(result);
        verify(tribe).incrementTotCount();
        verify(tribe).addShamanStars(0);
    }
}