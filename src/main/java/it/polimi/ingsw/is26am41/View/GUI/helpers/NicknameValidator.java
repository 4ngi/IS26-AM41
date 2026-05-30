package it.polimi.ingsw.is26am41.View.GUI.helpers;

public final class NicknameValidator {
    private NicknameValidator() {}

    /** @return messaggio d'errore, o null se valido */
    public static String validate(String nickname) {
        if (nickname == null || nickname.isBlank())
            return "Nickname cannot be empty.";
        if (nickname.length() < 3 || nickname.length() > 20)
            return "Nickname must be between 3 and 20 characters.";
        if (!nickname.matches("[a-zA-Z0-9_]+"))
            return "Nickname can only contain letters, numbers and underscores.";
        return null;
    }
}