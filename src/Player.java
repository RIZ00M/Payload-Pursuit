public class Player {
    private String name;
    private boolean bot;

    private int totalWins;
    private int totalMatches;
    private int totalScore;

    // [Level 4] Per-player match history
    // Linked list of finished matches, oldest first.
    private MatchResult firstMatch;
    private MatchResult lastMatch;

    public Player(String name, boolean bot) {
        this.name = name;
        this.bot = bot;

        totalWins = 0;
        totalMatches = 0;
        totalScore = 0;

        firstMatch = null;
        lastMatch = null;
    }

    public String getName() {
        return name;
    }

    public boolean isBot() {
        return bot;
    }

    public int getTotalWins() {
        return totalWins;
    }

    public int getTotalMatches() {
        return totalMatches;
    }

    public int getTotalScore() {return totalScore;} // unused

    // [Level 5] Win percentage
    public double getWinPercentage() {

        if (totalMatches == 0) {
            return 0;
        }

        return (double) totalWins / totalMatches * 100;
    }

    // [Level 4] Display player history
    public void displayHistory() {
        System.out.println("\nPlayer: " + name);
        System.out.println("Matches played: " + totalMatches);
        System.out.println("Total wins: " + totalWins);
        System.out.println("Total score: " + totalScore);
        System.out.printf("Win percentage: %.2f%%\n", getWinPercentage());

        if (totalMatches == 0) {
            return;
        }

        // Only show the most recent matches, bots can play a lot of them.
        int skip = totalMatches - RuleConfig.HISTORY_MATCHES_SHOWN;
        if (skip < 0) {
            skip = 0;
        }

        System.out.println("Recent matches (newest first):");

        // The list only links forwards, so copy the recent matches into an array first.
        MatchResult[] recent = new MatchResult[totalMatches - skip];

        MatchResult current = firstMatch;
        int position = 0;

        while (current != null) {
            if (position >= skip) {
                recent[position - skip] = current;
            }
            current = current.getNext();
            position++;
        }

        // Print the array backwards so the latest match comes first.
        for (int i = recent.length - 1; i >= 0; i--) {
            System.out.println("  vs " + recent[i].getOpponentName() + ": " + recent[i].getScore()
                    + " - " + recent[i].getOpponentScore() + " (" + recent[i].getResult() + ")");
        }
    }

    public void addWin() {
        totalWins++;
    }

    // [Level 4] Store each finished match
    public void addMatch(String opponentName, int score, int opponentScore) {
        totalMatches++;
        totalScore += score;

        MatchResult record = new MatchResult(opponentName, score, opponentScore);

        // Add to the end so the history stays in the order the matches were played.
        if (firstMatch == null) {
            firstMatch = record;
        } else {
            lastMatch.setNext(record);
        }
        lastMatch = record;
    }
}
