public class PlayerHistory implements PlayerHistoryInterface {
    private Leaderboard leaderboard;

    public PlayerHistory(Leaderboard leaderboard) {
        this.leaderboard = leaderboard;
    }

    // Search for an individual player.
    public void searchPlayer(String name) {
        Player player = leaderboard.findPlayer(name);
        if (player == null) {
            System.out.println("Player not found.");
        } else {
            player.displayHistory();
        }
    }

    // Compare two players.
    public void comparePlayers(String name1, String name2) {
        Player player1 = leaderboard.findPlayer(name1);
        Player player2 = leaderboard.findPlayer(name2);
        if (player1 == null || player2 == null) {
            System.out.println("One or both players were not found.");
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

    // Display players with more than a specified
    // number of match wins.

    public void playersAboveWins(int minimumWins) {
        boolean found = false;

        System.out.println("\nPlayers with more than " + minimumWins + " wins:");

        for (int i = 0;
             i < leaderboard.getPlayerCount(); i++) {
            Player player = leaderboard.getPlayer(i);
            if (player.getTotalWins() > minimumWins) {
                System.out.println(player.getName() + " - " + player.getTotalWins() + " wins");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No players meet this requirement.");
        }
    }
}
