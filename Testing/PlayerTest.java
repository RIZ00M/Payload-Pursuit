public class PlayerTest {
    public static void main(String[] args) {
        Player player = new Player("Joe44", false);
        System.out.println("getName: " + player.getName().equals("Joe44"));
        System.out.println("isBot: " + (!player.isBot() && new Player("BotPlayer1", true).isBot()));
        player.addMatch("Sam89", 1, 23);
        System.out.println("addMatch matches: " + (player.getTotalMatches() == 1));
        System.out.println("addMatch score: " + (player.getTotalScore() == 1));
        player.addWin();
        System.out.println("addWin: " + (player.getTotalWins() == 1));
        System.out.println("getWinPercentage: " + (player.getWinPercentage() == 100));
        player.displayHistory();
    }
}
