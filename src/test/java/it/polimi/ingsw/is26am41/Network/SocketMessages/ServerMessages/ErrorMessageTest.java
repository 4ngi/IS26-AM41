package it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages;

import it.polimi.ingsw.is26am41.Network.SocketMessages.MessageType;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class ErrorMessageTest {

    // getType() — this message must always identify itself as ERROR
    @Test
    void getType_shouldAlwaysReturnError() {
        ErrorMessage msg = new ErrorMessage("something went wrong");
        assertEquals(MessageType.ERROR, msg.getType());
    }

    // error()
    // Verify that the exact error string passed in is the one returned.
    @Test
    void error_shouldStoreExactValue() {
        ErrorMessage msg = new ErrorMessage("game not found");
        assertEquals("game not found", msg.error());
    }

    // Test an empty string: the record must store it as-is
    @Test
    void error_emptyString_shouldBeStored() {
        ErrorMessage msg = new ErrorMessage("");
        assertEquals("", msg.error());
    }

    // Test a long detailed error message with special characters, the record must not truncate or modify it
    @Test
    void error_longMessageWithSpecialChars_shouldBeStored() {
        String detailed = "Error 404: game #42 not found — player 'Mario' cannot join";
        ErrorMessage msg = new ErrorMessage(detailed);
        assertEquals(detailed, msg.error());
    }

    // Serialization: the test serializes the object and deserializes it back
    // simulating what happens on socket
    @Test
    void serialization_shouldPreserveAllFields() throws IOException, ClassNotFoundException {
        ErrorMessage original = new ErrorMessage("connection timeout");

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        new ObjectOutputStream(bos).writeObject(original);

        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
        ErrorMessage restored = (ErrorMessage) ois.readObject();

        assertEquals(original.error(), restored.error());
        assertEquals(original.getType(), restored.getType());
    }
}