package it.polimi.ingsw.is26am41.Model.Cards.Characters;

import it.polimi.ingsw.is26am41.Model.Enums.Era;
import it.polimi.ingsw.is26am41.Model.Player.MyTribeInterface;
import it.polimi.ingsw.is26am41.Model.Player.PlayerInterface;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ArtistTest {

    @Nested
    @DisplayName("Initialization")
    class InitializationTest {

        @Test
        @DisplayName("Constructor initializes common character values")
        void constructorInitializesArtist() {
            Artist artist = new Artist(1, Era.I, 2);

            assertEquals(1, artist.getId());
            assertEquals(Era.I, artist.getEra());
            assertEquals(2, artist.getMinPlayers());
        }
    }

    @Nested
    @DisplayName("Tribe effect")
    class TribeEffectTest {

        @Test
        @DisplayName("addToTribe increments total character count and artist count")
        void addToTribeIncrementsTotalCountAndArtistCount() {
            PlayerInterface player = mock(PlayerInterface.class);
            MyTribeInterface tribe = mock(MyTribeInterface.class);
            Artist artist = new Artist(2, Era.II, 3);

            when(player.getTribe()).thenReturn(tribe);

            artist.addToTribe(player);

            verify(player).getTribe();
            verify(tribe).incrementTotCount();
            verify(tribe).incrementArtistCount();
            verifyNoMoreInteractions(tribe);
        }
    }
}
