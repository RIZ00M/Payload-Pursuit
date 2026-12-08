import java.util.Random;

public class Deck {
    // A standard 52 card deck, restocked and shuffled at the start of each round.

    private Card[] cards;
    private int nextCard;

    // [Level 1] Standard 52-card deck (a new one per round is created in Game.playMatch)
    public Deck() {
        cards = new Card[RuleConfig.DECK_SIZE];

        // Card class handles the logic to A/J/Q/K cards storing them as numeric values.
        String[] suits = {"S", "H", "D", "C"};
        String[] ranks = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};

        // Create an index to store the object from 0 - 51 (52 cards)
        int index = 0;

        // For every suit, apply a rank at the given index.
        for (int i = 0; i < suits.length; i++) {
            for (int x = 0; x < ranks.length; x++) {
                // Create a card object with the rank and suit, the Card class handles the values.
                cards[index] = new Card(ranks[x], suits[i]);
                index++;
            }
        }
        shuffle();
    }
/// ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // [Level 1] Shuffle the deck
    public void shuffle() {
        Random random = new Random();
        // Start at the last array index (51), as array indexing starts at 0.
        // Shuffle backwards as once a card is randomly placed in its final position, it does not need moved again,
        // leaving fewer cards to shuffle each time making it more efficient way to write this code.
        for (int i = cards.length - 1; i > 0; i--) {
            // Used AI Guidance to help find a solution for this problem, however wrote code myself
            int randomNumber = random.nextInt(i + 1);
            Card temporary = cards[i];
            // Random card goes into the original card's position.
            cards[i] = cards[randomNumber];
            // Original card goes into the random card's position.
            cards[randomNumber] = temporary;
        }
        // Reset the next card position so the shuffled deck can be drawn from the start
        nextCard = 0;
    }
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    // [Level 1] Draw cards from the deck
    public Card drawCard() {
        // First check if all cards have been drawn from the deck, else return null
        if (nextCard >= cards.length) {
            return null;
        }

        // From our shuffled cards, we can easily just go from 0-51 as they're already random.
        Card drawnCard = cards[nextCard];

        nextCard++;

        return drawnCard;
    }

    public int getCardsLeft() {
        return cards.length - nextCard;
    }
}
