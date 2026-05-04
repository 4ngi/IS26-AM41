package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class GetGamesRequestTest {

    // getType() — this message must always identify itself as GET_GAMES_REQUEST
    @Test
    void getType_shouldAlwaysReturnGetGamesRequest() {
        GetGamesRequest req = new GetGamesRequest("tok");
        assertEquals(MessageType.GET_GAMES_REQUEST, req.getType());
    }

    // token()
    // Verify that the exact string passed in is the one returned.
    @Test
    void token_shouldStoreExactValue() {
        GetGamesRequest req = new GetGamesRequest("myToken123");
        assertEquals("myToken123", req.token());
    }
    @Test
    void token_emptyString_shouldBeStored() {
        GetGamesRequest req = new GetGamesRequest("");
        assertEquals("", req.token());
    }

    // Serialization: the test serializes the object and deserializes it back
    // simulating what happens on socket
    @Test
    void serialization_shouldPreserveAllFields() throws IOException, ClassNotFoundException {
        GetGamesRequest original = new GetGamesRequest("tok999");

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        new ObjectOutputStream(bos).writeObject(original);

        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
        GetGamesRequest restored = (GetGamesRequest) ois.readObject();

        assertEquals(original.token(), restored.token());
        assertEquals(original.getType(), restored.getType());
    }
}