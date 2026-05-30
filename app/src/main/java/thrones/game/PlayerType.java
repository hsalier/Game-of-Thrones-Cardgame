package thrones.game;

public enum PlayerType {
    HUMAN,
    RANDOM,
    LEGAL,
    SMART;

    public static PlayerType fromStringToPlayerType(String playerTypeStr) {
        if (playerTypeStr == null || playerTypeStr.trim().isEmpty()) {
            return null; // Invalid input
        }

        try {
            // Case-insensitive conversion
            return PlayerType.valueOf(playerTypeStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            // No matching enum constant
            return null;
        }
    }
}