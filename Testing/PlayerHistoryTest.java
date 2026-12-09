public class PlayerHistoryTest {
    public static void main(String[] args) {
        Leaderboard leaderboard = new Leaderboard();
        leaderboard.getOrCreatePlayer("Jo44", false).addWin();
        leaderboard.getOrCreatePlayer("Sam89", false);
        PlayerHistory history = new PlayerHistory(leaderboard);
        history.searchPlayer("Jo44");
        history.comparePlayers("Jo44", "Sam89");
        history.playersAboveWins(1);
        System.out.println("all methods ran without crashing");
    }
}
