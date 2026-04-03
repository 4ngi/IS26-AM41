package it.polimi.ingsw.is26am41.Cards.Characters;

import it.polimi.ingsw.is26am41.Cards.Era;
import it.polimi.ingsw.is26am41.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Player.PlayerInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HunterCardTest {

    private PlayerInterface player;
    private MyTribeInterface tribe;
    private HunterCard hunterWithoutHam;
    private HunterCard hunterWithHam;

    @BeforeEach
    void setUp() {
        player = mock(PlayerInterface.class);
        tribe = mock(MyTribeInterface.class);

        when(player.getTribe()).thenReturn(tribe);

        hunterWithoutHam = new HunterCard(1, Era.FIRST, false, 2);
        hunterWithHam = new HunterCard(2, Era.FIRST, true, 2);
    }

    @Test
    void constructorShouldSetFieldsCorrectly() {
        assertEquals(CharacterType.HUNTER, hunterWithoutHam.getCharacterType());
        assertEquals(Era.FIRST, hunterWithoutHam.getEra());
        assertEquals(2, hunterWithoutHam.getMinPlayers());
        assertFalse(hunterWithoutHam.hasHam());
    }

    @Test
    void constructorShouldSetHamFlagCorrectly() {
        assertTrue(hunterWithHam.hasHam());
    }

    @Test
    void addToTribeShouldReturnTrue() {
        boolean result = hunterWithoutHam.addToTribe(player);

        assertTrue(result);
    }

    @Test
    void addToTribeShouldAskPlayerForTribe() {
        hunterWithoutHam.addToTribe(player);

        verify(player).getTribe();
    }

    @Test
    void addToTribeShouldIncrementTotCount() {
        hunterWithoutHam.addToTribe(player);

        verify(tribe).incrementTotCount();
    }

    @Test
    void addToTribeShouldIncrementHunterCount() {
        hunterWithoutHam.addToTribe(player);

        verify(tribe).incrementHunterCount();
    }

    @Test
    void addToTribeWithoutHamShouldNotAddFood() {
        hunterWithoutHam.addToTribe(player);

        verify(player, never()).addFood(anyInt());
    }

    @Test
    void addToTribeWithHamShouldAddFood() {
        hunterWithHam.addToTribe(player);

        verify(player, atLeastOnce()).addFood(anyInt());
    }
}