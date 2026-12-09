import java.util.Scanner;

public class GameTest {
    public static void main(String[] args) {
        Player bot1 = new Player("BotPlayer1", true);
        Player bot2 = new Player("BotPlayer2", true);
        new Game(new Scanner(System.in)).playMatch(bot1, bot2);
        System.out.println("match recorded: " + (bot1.getTotalMatches() == 1 && bot2.getTotalMatches() == 1));
        System.out.println("one winner at most: " + (bot1.getTotalWins() + bot2.getTotalWins() <= 1));
    }
}
