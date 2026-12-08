import java.util.Random;
import java.util.Scanner;

public class Simulation {

    private Leaderboard leaderboard;
    private Scanner input;
    private Game game;
    private Random random;

    public Simulation(Leaderboard leaderboard, Scanner input) {
        this.leaderboard = leaderboard;
        this.input = input;
        game = new Game(input);
        random = new Random();
    }

    // [Level 6] Simulate the number of matches the user chooses
    public void runSimulation(int numberOfMatches) {

        if (numberOfMatches <= 0) {
            System.out.println("Enter a positive number.");
            return;
        }

        System.out.println("\nStarting simulation...");
        for (int i = 1; i <= numberOfMatches; i++) {
            System.out.println("\nSIMULATION MATCH " + i);

            // [Level 6] Bots named BotPlayer1 to BotPlayer10
            // Chose to bound the bot count and add 1 so its between 1 and 10
            int bot1Number = random.nextInt(RuleConfig.BOT_NAME_COUNT) + 1;
            int bot2Number = random.nextInt(RuleConfig.BOT_NAME_COUNT) + 1;

            // Make sure the bots have different names.
            while (bot1Number == bot2Number) {
                bot2Number = random.nextInt(RuleConfig.BOT_NAME_COUNT) + 1;
            }

            String name1 = RuleConfig.BOT_NAME_PREFIX + bot1Number;
            String name2 = RuleConfig.BOT_NAME_PREFIX + bot2Number;

            Player bot1 = leaderboard.getOrCreatePlayer(name1, true);
            Player bot2 = leaderboard.getOrCreatePlayer(name2, true);

            game.playMatch(bot1, bot2);
        }

        System.out.println("\nSimulation completed!");
        System.out.println("Matches simulated: " + numberOfMatches);
    }
}
