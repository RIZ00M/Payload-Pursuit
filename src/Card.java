public class Card {
    private String rank;
    private String suit;

    public Card(String rank, String suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public String getRank() { return rank; }

    public String getSuit() { return suit; }

    // [Level 1] Card value rules: 2-10 face value, J/Q/K = 10, Ace = 11
    public int getValue() {
        // If it's an ace return value 11. The logic behind 1 or 11 will be calculated in Scoring.Java
        if (rank.equals("A")) {
            return 11;
        }

        // If it's a Jack/Queen/King return value 10
        if (rank.equals ("J") || rank.equals("Q") || rank.equals("K")) {
            return 10;
        }

        // Else return the number cards as an Integer from a String.
        return Integer.parseInt(rank);
    }

    // [Level 3] Supports Ace optimisation
    // For our 1 or 11 rule, I use this to easily identify an ace.
    public boolean isAce() {
        return rank.equals("A");
    }

    @Override
    public String toString() { return rank + suit; }
}
