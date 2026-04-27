package it.polimi.ingsw.is26am41.BoardFactory;

import com.google.gson.Gson;
import it.polimi.ingsw.is26am41.BoardFactory.DTO.GameDataDTO;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

public class GameDataLoader {

    private final String JSON_PATH;
    public GameDataLoader() {
        JSON_PATH = "/it/polimi/ingsw/is26am41/MesosCardsFinal.json";
    }

    public GameDataDTO load() {
        InputStream is = GameDataLoader.class.getResourceAsStream(JSON_PATH);
        if (is == null) {
            throw new IllegalStateException("Game data file not found: " + JSON_PATH);
        }
        try (Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, GameDataDTO.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse game data JSON", e);
        }
    }
}