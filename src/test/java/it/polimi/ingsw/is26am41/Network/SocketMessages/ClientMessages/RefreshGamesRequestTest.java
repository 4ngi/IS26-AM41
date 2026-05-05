package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class RefreshGamesRequestTest {

    // getType() — this message must always identify itself as REFRESH_GAMES_REQUEST
    @Test
    void getType_shouldAlwaysReturnRefreshGamesRequest() {
        RefreshGamesRequest req = new RefreshGamesRequest("tok");
        assertEquals(MessageType.REFRESH_GAMES_REQUEST, req.getType());
    }

    // token()
    // Verify that the exact string passed in is the one returned.
    // Also test an empty string
    @Test
    void token_shouldStoreExactValue() {
        RefreshGamesRequest req = new RefreshGamesRequest("myToken123");
        assertEquals("myToken123", req.token());
    }

    @Test
    void token_emptyString_shouldBeStored() {
        RefreshGamesRequest req = new RefreshGamesRequest("");
        assertEquals("", req.token());
    }

    // Serialization: the test serializes the object and deserializes it back
    // simulating what happens on socket
    @Test
    void serialization_shouldPreserveAllFields() throws IOException, ClassNotFoundException {
        RefreshGamesRequest original = new RefreshGamesRequest("tok999");

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        new ObjectOutputStream(bos).writeObject(original);

        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
        RefreshGamesRequest restored = (RefreshGamesRequest) ois.readObject();

        assertEquals(original.token(), restored.token());
        assertEquals(original.getType(), restored.getType());
    }
}