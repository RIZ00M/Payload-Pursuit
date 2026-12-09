public class DeckTest {
    public static void main(String[] args) {
        Deck deck = new Deck();
        System.out.println("starts with 52: " + (deck.getCardsLeft() == 52));
        System.out.println("drawCard returns a card: " + (deck.drawCard() != null));
        System.out.println("drawCard removes one: " + (deck.getCardsLeft() == 51));
        deck.shuffle();
        System.out.println("shuffle restocks: " + (deck.getCardsLeft() == 52));
        for (int i = 0; i < 52; i++) {
            deck.drawCard();
        }
        System.out.println("empty deck gives null: " + (deck.drawCard() == null));
    }
}
