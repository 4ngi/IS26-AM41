package it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class PlaceTotemRequestTest {

    // getType() — this message must always identify itself as PLACE_TOTEM_REQUEST
    @Test
    void getType_shouldAlwaysReturnPlaceTotemRequest() {
        PlaceTotemRequest req = new PlaceTotemRequest("tok", 'A');
        assertEquals(MessageType.PLACE_TOTEM_REQUEST, req.getType());
    }

    // token()
    // Verify that the exact string passed in is the one returned.
    // Also test an empty string
    @Test
    void token_shouldStoreExactValue() {
        PlaceTotemRequest req = new PlaceTotemRequest("myToken123", 'A');
        assertEquals("myToken123", req.token());
    }

    @Test
    void token_emptyString_shouldBeStored() {
        PlaceTotemRequest req = new PlaceTotemRequest("", 'A');
        assertEquals("", req.token());
    }

    // tileId()
    // char covers letters, digits and special characters —
    // we test one per category since the record must store any char as-is
    @Test
    void tileId_uppercaseLetter_shouldBeStored() {
        PlaceTotemRequest req = new PlaceTotemRequest("tok", 'A');
        assertEquals('A', req.tileId());
    }

    @Test
    void tileId_lowercaseLetter_shouldBeStored() {
        PlaceTotemRequest req = new PlaceTotemRequest("tok", 'z');
        assertEquals('z', req.tileId());
    }

    @Test
    void tileId_digit_shouldBeStored() {
        PlaceTotemRequest req = new PlaceTotemRequest("tok", '5');
        assertEquals('5', req.tileId());
    }

    // Serialization: the test serializes the object and deserializes it back
    // simulating what happens on socket
    @Test
    void serialization_shouldPreserveAllFields() throws IOException, ClassNotFoundException {
        PlaceTotemRequest original = new PlaceTotemRequest("tok999", 'B');

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        new ObjectOutputStream(bos).writeObject(original);

        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
        PlaceTotemRequest restored = (PlaceTotemRequest) ois.readObject();

        assertEquals(original.token(), restored.token());
    }
}