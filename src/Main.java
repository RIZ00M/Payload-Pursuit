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
        System.out.println("Rounds: 5");
        System.out.println("Initial Target: 38");
        System.out.println("==============================");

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

            // Simple way to check if input is a number
            if (!input.hasNextInt()) {
                System.out.println("Please enter a number.");
                input.next();
                continue;
            }

            int choice = input.nextInt();
            input.nextLine();
            switch (choice) {

                case 1:
                    System.out.print("Enter first player name: ");
                    String name1 = input.nextLine().trim();
                    System.out.print("Enter second player name: ");

                    String name2 = input.nextLine().trim();

                    if (name1.isEmpty() || name2.isEmpty() || name1.equalsIgnoreCase(name2)) {
                        System.out.println("Player names must be different and cannot be empty");
                        break;
                    }

                    Player player1 = leaderboard.getOrCreatePlayer(name1);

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

                    if (opponentType == 2) {
                        int botNumber = (int) (Math.random() * 10) + 1;
                        name2 = "BotPlayer" + botNumber;
                    } else if (opponentType != 1) {
                        System.out.println("Invalid choice.");
                        break;
                    }

                    if (name1.equalsIgnoreCase(name2)) {
                        System.out.println("You cannot play against a player with the same username.");
                        break;
                    }

                    Player player2 = leaderboard.getOrCreatePlayer(name2);
                    if (player1 != null && player2 != null) {
                        game.playMatch(player1, player2, true);
                    }

                    break;

                case 2:

                    leaderboard.displayLeaderboard();

                    break;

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

                case 4:

                    System.out.print("Enter first player name: ");
                    String firstName = input.nextLine().trim();
                    System.out.print("Enter second player name: ");
                    String secondName = input.nextLine().trim();

                    history.comparePlayers(firstName, secondName);

                    break;

                case 5:

                    System.out.print("Enter the player name to search: ");
                    String searchName = input.nextLine().trim();
                    history.searchPlayer(searchName);
                    break;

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
}
