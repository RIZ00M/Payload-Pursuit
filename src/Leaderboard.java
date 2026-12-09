public class Leaderboard {
    // [Level 4] Runtime (in-memory) persistence of players
    // I use a linked list instead of standard array to support a dynamic sized leaderboard
    private PlayerBag players;

    public Leaderboard() {
        players = new PlayerBag();
    }

    // Uses a linear search to find players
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

    // Ranking order: most wins, then highest win percentage, then name A-Z.
    // Static as it only uses its parameters, so the static merge sort below can call it.
    private static boolean isRankedHigher(Player a, Player b) {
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

        // Merge sort: O(n log n) and stable.
        mergeSort(sorted);

        return sorted;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // [Level 5] Merge sort (divide and conquer): divide the array into two halves,
    // sort each half, then merge the two sorted halves.

    // Week 8 merge sorting algorithms labs
    private static void mergeSort(Player[] arr) {
        Player[] temp = new Player[arr.length];
        mergeSort(arr, temp, 0, arr.length - 1);
    }

    // Recursive merge sort of arr between positions first and last.
    private static void mergeSort(Player[] arr, Player[] temp, int first, int last) {
        if (first < last) {
            // Approximate midpoint between first and last
            int mid = (first + last) / 2;

            mergeSort(arr, temp, first, mid);
            mergeSort(arr, temp, mid + 1, last);
            merge(arr, temp, first, mid, last);
        }
    }

    // Merge the sorted arra using a temporary array.
    private static void merge(Player[] arr, Player[] temp, int first, int mid, int last) {
        // Pointers to the first element of each of the 3 arrays (2 source and temporary)
        int left = first;      // first source array
        int right = mid + 1;   // second source array
        int k = first;         // temporary array

        // While both source arrays have elements remaining to be processed
        while (left <= mid && right <= last) {
            if (!isRankedHigher(arr[right], arr[left])) {
                temp[k] = arr[left];
                left++;
            } else {
                temp[k] = arr[right];
                right++;
            }
            k++;
        }

        // Copy elements from the remaining source array into the temporary array
        while (left <= mid) {
            temp[k] = arr[left];
            left++;
            k++;
        }
        while (right <= last) {
            temp[k] = arr[right];
            right++;
            k++;
        }

        // Copy the sorted temporary array values back into arr
        for (int i = first; i <= last; i++) {
            arr[i] = temp[i];
        }
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////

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