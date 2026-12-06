public interface PlayerInterface {
    // Getters For Player Information
    String getName();

    int getTotalWins();

    int getTotalMatches();

    int getTotalScore();

    double getWinPercentage();

    void displayHistory();

    // Setters / update methods
    void addWin();

    void addMatch(int score);
}