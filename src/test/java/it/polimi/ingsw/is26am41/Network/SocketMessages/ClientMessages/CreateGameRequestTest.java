package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class CreateGameRequestTest {

    // getType() — this message must always identify itself as CREATE_GAME_REQUEST
    @Test
    void getType_shouldAlwaysReturnCreateGameRequest() {
        CreateGameRequest req = new CreateGameRequest("tok", 2, "Mario", Totem.RED);
        assertEquals(MessageType.CREATE_GAME_REQUEST, req.getType());
    }

    // numPlayers() — boundary values
    @Test
    void numPlayers_minimumBoundary_shouldBeStored() {
        CreateGameRequest req = new CreateGameRequest("tok", 2, "Mario", Totem.RED);
        assertEquals(2, req.numPlayers());
    }

    @Test
    void numPlayers_maximumBoundary_shouldBeStored() {
        CreateGameRequest req = new CreateGameRequest("tok", 5, "Mario", Totem.RED);
        assertEquals(5, req.numPlayers());
    }


    // token()
    // Verify that the exact string passed in is the one returned.
    // Also test an empty string
        @Test
        void token_shouldStoreExactValue() {
            CreateGameRequest req = new CreateGameRequest("myToken123", 3, "Luigi", Totem.BLUE);
            assertEquals("myToken123", req.token());
        }

        @Test
        void token_emptyString_shouldBeStored() {
            CreateGameRequest req = new CreateGameRequest("", 2, "Luigi", Totem.BLUE);
            assertEquals("", req.token());
        }

    // nickname()
    // Test a normal nickname and one with a space.
        @Test
        void nickname_shouldStoreExactValue() {
            CreateGameRequest req = new CreateGameRequest("tok", 2, "Luigi", Totem.YELLOW);
            assertEquals("Luigi", req.nickname());
        }

        @Test
        void nickname_withSpaces_shouldBeStored() {
            CreateGameRequest req = new CreateGameRequest("tok", 2, "Mario Rossi", Totem.WHITE);
            assertEquals("Mario Rossi", req.nickname());
        }

// Serialization: the test serializes the object and deserializes it back — simulating what happens onsocket
        @Test
        void serialization_shouldPreserveAllFields() throws IOException, ClassNotFoundException {
            CreateGameRequest original = new CreateGameRequest("tok999", 4, "Bowser", Totem.PURPLE);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            new ObjectOutputStream(bos).writeObject(original);

            ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
            CreateGameRequest restored = (CreateGameRequest) ois.readObject();

            assertEquals(original.token(), restored.token());
            assertEquals(original.numPlayers(), restored.numPlayers());
            assertEquals(original.nickname(), restored.nickname());
            assertEquals(original.totem(), restored.totem());
            assertEquals(original.getType(), restored.getType());
        }
    }