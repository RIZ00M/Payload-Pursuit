public class Leaderboard {
    // [Level 4] Runtime (in-memory) persistence of players
    // I use a linked list instead of standard array to support a dynamic sized leaderboard
    private PlayerBag players;

    public Leaderboard() {
        players = new PlayerBag();
    }

    public Player findPlayer(String name) {
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getName().equalsIgnoreCase(name)) {
                return players.get(i);
            }
        }
        return null;
    }

    // [Level 4] Returning players keep their history and wins
    public Player getOrCreatePlayer(String name, boolean bot) {
        Player existing = findPlayer(name);

        if (existing != null) {
            return existing;
        }

        Player newPlayer = new Player(name, bot);
        players.add(newPlayer);
        return newPlayer;
    }

    private boolean isRankedHigher(Player a, Player b) {
        if (a.getTotalWins() != b.getTotalWins()) {
            return a.getTotalWins() > b.getTotalWins();
        }

        if (a.getWinPercentage() != b.getWinPercentage()) {
            return a.getWinPercentage() > b.getWinPercentage();
        }

        return a.getName().compareToIgnoreCase(b.getName()) < 0;
    }

    // [Level 4] Order by most wins; [Level 5] sorting
    // Returns a copy of the players sorted by most wins first.
    public Player[] getSortedPlayers() {
        int playerCount = players.size();

        Player[] sorted = new Player[playerCount];

        for (int i = 0; i < playerCount; i++) {
            sorted[i] = players.get(i);
        }


///////////////////////////////////////////////////////////////////////////////////////////////////////////
        // Insertion sort, still temporary

        for (int i = 1; i < playerCount; i++) {
            Player current = sorted[i];
            int x = i - 1;

            while (x >= 0 && isRankedHigher(current, sorted[x])) {
                sorted[x + 1] = sorted[x];
                x--;
            }

            sorted[x + 1] = current;
        }
///////////////////////////////////////////////////////////////////////////////////////////////////////////
        return sorted;
    }

    // [Level 4] Leaderboard display
    public void displayLeaderboard() {
        int playerCount = players.size();

        if (playerCount == 0) {
            System.out.println("No players saved.");
            return;
        }

        Player[] sorted = getSortedPlayers();

        System.out.println("\n======== LEADERBOARD ========");

        System.out.printf(
                "%-18s %-10s %-12s %-12s%n",
                "Player", "Wins", "Matches", "Win %"
        );

        for (int i = 0; i < playerCount; i++) {
            System.out.printf(
                    "%-18s %-10d %-12d %.2f%%%n",
                    sorted[i].getName(),
                    sorted[i].getTotalWins(),
                    sorted[i].getTotalMatches(),
                    sorted[i].getWinPercentage()
            );
        }
        System.out.println("===============================");
    }

    public int getPlayerCount() {
        return players.size();
    }

    public Player getPlayer(int index) {
        return players.get(index);
    }
}
