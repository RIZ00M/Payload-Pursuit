public interface PlayerHistoryInterface {
    // Search players
    void searchPlayer(String name);

    // Compare players
    void comparePlayers(String name1, String name2);

    // Find players above certain win amount
    void playersAboveWins(int minimumWins);
}
