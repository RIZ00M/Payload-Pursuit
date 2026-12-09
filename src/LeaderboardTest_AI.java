import java.util.Random;
import java.util.Scanner;

// Tests Leaderboard.getSortedPlayers() (merge sort) using randomly generated players.
// Only java.util.Random is used, no Collections Framework classes.
public class LeaderboardTest_AI {

    // Set to a non-zero value to repeat an earlier run exactly. 0 = pick a new random seed.
    private static final long SEED = 0;

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        long seed = SEED;
        if (seed == 0) {
            seed = System.nanoTime();
        }
        Random random = new Random(seed);
        System.out.println("LEADERBOARD TEST (random seed: " + seed + ")");

        testEmptyLeaderboard();
        testSinglePlayer();
        testAllTiedPlayers();

        // Odd and even sizes, all over 100 players, each with random wins and matches
        int[] sizes = {101, 150, 200};
        for (int i = 0; i < sizes.length; i++) {
            testRandomLeaderboard(sizes[i], random);
        }

        Leaderboard hundredPlayers = testPrintLeaderboard(100, random);

        testTimeComplexity(random);

        System.out.println("\n======================");
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        System.out.println("======================");

        // Optional: explore the 100-player leaderboard by hand
        interactiveMenu(hundredPlayers);

        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------- Helpers ----------

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    // Builds a leaderboard of n players with random matches played, wins and bot flag.
    // Matches are capped at 20 so many players share the same wins, which exercises the tie-breakers.
    private static Leaderboard buildRandomLeaderboard(int n, Random random) {
        return buildRandomLeaderboard(n, random, 20);
    }

    // Each player gets its own random number of matches (0 to maxMatches) and its own
    // random number of wins (0 to that player's matches), so every player's stats differ.
    private static Leaderboard buildRandomLeaderboard(int n, Random random, int maxMatches) {
        Leaderboard leaderboard = new Leaderboard();

        for (int i = 1; i <= n; i++) {
            Player player = leaderboard.getOrCreatePlayer(String.format("Player%04d", i), random.nextBoolean());

            int matches = random.nextInt(maxMatches + 1);
            int wins = random.nextInt(matches + 1);

            for (int m = 0; m < matches; m++) {
                player.addMatch("Opponent", random.nextInt(40), random.nextInt(40));
            }
            for (int w = 0; w < wins; w++) {
                player.addWin();
            }
        }
        return leaderboard;
    }

    // Same ranking rule as Leaderboard: most wins, then win percentage, then name A-Z.
    // Returns true if a should appear before b.
    private static boolean shouldComeBefore(Player a, Player b) {
        if (a.getTotalWins() != b.getTotalWins()) {
            return a.getTotalWins() > b.getTotalWins();
        }
        if (a.getWinPercentage() != b.getWinPercentage()) {
            return a.getWinPercentage() > b.getWinPercentage();
        }
        return a.getName().compareToIgnoreCase(b.getName()) < 0;
    }

    private static boolean isSorted(Player[] sorted) {
        for (int i = 0; i < sorted.length - 1; i++) {
            if (!shouldComeBefore(sorted[i], sorted[i + 1])) {
                return false;
            }
        }
        return true;
    }

    // Every player in the leaderboard must appear in the sorted array exactly once.
    private static boolean containsEveryPlayerOnce(Leaderboard leaderboard, Player[] sorted) {
        for (int i = 0; i < leaderboard.getPlayerCount(); i++) {
            Player original = leaderboard.getPlayer(i);
            int found = 0;

            for (int j = 0; j < sorted.length; j++) {
                if (sorted[j] == original) {
                    found++;
                }
            }
            if (found != 1) {
                return false;
            }
        }
        return true;
    }

    // ---------- Edge cases ----------

    private static void testEmptyLeaderboard() {
        System.out.println("\n--- Empty leaderboard ---");
        Leaderboard leaderboard = new Leaderboard();
        Player[] sorted = leaderboard.getSortedPlayers();
        check("Empty leaderboard returns an empty array", sorted.length == 0);
    }

    private static void testSinglePlayer() {
        System.out.println("\n--- Single player ---");
        Leaderboard leaderboard = new Leaderboard();
        Player only = leaderboard.getOrCreatePlayer("Solo", false);
        Player[] sorted = leaderboard.getSortedPlayers();

        check("Single player array has length 1", sorted.length == 1);
        check("Single player is returned unchanged", sorted[0] == only);
    }

    // 120 players with identical stats must come out in name order (A-Z).
    // Names are added in reverse so the sort has real work to do.
    private static void testAllTiedPlayers() {
        System.out.println("\n--- 120 players tied on wins and win % ---");
        Leaderboard leaderboard = new Leaderboard();

        for (int i = 120; i >= 1; i--) {
            leaderboard.getOrCreatePlayer(String.format("Tied%03d", i), false);
        }

        Player[] sorted = leaderboard.getSortedPlayers();
        boolean alphabetical = sorted.length == 120;

        for (int i = 0; i < sorted.length && alphabetical; i++) {
            if (!sorted[i].getName().equals(String.format("Tied%03d", i + 1))) {
                alphabetical = false;
            }
        }
        check("Fully tied players are ordered by name A-Z", alphabetical);
    }

