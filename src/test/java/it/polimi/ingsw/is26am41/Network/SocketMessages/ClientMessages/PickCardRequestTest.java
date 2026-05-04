package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class PickCardRequestTest {

    // getType() — this message must always identify itself as PICK_CARD_REQUEST
    @Test
    void getType_shouldAlwaysReturnPickCardRequest() {
        PickCardRequest req = new PickCardRequest("tok", 1);
        assertEquals(MessageType.PICK_CARD_REQUEST, req.getType());
    }

    // cardId()
    // Test a normal positive id and zero
    @Test
    void cardId_positiveValue_shouldBeStored() {
        PickCardRequest req = new PickCardRequest("tok", 42);
        assertEquals(42, req.cardId());
    }

    @Test
    void cardId_zero_shouldBeStored() {
        PickCardRequest req = new PickCardRequest("tok", 0);
        assertEquals(0, req.cardId());
    }

    // token()
    // Verify that the exact string passed in is the one returned.
    // Also test an empty string
    @Test
    void token_shouldStoreExactValue() {
        PickCardRequest req = new PickCardRequest("myToken123", 1);
        assertEquals("myToken123", req.token());
    }

    @Test
    void token_emptyString_shouldBeStored() {
        PickCardRequest req = new PickCardRequest("", 1);
        assertEquals("", req.token());
    }

    // Serialization: the test serializes the object and deserializes it back
    // simulating what happens on socket
    @Test
    void serialization_shouldPreserveAllFields() throws IOException, ClassNotFoundException {
        PickCardRequest original = new PickCardRequest("tok999", 7);

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        new ObjectOutputStream(bos).writeObject(original);

        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
        PickCardRequest restored = (PickCardRequest) ois.readObject();

        assertEquals(original.token(), restored.token());
        assertEquals(original.cardId(), restored.cardId());
        assertEquals(original.getType(), restored.getType());
    }
}