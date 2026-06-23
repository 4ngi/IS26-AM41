package it.polimi.ingsw.is26am41.View.GUI.helpers;

public final class NicknameValidator {
    /**
     * Prevents instantiation of this utility class.
     */
    private NicknameValidator() {}

    /**
     * Validates a nickname according to the allowed format and length constraints.
     *
     * @param nickname nickname to validate
     * @return an error message if the nickname is invalid; otherwise {@code null}
     */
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