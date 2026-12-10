public class Matchmaking {
    private Leaderboard leaderboard;
    // Finds the opponent with the closest win percentage to the named player
    // Only players who have played within 10 matches of them are checked

    public Matchmaking(Leaderboard leaderboard) {
        this.leaderboard = leaderboard;
    }

    public void findOpponent(String name) {
        Player player = leaderboard.findPlayer(name);

        if (player == null) {
            System.out.println("Player not found.");
            return;
        }

        Player best = null;           // The best opponent found so far
        double bestDifference = 0;    // How far the best opponent's win % is from yours

        // Uses a linear search to check every player
        for (int i = 0; i < leaderboard.getPlayerCount(); i++) {
            Player other = leaderboard.getPlayer(i);

            // Skip yourself
            if (other == player) {
                continue;
            }

            // Skip bots
            if (other.isBot()) {
                continue;
            }

            int lowest = player.getTotalMatches() - RuleConfig.MATCHMAKING_MATCH_RANGE;
            int highest = player.getTotalMatches() + RuleConfig.MATCHMAKING_MATCH_RANGE;

            // Skip the other player if their matches are outside the matchmaking range
            if (other.getTotalMatches() < lowest || other.getTotalMatches() > highest) {
                continue;
            }

            // Take away the win percentages from whoever has higher
            double difference;
            if (player.getWinPercentage() > other.getWinPercentage()) {
                difference = player.getWinPercentage() - other.getWinPercentage();
            } else {
                difference = other.getWinPercentage() - player.getWinPercentage();
            }

            // keep opponent if its the best so far
            if (best == null || difference < bestDifference) {
                best = other;
                bestDifference = difference;
            }
        }

        // if none are found then not enough matches have been played
        if (best == null) {
            System.out.println("Not enough matches to find opponent");
            return;
        }

        System.out.println("\n========= MATCHMAKING ==========");
        System.out.printf(player.getName(), player.getTotalMatches(), player.getWinPercentage());
        System.out.println("Best opponent: " + best.getName());
        System.out.printf(best.getName(), best.getTotalMatches(), best.getWinPercentage());
        System.out.printf("Win percentage difference: %.2f%%%n", bestDifference);
    }
}