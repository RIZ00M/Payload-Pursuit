public class Leaderboard {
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

    public Player getOrCreatePlayer(String name, boolean bot) {
        Player existing = findPlayer(name);

        if (existing != null) {
            return existing;
        }

        // Else create a new player for the history
        Player newPlayer = new Player(name, bot);
        players.add(newPlayer);
        return newPlayer;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////

    // Ranking order: most wins, then highest win percentage, then name A-Z
    private static boolean isRankedHigher(Player a, Player b) {
        if (a.getTotalWins() != b.getTotalWins()) {
            return a.getTotalWins() > b.getTotalWins();
        }

        if (a.getWinPercentage() != b.getWinPercentage()) {
            return a.getWinPercentage() > b.getWinPercentage();
        }

        // compares the acii values to see which is first alphabetically
        return a.getName().compareToIgnoreCase(b.getName()) < 0;
    }

    // Returns a copy of the players sorted by most wins first
    public Player[] getSortedPlayers() {
        int playerCount = players.size();

        Player[] playersList = new Player[playerCount];

        // Gets players from the PlayerBag
        for (int i = 0; i < playerCount; i++) {
            playersList[i] = players.get(i);
        }

        // Uses the mergesort
        mergeSort(playersList);

        return playersList;
    }

    // sort each half, then merge the two sorted halves

    // Week 8 merge sorting algorithms labs
    private static void mergeSort(Player[] arr) {
        Player[] temp = new Player[arr.length];

        // Array of players being sorted, temporary array, starting and end position
        mergeSort(arr, temp, 0, arr.length - 1);
    }

    // Recursive merge sort of arr between positions first and last.
    private static void mergeSort(Player[] arr, Player[] temp, int first, int last) {
        if (first < last) { // stop when the range has one or no elements remaining
            // Approximate midpoint between first and last
            int mid = (first + last) / 2;

            mergeSort(arr, temp, first, mid); // left half
            mergeSort(arr, temp, mid + 1, last); // right half
            merge(arr, temp, first, mid, last); // combines the two
        }
    }

    // Merge the sorted arra using a temporary array.
    private static void merge(Player[] arr, Player[] temp, int first, int mid, int last) {
        int left = first;      // current position in the left half
        int right = mid + 1;   // current position in the right half
        int k = first;         // next free slot in temp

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

    public void displayLeaderboard() {
        int playerCount = players.size();

        if (playerCount == 0) {
            System.out.println("No players saved.");
            return;
        }

        Player[] sorted = getSortedPlayers();

        System.out.println("\n======== LEADERBOARD ========");

        System.out.printf(
                // Print columns
                "%-18s %-10s %-12s %-12s%n",
                "Player", "Wins", "Matches", "Win %"
        );

        for (int i = 0; i < playerCount; i++) {
            System.out.printf(
                    // Print columns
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