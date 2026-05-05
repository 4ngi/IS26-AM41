package it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class TokenMessageTest {

    // getType() — this message must always identify itself as TOKEN
    @Test
    void getType_shouldAlwaysReturnToken() {
        TokenMessage msg = new TokenMessage("abc123");
        assertEquals(MessageType.TOKEN, msg.getType());
    }

    // token()
    // Verify that the exact string passed in is the one returned.
    @Test
    void token_shouldStoreExactValue() {
        TokenMessage msg = new TokenMessage("abc123");
        assertEquals("abc123", msg.token());
    }

    // Test an empty string
    @Test
    void token_emptyString_shouldBeStored() {
        TokenMessage msg = new TokenMessage("");
        assertEquals("", msg.token());
    }

    // Test a long token with mixed characters
    @Test
    void token_uuidLikeString_shouldBeStored() {
        String uuid = "550e8400-e29b-41d4-a716-446655440000";
        TokenMessage msg = new TokenMessage(uuid);
        assertEquals(uuid, msg.token());
    }

    // Serialization: the test serializes the object and deserializes it back
    // simulating what happens on socket
    @Test
    void serialization_shouldPreserveAllFields() throws IOException, ClassNotFoundException {
        TokenMessage original = new TokenMessage("550e8400-e29b-41d4-a716-446655440000");

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        new ObjectOutputStream(bos).writeObject(original);

        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
        TokenMessage restored = (TokenMessage) ois.readObject();

        assertEquals(original.token(), restored.token());
        assertEquals(original.getType(), restored.getType());
    }
}