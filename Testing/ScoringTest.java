public class ScoringTest {
    public static void main(String[] args) {
        Card[] hand = {new Card("5", "S"), new Card("10", "S"), new Card("Q", "S"), new Card("3", "S"), new Card("A", "S")};
        System.out.println("getRawTotal: " + (Scoring.getRawTotal(hand, 5) == 39));
        System.out.println("undershoot score: " + (Scoring.getRoundScore(33, 38) == 5));
        System.out.println("overshoot score: " + (Scoring.getRoundScore(39, 38) == 3));
        System.out.println("perfect score: " + (Scoring.getRoundScore(38, 38) == -4));
        System.out.println("ace stays 11: " + (Scoring.getOptimisedTotal(hand, 5, 38) == 39));
        Card[] hand2 = {new Card("6", "S"), new Card("9", "S"), new Card("7", "S"), new Card("A", "S"), new Card("8", "S"), new Card("2", "S")};
        System.out.println("ace becomes 1: " + (Scoring.getOptimisedTotal(hand2, 6, 38) == 33));
        System.out.println("both under: " + (Scoring.getNextTarget(30, 33, 38) == 42));
        System.out.println("both over: " + (Scoring.getNextTarget(40, 45, 38) == 34));
        System.out.println("split: " + (Scoring.getNextTarget(30, 45, 38) == 38));
    }
}
