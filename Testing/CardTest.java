public class CardTest {
    public static void main(String[] args) {
        System.out.println("number value: " + (new Card("7", "H").getValue() == 7));
        System.out.println("king value: " + (new Card("K", "H").getValue() == 10));
        System.out.println("ace value: " + (new Card("A", "H").getValue() == 11));
        System.out.println("isAce: " + (new Card("A", "H").isAce() && !new Card("5", "H").isAce()));
        System.out.println("getRank: " + new Card("9", "C").getRank().equals("9"));
        System.out.println("getSuit: " + new Card("9", "C").getSuit().equals("C"));
        System.out.println("toString: " + new Card("9", "C").toString().equals("9C"));
    }
}
