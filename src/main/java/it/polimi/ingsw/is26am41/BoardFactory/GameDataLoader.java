package it.polimi.ingsw.is26am41.BoardFactory;

import com.google.gson.Gson;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.GameDataDTO;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/**
 * Loads the game configuration data from the JSON resource file.
 */
public class GameDataLoader {

    private static final String GAME_DATA_PATH =
            "/it/polimi/ingsw/is26am41/MesosCardsFinal.json";

    /**
     * Loads and deserializes the game data stored in the JSON resource.
     *
     * @return the deserialized game data
     * @throws IllegalStateException if the resource cannot be found or parsed
     */
    public GameDataDTO load() {
        InputStream inputStream = GameDataLoader.class.getResourceAsStream(GAME_DATA_PATH);

        if (inputStream == null) {
            throw new IllegalStateException(
                    "Game data file not found: " + GAME_DATA_PATH
            );
        }

        try (Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, GameDataDTO.class);
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to parse game data JSON", exception);
        }
    }
}