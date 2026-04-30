package it.polimi.ingsw.is26am41.Network.SocketMessages;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ClientMessages.*;
import it.polimi.ingsw.is26am41.Network.SocketMessages.ServerMessages.*;

public class MessageSerializer {
    private static final Gson gson = new Gson();

    // Converts a Message object into a JSON string ready to be sent over the socket
    // Example: {"type":"PLACE_TOTEM_REQUEST","token":"abc","tileId":"A"}
    public static String serialize(Message msg) {
        JsonObject obj = gson.toJsonTree(msg).getAsJsonObject();
        obj.addProperty("type", msg.getType().name());
        return gson.toJson(obj);
    }

    //Converts a JSON string received from the socket back into a Message object
    public static Message deserialize(String json) {
        if (json == null || json.isBlank()) return null;

        MessageType type = MessageType.valueOf(
                JsonParser.parseString(json).getAsJsonObject().get("type").getAsString()
        );

        return switch (type) {
            case CREATE_GAME_REQUEST -> gson.fromJson(json, CreateGameRequest.class);
            case JOIN_GAME_REQUEST   -> gson.fromJson(json, JoinGameRequest.class);
            case PLACE_TOTEM_REQUEST -> gson.fromJson(json, PlaceTotemRequest.class);
            case PICK_CARD_REQUEST   -> gson.fromJson(json, PickCardRequest.class);
            case GAME_CREATED        -> gson.fromJson(json, GameCreatedMessage.class);
            case TOKEN               -> gson.fromJson(json, TokenMessage.class);
            case ERROR               -> gson.fromJson(json, ErrorMessage.class);
            case UPDATE              -> gson.fromJson(json, UpdateMessage.class);
        };
    }
}
