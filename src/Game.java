import java.util.Random;
import java.util.Scanner;

public class Game {
    private Scanner scanner;
    private Random random;

    public Game(Scanner scanner) {
        this.scanner = scanner;
        random = new Random();
    }

    public void playMatch(Player player1, Player player2) {

        int target = RuleConfig.INITIAL_TARGET;

        int score1 = 0;
        int score2 = 0;

        int firstPlayer = random.nextInt(2);

        System.out.println("\n========================");
        System.out.println("PAYLOAD PURSUIT GAME MATCH");
        System.out.println("=========================");

        System.out.println(player1.getName() + " agaisnt " + player2.getName());

        for (int round = 1; round <= RuleConfig.ROUNDS; round++) {
            System.out.println("\nROUND " + round);
            System.out.println("Current target: " + target);

            // Alternate starting player as it offsets firstPlayer by the round number and wraps to 0 or 1 with modulo
            int startingPlayer = (firstPlayer + round - 1) % 2;

            Deck deck = new Deck(); // creates a new deck that is shuffled

            // Work out who goes first and who goes second
            Player first = player1;
            Player second = player2;

            // Alternates who starts each round
            if (startingPlayer == 1) {
                first = player2;
                second = player1;
            }

            System.out.println(first.getName() + " goes first.");

            //////////////////////////////////////////////////////////////////////////////////////////////////////////

            // The values of the game are then given to playTurn
            int[] firstResult = playTurn(first, deck, 0, 0, target);

            System.out.println(second.getName() + " goes second.");
            int[] secondResult = playTurn(second, deck, 1, firstResult[0], target);

            // Match the results back to player 1 and player 2.
            int total1 = firstResult[1];
            int total2 = secondResult[1];

            int roundScore1 = firstResult[2];
            int roundScore2 = secondResult[2];

            // Results are stored in play order so back to player 1 / player 2 if player 2 went first
            if (startingPlayer == 1) {
                total1 = secondResult[1];
                total2 = firstResult[1];

                roundScore1 = secondResult[2];
                roundScore2 = firstResult[2];
            }

            score1 += roundScore1;
            score2 += roundScore2;

            System.out.println("\nROUND RESULTS");

            System.out.println(player1.getName() + ": " + roundScore1);
            System.out.println(player2.getName() + ": " + roundScore2);

            // The lowest round score wins the round.
            if (roundScore1 < roundScore2) {
                System.out.println("Round winner: " + player1.getName());
            } else if (roundScore2 < roundScore1) {
                System.out.println("Round winner: " + player2.getName());
            } else {
                System.out.println("Round draw");
            }

            System.out.println("Running totals: " + player1.getName() + ": " + score1 +
                    ", " + player2.getName() + ": " + score2);

            // Update target for next round.
            int newTarget = Scoring.getNextTarget(total1, total2, target);

            // Added
            if (newTarget > target) {
                System.out.println("Both players have undershot. Target has been increased.");
            } else if (newTarget < target) {
                System.out.println("Both players have overshot. Target has been decreased.");
            } else {
                System.out.println("Target remains unchanged.");
            }

            target = newTarget;
        }

        ///////////////////////////////////////////////////////////////////////////////////////////////

        System.out.println("\n======================");
        System.out.println("FINAL MATCH RESULTS");
        System.out.println("=======================");

        System.out.println(player1.getName() + " total score: " + score1);
        System.out.println(player2.getName() + " total score: " + score2);

        // Uses a linkedlist to store the current results of each player into a node
        player1.addMatch(player2.getName(), score1, score2);
        player2.addMatch(player1.getName(), score2, score1);

        if (score1 < score2) {
            System.out.println(player1.getName() + " Wins");
            player1.addWin();
        } else if (score2 < score1) {

            System.out.println(player2.getName() + " Wins");
            player2.addWin();
        } else {
            System.out.println("Both players draw");
        }
        System.out.println("======================");
    }

    // Plays one player's turn and returns {guess, total, round score}.
    private int[] playTurn(Player player, Deck deck, int playerPosition, int firstGuess, int target) {
        int guess = getGuess(player, deck, playerPosition, firstGuess);

        Card[] hand = drawCards(deck, guess);

        int total = Scoring.getOptimisedTotal(hand, guess, target);

        int roundScore = Scoring.getRoundScore(total, target);

        displayHand(player, hand, guess, total, roundScore);

        return new int[] {guess, total, roundScore};
    }

    private int getGuess(Player player, Deck deck, int playerPosition, int firstGuess) {
        int guess;

        // Cap each guess at half the deck (26) so both players always have enough cards
        int maxGuess = RuleConfig.DECK_SIZE / 2;

        // Bots guess automatically but actual players are asked.
        if (player.isBot()) {
            if (playerPosition == 0) {
                guess = random.nextInt(RuleConfig.BOT_MAX_GUESS - RuleConfig.BOT_MIN_GUESS + 1) + RuleConfig.BOT_MIN_GUESS;
            } else {
                guess = firstGuess + RuleConfig.BOT_SECOND_OFFSET;
            }

            if (guess > maxGuess) {
                guess = maxGuess;
            }

            System.out.println(player.getName() + " guesses " + guess);

            return guess;
        }

        System.out.println(player.getName() + ", enter your card guess (1-" + maxGuess + "):");

        while (true) {
            if (scanner.hasNextInt()) {
                guess = scanner.nextInt();

                if (guess >= 1 && guess <= maxGuess) {
                    return guess;
                }
            } else {
                scanner.next();
            }

            System.out.println(
                    "Invalid guess. Enter a number between 1 and " + maxGuess + ":"
            );
        }
    }

    private Card[] drawCards(Deck deck, int guess) {
        Card[] hand = new Card[guess];

        for (int i = 0; i < guess; i++) {
            hand[i] = deck.drawCard();
        }

        return hand;
    }

    private void displayHand(Player player, Card[] hand, int count, int total, int score) {
        System.out.print(player.getName() + " cards: ");

        for (int i = 0; i < count; i++) {
            System.out.print(hand[i] + " ");
        }

        System.out.println();

        // Shows the total before and after the Aces are optimised.
        int rawTotal = Scoring.getRawTotal(hand, count);
        System.out.println("Total (Aces as 11): " + rawTotal);

        if (rawTotal != total) {
            System.out.println("Ace optimisation: " + rawTotal + " -> " + total);
        }

        System.out.println("Optimised total: " + total);
        System.out.println("Round score: " + score);
    }
}
