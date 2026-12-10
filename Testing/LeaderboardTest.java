public class LeaderboardTest {
    public static void main(String[] args) {
        Leaderboard leaderboard = new Leaderboard();
        Player joe = leaderboard.getOrCreatePlayer("Joe44", false);
        Player sam = leaderboard.getOrCreatePlayer("Sam89", false);
        System.out.println("getPlayerCount: " + (leaderboard.getPlayerCount() == 2));
        System.out.println("getOrCreatePlayer same player: " + (leaderboard.getOrCreatePlayer("Joe44", false) == joe));
        System.out.println("findPlayer: " + (leaderboard.findPlayer("joe44") == joe));
        System.out.println("findPlayer missing: " + (leaderboard.findPlayer("Nobody") == null));
        System.out.println("getPlayer: " + (leaderboard.getPlayer(0) != null));
        sam.addMatch("Joe44", 1, 2);
        sam.addWin();
        System.out.println("getSortedPlayers: " + (leaderboard.getSortedPlayers()[0] == sam));
        leaderboard.displayLeaderboard();
    }
}