    // ---------- Random data ----------

    private static void testRandomLeaderboard(int n, Random random) {
        System.out.println("\n--- " + n + " random players ---");
        Leaderboard leaderboard = buildRandomLeaderboard(n, random);
        Player[] sorted = leaderboard.getSortedPlayers();

        check(n + " players: leaderboard holds " + n, leaderboard.getPlayerCount() == n);
        check(n + " players: sorted array has " + n, sorted.length == n);
        check(n + " players: sorted by wins, then win %, then name", isSorted(sorted));
        check(n + " players: every player appears exactly once", containsEveryPlayerOnce(leaderboard, sorted));

        if (n == 150) {
            System.out.println("Top 5 of this random run:");
            for (int i = 0; i < 5; i++) {
                System.out.printf("  %d. %-12s wins %-3d matches %-3d win %% %.2f%n",
                        i + 1, sorted[i].getName(), sorted[i].getTotalWins(),
                        sorted[i].getTotalMatches(), sorted[i].getWinPercentage());
            }
        }
    }

    // ---------- Display ----------

    // Builds n random players and prints the full leaderboard using the real displayLeaderboard()
    private static Leaderboard testPrintLeaderboard(int n, Random random) {
        System.out.println("\n--- Full leaderboard of " + n + " random players (each with their own random stats) ---");
        Leaderboard leaderboard = buildRandomLeaderboard(n, random, 50);

        leaderboard.displayLeaderboard();

        check("Printed leaderboard holds " + n + " players", leaderboard.getPlayerCount() == n);
        check("Printed leaderboard is correctly ordered", isSorted(leaderboard.getSortedPlayers()));

        return leaderboard;
    }

    // ---------- Interactive menu ----------

    // Lets you try the real PlayerHistory features on the 100 random players.
    // Player names are Player0001 to Player0100.
    private static void interactiveMenu(Leaderboard leaderboard) {
        Scanner input = new Scanner(System.in);
        PlayerHistory history = new PlayerHistory(leaderboard);

        System.out.print("\nOpen the interactive menu for the 100-player leaderboard? (y/n): ");
        if (!input.hasNextLine() || !input.nextLine().trim().equalsIgnoreCase("y")) {
            return;
        }

        while (true) {
            System.out.println("\n===== TEST MENU (players are Player0001 - Player0100) =====");
            System.out.println("1. View leaderboard");
            System.out.println("2. Search player history");
            System.out.println("3. Compare two players");
            System.out.println("4. List players with at least X wins");
            System.out.println("5. Exit menu");
            System.out.print("Choose: ");

            if (!input.hasNextLine()) {
                return;
            }
            String choice = input.nextLine().trim();

            if (choice.equals("1")) {
                leaderboard.displayLeaderboard();

            } else if (choice.equals("2")) {
                System.out.print("Player name: ");
                history.searchPlayer(input.nextLine().trim());

            } else if (choice.equals("3")) {
                System.out.print("First player name: ");
                String name1 = input.nextLine().trim();
                System.out.print("Second player name: ");
                String name2 = input.nextLine().trim();
                history.comparePlayers(name1, name2);

            } else if (choice.equals("4")) {
                System.out.print("Minimum wins: ");
                try {
                    int minimumWins = Integer.parseInt(input.nextLine().trim());
                    history.playersAboveWins(minimumWins);
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a whole number.");
                }

            } else if (choice.equals("5")) {
                return;

            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    // ---------- Time complexity ----------

    // Times getSortedPlayers() as the number of players doubles.
    // Ratio = this time / previous time. Doubling n gives about 2x for O(n log n)
    // and about 4x for O(n^2).
    // Note: getSortedPlayers() first copies the linked list into an array using get(i),
    // which is O(n^2) on its own, so the ratio can drift towards 4 even though
    // the merge sort itself is O(n log n).
    private static void testTimeComplexity(Random random) {
        System.out.println("\n--- Time complexity of getSortedPlayers() ---");

        int[] sizes = {100, 200, 400, 800, 1600};
        int warmUps = 20;
        int repeats = 100;
        double previous = 0;

        System.out.printf("%-10s %-16s %-8s%n", "Players", "Avg time (us)", "Ratio");

        for (int s = 0; s < sizes.length; s++) {
            Leaderboard leaderboard = buildRandomLeaderboard(sizes[s], random);

            // Warm-up runs so the JVM has compiled the code before timing starts
            for (int i = 0; i < warmUps; i++) {
                leaderboard.getSortedPlayers();
            }

            long start = System.nanoTime();
            for (int i = 0; i < repeats; i++) {
                leaderboard.getSortedPlayers();
            }
            long elapsed = System.nanoTime() - start;

            double averageMicroseconds = elapsed / (double) repeats / 1000.0;

            if (previous == 0) {
                System.out.printf("%-10d %-16.1f %-8s%n", sizes[s], averageMicroseconds, "-");
            } else {
                System.out.printf("%-10d %-16.1f %-8.2f%n", sizes[s], averageMicroseconds, averageMicroseconds / previous);
            }
            previous = averageMicroseconds;
        }

        System.out.println("Ratio near 2 = O(n log n), near 4 = O(n^2).");
        check("Timing run completed for all sizes", true);
    }
}