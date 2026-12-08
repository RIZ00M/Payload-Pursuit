public class PlayerHistory {
    private Leaderboard leaderboard;

    public PlayerHistory(Leaderboard leaderboard) {
        this.leaderboard = leaderboard;
    }

    // [Level 4] Search Player History
    public void searchPlayer(String name) {
        Player player = leaderboard.findPlayer(name);
        if (player == null) {
            System.out.println("Player not found.");
        } else {
            player.displayHistory();
        }
    }

    // [Level 5] Head-to-head stats: matches, wins, win percentage
    public void comparePlayers(String name1, String name2) {
        Player player1 = leaderboard.findPlayer(name1);
        Player player2 = leaderboard.findPlayer(name2);
        if (player1 == null || player2 == null) {
            System.out.println("One or both players were not found.");
            return;
        }

        if (player1 == player2) {
            System.out.println("Please enter two different players.");
            return;
        }

        System.out.println("\n====== PLAYER COMPARISON =======");
        System.out.println(player1.getName() + " vs " + player2.getName());
        System.out.println("Matches: " + player1.getTotalMatches() + " vs " + player2.getTotalMatches());
        System.out.println("Wins: " + player1.getTotalWins() + " vs " + player2.getTotalWins());

        System.out.printf(
                "Win percentage: %.2f%% vs %.2f%%%n",
                player1.getWinPercentage(),
                player2.getWinPercentage()
        );

        if (player1.getTotalWins() > player2.getTotalWins()) {
            System.out.println(player1.getName() + " has more wins.");
        } else if (player2.getTotalWins() > player1.getTotalWins()) {
            System.out.println(player2.getName() + " has more wins.");
        } else {
            System.out.println("Both players have equal wins.");
        }
    }

    // [Level 5] Filter players with X or more wins
    // Display players with at least a specified
    // number of match wins.
    public void playersAboveWins(int minimumWins) {
        boolean found = false;

        System.out.println("\nPlayers with at least " + minimumWins + (minimumWins == 1 ? " win:" : " wins:"));

        // Sorted so the players with the most wins are listed first.
        Player[] sorted = leaderboard.getSortedPlayers();

        for (int i = 0; i < sorted.length; i++) {
            Player player = sorted[i];
            if (player.getTotalWins() >= minimumWins) {
                System.out.println(player.getName() + " - " + player.getTotalWins()
                        + (player.getTotalWins() == 1 ? " win" : " wins"));
                found = true;
            }
        }

        if (!found) {
            System.out.println("No players meet this requirement.");
        }
    }
}
