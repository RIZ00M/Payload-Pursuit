public class MatchMakingTest {
    public static void main(String[] args) {
        Leaderboard leaderboard = new Leaderboard();
        Matchmaking matchmaking = new Matchmaking(leaderboard);

        // Players are created with a set number of matches and wins
        addPlayer(leaderboard, "Jim", 15, 9);   // 60.00% win
        addPlayer(leaderboard, "Amy", 20, 10);  // 50.00% win, 5 matches from Jim
        addPlayer(leaderboard, "Sam", 12, 7);   // 58.33% win, 3 matches from Jim
        addPlayer(leaderboard, "Liv", 30, 18);  // 60.00% win, 15 matches from Jim

        System.out.println("TEST 1: Jim should be matched with Sam");
        matchmaking.findOpponent("Jim");

        // Tod has only 1 match, everyone else has 12 or more
        addPlayer(leaderboard, "Tod", 1, 0);

        System.out.println("\nTEST 2: Tod should have no opponent");
        matchmaking.findOpponent("Tod");
    }
    // Creates a player and gives them matches, the first few matches are wins
    private static void addPlayer(Leaderboard leaderboard, String name, int matches, int wins) {
        Player player = leaderboard.getOrCreatePlayer(name, false);

        for (int i = 0; i < matches; i++) {
            if (i < wins) {
                player.addMatch("Test", 1, 5);  // Lowest score wins
                player.addWin();
            } else {
                player.addMatch("Test", 5, 1);
            }
        }
    }
}