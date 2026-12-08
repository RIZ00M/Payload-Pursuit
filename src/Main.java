import java.util.Scanner;
public class Main {
    /*
     * PAYLOAD PURSUIT, Variant A, COM498 Algorithms and Data Structures
     */

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        Leaderboard leaderboard = new Leaderboard();

        Game game = new Game(input);

        Simulation simulation = new Simulation(leaderboard, input);

        PlayerHistory history = new PlayerHistory(leaderboard);

        boolean running = true;

        System.out.println("==============================");
        System.out.println("       PAYLOAD PURSUIT");
        System.out.println("==============================");
        System.out.println("Rounds: " + RuleConfig.ROUNDS);
        System.out.println("Initial Target: " + RuleConfig.INITIAL_TARGET);
        System.out.println("==============================");

        // [Level 4] Game menu ([Level 5] adds options 4 and 6, [Level 6] adds option 3)
        while (running) {

            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Play Match");
            System.out.println("2. View Leaderboard");
            System.out.println("3. Run a Simulation");
            System.out.println("4. Compare Two Players");
            System.out.println("5. Search Player History");
            System.out.println("6. List Players with > X Match Wins");
            System.out.println("7. Exit");
            System.out.println("==============================");

            System.out.print("Enter your choice: ");

            if (!input.hasNextInt()) {
                System.out.println("Please enter a number.");
                input.next();
                continue;
            }

            int choice = input.nextInt();
            input.nextLine();
            switch (choice) {

                // [Level 4] Play Match
                case 1:
                    System.out.print("Enter first player name: ");
                    String name1 = input.nextLine().trim();

                    if (name1.isEmpty() || isBotName(name1)) {
                        System.out.println("Player names cannot be empty or start with " + RuleConfig.BOT_NAME_PREFIX);
                        break;
                    }

                    System.out.println("\nOpponent type:");
                    System.out.println("1. Human player");
                    System.out.println("2. Bot player");

                    System.out.print("Choose: ");

                    int opponentType;

                    if (input.hasNextInt()) {
                        opponentType = input.nextInt();
                        input.nextLine();
                    } else {
                        input.nextLine();
                        System.out.println("Invalid choice.");
                        break;
                    }

                    String name2;
                    boolean opponentIsBot = false;

                    // [Level 6] Real player vs simulated player
                    if (opponentType == 2) {
                        int botNumber = (int) (Math.random() * RuleConfig.BOT_NAME_COUNT) + 1;
                        name2 = RuleConfig.BOT_NAME_PREFIX + botNumber;
                        opponentIsBot = true;
                    } else if (opponentType == 1) {
                        name2 = "";
                        boolean validName = false;

                        while (!validName) {
                            System.out.print("Enter second player name: ");
                            name2 = input.nextLine().trim();

                            if (name2.isEmpty() || isBotName(name2)) {
                                System.out.println("Player names cannot be empty or start with " + RuleConfig.BOT_NAME_PREFIX);
                            } else if (name1.equalsIgnoreCase(name2)) {
                                System.out.println("Player names must be different");
                            } else {
                                validName = true;
                            }
                        }
                    } else {
                        System.out.println("Invalid choice.");
                        break;
                    }

                    // [Level 4] Existing names carry their history and wins forward
                    // Players are only created once everything has been checked.
                    Player player1 = leaderboard.getOrCreatePlayer(name1, false);
                    Player player2 = leaderboard.getOrCreatePlayer(name2, opponentIsBot);

                    game.playMatch(player1, player2);

                    break;

                // [Level 4] View Leaderboard
                case 2:

                    leaderboard.displayLeaderboard();

                    break;

                // [Level 6] Run a Simulation
                case 3:

                    System.out.print("How many simulation matches? ");

                    if (input.hasNextInt()) {

                        int matches = input.nextInt();

                        input.nextLine();

                        simulation.runSimulation(matches);

                    } else {
                        System.out.println("Invalid number.");
                        input.nextLine();
                    }

                    break;

                // [Level 5] Compare Two Players
                case 4:

                    System.out.print("Enter first player name: ");
                    String firstName = input.nextLine().trim();
                    System.out.print("Enter second player name: ");
                    String secondName = input.nextLine().trim();

                    history.comparePlayers(firstName, secondName);

                    break;

                // [Level 4] Search Player History
                case 5:

                    System.out.print("Enter the player name to search: ");
                    String searchName = input.nextLine().trim();
                    history.searchPlayer(searchName);
                    break;

                // [Level 5] List Players with > X Match Wins
                case 6:

                    System.out.print("Enter minimum number of wins: ");

                    if (input.hasNextInt()) {

                        int minimumWins = input.nextInt();
                        input.nextLine();
                        if (minimumWins >= 0) {
                            history.playersAboveWins(minimumWins);
                        } else {
                            System.out.println("Wins cannot be negative.");
                        }
                    } else {
                        System.out.println("Invalid number.");
                        input.nextLine();
                    }

                    break;

                case 7:

                    System.out.println("Exiting the program.");
                    running = false;
                    break;

                default:

                    System.out.println("Invalid choice. Please select 1-7.");
            }
        }

        input.close();
    }

    // Names starting with BotPlayer are reserved for bots.
    private static boolean isBotName(String name) {
        return name.toLowerCase().startsWith(RuleConfig.BOT_NAME_PREFIX.toLowerCase());
    }
}
