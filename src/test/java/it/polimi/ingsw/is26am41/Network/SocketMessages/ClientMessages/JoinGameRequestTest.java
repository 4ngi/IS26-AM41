package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Model.Enums.Totem;
import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class JoinGameRequestTest {

    // getType() — this message must always identify itself as JOIN_GAME_REQUEST
    @Test
    void getType_shouldAlwaysReturnJoinGameRequest() {
        JoinGameRequest req = new JoinGameRequest("tok", 1, "Mario", Totem.RED);
        assertEquals(MessageType.JOIN_GAME_REQUEST, req.getType());
    }

    // gameId()
    // Test a normal positive id and zero, which is a valid edge case
    // (e.g. the first game created on the server could have id 0)
    @Test
    void gameId_positiveValue_shouldBeStored() {
        JoinGameRequest req = new JoinGameRequest("tok", 42, "Mario", Totem.RED);
        assertEquals(42, req.gameId());
    }

    @Test
    void gameId_zero_shouldBeStored() {
        JoinGameRequest req = new JoinGameRequest("tok", 0, "Mario", Totem.RED);
        assertEquals(0, req.gameId());
    }

    // token()
    // Verify that the exact string passed in is the one returned.
    // Also test an empty string
    @Test
    void token_shouldStoreExactValue() {
        JoinGameRequest req = new JoinGameRequest("myToken123", 1, "Luigi", Totem.BLUE);
        assertEquals("myToken123", req.token());
    }

    @Test
    void token_emptyString_shouldBeStored() {
        JoinGameRequest req = new JoinGameRequest("", 1, "Luigi", Totem.BLUE);
        assertEquals("", req.token());
    }

    // nickname()
    // Test a normal nickname and one with a space.
    @Test
    void nickname_shouldStoreExactValue() {
        JoinGameRequest req = new JoinGameRequest("tok", 1, "Luigi", Totem.YELLOW);
        assertEquals("Luigi", req.nickname());
    }

    @Test
    void nickname_withSpaces_shouldBeStored() {
        JoinGameRequest req = new JoinGameRequest("tok", 1, "Mario Rossi", Totem.WHITE);
        assertEquals("Mario Rossi", req.nickname());
    }

    // totem()
    // Test all five real Totem values explicitly
    @Test
    void totem_red_shouldBeStored() {
        JoinGameRequest req = new JoinGameRequest("tok", 1, "Mario", Totem.RED);
        assertEquals(Totem.RED, req.totem());
    }

    @Test
    void totem_blue_shouldBeStored() {
        JoinGameRequest req = new JoinGameRequest("tok", 1, "Mario", Totem.BLUE);
        assertEquals(Totem.BLUE, req.totem());
    }

    @Test
    void totem_yellow_shouldBeStored() {
        JoinGameRequest req = new JoinGameRequest("tok", 1, "Mario", Totem.YELLOW);
        assertEquals(Totem.YELLOW, req.totem());
    }

    @Test
    void totem_white_shouldBeStored() {
        JoinGameRequest req = new JoinGameRequest("tok", 1, "Mario", Totem.WHITE);
        assertEquals(Totem.WHITE, req.totem());
    }

    @Test
    void totem_purple_shouldBeStored() {
        JoinGameRequest req = new JoinGameRequest("tok", 1, "Mario", Totem.PURPLE);
        assertEquals(Totem.PURPLE, req.totem());
    }

    // Serialization: the test serializes the object and deserializes it back
    // simulating what happens on socket
    @Test
    void serialization_shouldPreserveAllFields() throws IOException, ClassNotFoundException {
        JoinGameRequest original = new JoinGameRequest("tok999", 7, "Bowser", Totem.PURPLE);

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        new ObjectOutputStream(bos).writeObject(original);

        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
        JoinGameRequest restored = (JoinGameRequest) ois.readObject();

        assertEquals(original.token(), restored.token());
        assertEquals(original.gameId(), restored.gameId());
        assertEquals(original.nickname(), restored.nickname());
        assertEquals(original.totem(), restored.totem());
        assertEquals(original.getType(), restored.getType());
    }
}