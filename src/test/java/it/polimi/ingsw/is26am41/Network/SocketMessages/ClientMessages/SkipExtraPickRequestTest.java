package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class SkipExtraPickRequestTest {

    // getType() — this message must always identify itself as SKIP_EXTRA_PICK_REQUEST
    @Test
    void getType_shouldAlwaysReturnSkipExtraPickRequest() {
        SkipExtraPickRequest req = new SkipExtraPickRequest("tok");
        assertEquals(MessageType.SKIP_EXTRA_PICK_REQUEST, req.getType());
    }

    // token()
    // Verify that the exact string passed in is the one returned.
    // Also test an empty string
    @Test
    void token_shouldStoreExactValue() {
        SkipExtraPickRequest req = new SkipExtraPickRequest("myToken123");
        assertEquals("myToken123", req.token());
    }

    @Test
    void token_emptyString_shouldBeStored() {
        SkipExtraPickRequest req = new SkipExtraPickRequest("");
        assertEquals("", req.token());
    }

    // Serialization: the test serializes the object and deserializes it back
    // simulating what happens on socket
    @Test
    void serialization_shouldPreserveAllFields() throws IOException, ClassNotFoundException {
        SkipExtraPickRequest original = new SkipExtraPickRequest("tok999");

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        new ObjectOutputStream(bos).writeObject(original);

        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
        SkipExtraPickRequest restored = (SkipExtraPickRequest) ois.readObject();

        assertEquals(original.token(), restored.token());
        assertEquals(original.getType(), restored.getType());
    }
}