import java.util.Random;

public class Deck {
    // 52 card deck, restocked and shuffled at the start of each round
    private Card[] cards;
    private int nextCard;

    // [Level 1] 52 card deck (a new one per round is created in Game.playMatch)
    public Deck() {
        cards = new Card[RuleConfig.DECK_SIZE];

        // Card class handles the logic to A/J/Q/K cards storing them as numeric values
        String[] suits = {"S", "H", "D", "C"};
        String[] ranks = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};

        // Create an index to store the object from 0 - 51 (52 cards)
        int index = 0;

        // The deck is created initially in order using i for suits and x for ranks
        for (int i = 0; i < suits.length; i++) {
            for (int x = 0; x < ranks.length; x++) {
                // Create a card object with the rank and suit, the Card class handles the values
                cards[index] = new Card(ranks[x], suits[i]);
                index++;
            }
        }
        shuffle();
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // [Level 1] Shuffle the deck
    public void shuffle() {
        Random random = new Random();
        // This uses Fisher Yates Shuffle to achieve full randomness when shuffling
        for (int i = 0; i < cards.length - 1; i++) {
            // Picks one random index from the unshuffled part of the deck
            // Because the range shrinks as cards are fixed every order is equally likely
            int randomNumber = i + random.nextInt(cards.length - i);
            Card temporary = cards[i];
            // Random card goes into position i, which is now final
            cards[i] = cards[randomNumber];
            // Original card goes into the random cards old position
            cards[randomNumber] = temporary;
        }
        // Reset next card to be drawn from the start
        nextCard = 0;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    // [Level 1] Draw cards from the deck
    public Card drawCard() {
        // Firstly ensure that if there are no cards left then the program returns nothing
        if (nextCard >= cards.length) {
            return null;
        }
        // Draws the next card at the index of nextCard
        Card drawnCard = cards[nextCard];
        nextCard++;

        return drawnCard;
    }

    // Gets the remaining cards by taking away nextCard which increments as cards are being drawn.
    public int getCardsLeft() {
        return cards.length - nextCard;
    }
}
