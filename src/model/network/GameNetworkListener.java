package model.network;

public interface GameNetworkListener {
    void onMessageReceived(String message);

    void onGameStarted(char letter, String categories);

    void onGameFinished(String results);

    // New methods for Lobby
    default void onPlayerListUpdate(java.util.List<String> players) {
    }

    default void onGameJoined(String pseudo) {
    }

    default void onScoreUpdate(String pseudo, String score) {
    }
}
