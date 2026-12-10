public class ScoringTest {
    public static void main(String[] args) {
        Card[] hand = {new Card("5", "S"), new Card("10", "S"), new Card("Q", "S"), new Card("3", "S"), new Card("A", "S")};
        System.out.println("getRawTotal: " + (Scoring.getRawTotal(hand, 5) == 39));
        System.out.println("undershoot score: " + (Scoring.getRoundScore(33, 38) == 5));
        System.out.println("overshoot score: " + (Scoring.getRoundScore(39, 38) == 3));
        System.out.println("perfect score: " + (Scoring.getRoundScore(38, 38) == -4));

        // Before Ace applied: 5 + 10 + 10 + 3 + 11 = 39, which is 1 over the target of 38, scoring 3 overshoot
        // Reducing the Ace gives 29, which is 9 under and scores 9, so the Ace stays at 11
        System.out.println("ace stays 11: " + (Scoring.getOptimisedTotal(hand, 5, 38) == 39));

        Card[] hand2 = {new Card("6", "S"), new Card("9", "S"), new Card("7", "S"), new Card("A", "S"), new Card("8", "S"), new Card("2", "S")};

        // Before Ace applied: 6 + 9 + 7 + 11 + 8 + 2 = 43, which is 5 over the target of 38 so the score is 15
        // Reducing the Ace gives 33, which is 5 under and scores 5, so the Ace becomes 1
        System.out.println("ace becomes 1: " + (Scoring.getOptimisedTotal(hand2, 6, 38) == 33));

        System.out.println("both under: " + (Scoring.getNextTarget(30, 33, 38) == 42));
        System.out.println("both over: " + (Scoring.getNextTarget(40, 45, 38) == 34));
        System.out.println("split: " + (Scoring.getNextTarget(30, 45, 38) == 38));
    }
}
