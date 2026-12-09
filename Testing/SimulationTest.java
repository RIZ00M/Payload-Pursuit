import java.util.Scanner;

public class SimulationTest {
    public static void main(String[] args) {
        Leaderboard leaderboard = new Leaderboard();
        new Simulation(leaderboard, new Scanner(System.in)).runSimulation(3);
        System.out.println("bots created: " + (leaderboard.getPlayerCount() >= 2));
        System.out.println("bot name: " + leaderboard.getPlayer(0).getName().startsWith("BotPlayer"));
    }
}
