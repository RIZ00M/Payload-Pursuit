public class MatchResultTest {
    public static void main(String[] args) {
        MatchResult m = new MatchResult("Sam89", 1, 23);
        System.out.println("getOpponentName: " + m.getOpponentName().equals("Sam89"));
        System.out.println("getScore: " + (m.getScore() == 1));
        System.out.println("getOpponentScore: " + (m.getOpponentScore() == 23));
        System.out.println("win: " + m.getResult().equals("Win"));
        System.out.println("loss: " + new MatchResult("x", 23, 1).getResult().equals("Loss"));
        System.out.println("draw: " + new MatchResult("x", 5, 5).getResult().equals("Draw"));
        MatchResult next = new MatchResult("Kai", 2, 3);
        m.setNext(next);
        System.out.println("setNext/getNext: " + (m.getNext() == next));
    }
}
