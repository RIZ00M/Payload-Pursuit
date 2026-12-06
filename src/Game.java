import java.util.Random;
import java.util.Scanner;

public class Game {
    private Scanner input;
    private Random random;

    public Game(Scanner input) {
        this.input = input;
        random = new Random();
    }

    public void playMatch(Player player1, Player player2, boolean simulation) {

        int target = RuleConfig.INITIAL_TARGET;

        int score1 = 0;
        int score2 = 0;

        int firstPlayer = random.nextInt(2);

        System.out.println("\n======================");
        System.out.println("PAYLOAD PURSUIT GAME MATCH");
        System.out.println("=======================");

        System.out.println(player1.getName() + " vs " + player2.getName());

        for (int round = 1; round <= RuleConfig.ROUNDS; round++) {
            System.out.println("\nROUND " + round);
            System.out.println("Current target: " + target);

            // Alternate starting player.
            int startingPlayer = (firstPlayer + round - 1) % 2;

            Deck deck = new Deck();

            int total1;
            int total2;

            int roundScore1;
            int roundScore2;

            // Player 1 start hand logic
            if (startingPlayer == 0) {
                System.out.println(player1.getName() + " goes first.");

                int guess1 = getGuess(player1, simulation, 0, 0);

                Card[] hand1 = drawCards(deck, guess1);

                total1 = getOptimisedTotal(hand1, guess1, target);

                roundScore1 = Scoring.getRoundScore(total1, target);

                displayHand(player1, hand1, guess1, total1, roundScore1);

                System.out.println(player2.getName() + " goes second.");

                int guess2 = getGuess(player2, simulation, 1, guess1);

                Card[] hand2 = drawCards(deck, guess2);

                total2 = getOptimisedTotal(hand2, guess2, target);

                roundScore2 = Scoring.getRoundScore(total2, target);

                displayHand(player2, hand2, guess2, total2, roundScore2);

                // Player 2 first logic
            } else {
                System.out.println(player2.getName() + " goes first.");

                int guess2 = getGuess(player2, simulation, 0, 0);

                Card[] hand2 = drawCards(deck, guess2);

                total2 = getOptimisedTotal(hand2, guess2, target);

                roundScore2 = Scoring.getRoundScore(total2, target);

                displayHand(player2, hand2, guess2, total2, roundScore2);

                System.out.println(player1.getName() + " goes second.");

                int guess1 = getGuess(player1, simulation, 1, guess2);

                Card[] hand1 = drawCards(deck, guess1);

                total1 = getOptimisedTotal(hand1, guess1, target);

                roundScore1 = Scoring.getRoundScore(total1, target);

                displayHand(player1, hand1, guess1, total1, roundScore1);
            }

            score1 += roundScore1;
            score2 += roundScore2;

            System.out.println("\nROUND RESULTS");

            System.out.println(player1.getName() + ": " + roundScore1);

            System.out.println(player2.getName() + ": " + roundScore2);

            // Update target for next round.
            if (total1 < target && total2 < target) {
                target += RuleConfig.UNDERSHOOT_SHIFT;
                System.out.println("Both players have undershot. Target has been increased.");
            } else if (total1 > target && total2 > target) {
                target -= RuleConfig.OVERSHOOT_SHIFT;
                System.out.println("Both players have overshot. Target has been decreased.");
            } else {
                System.out.println("Target remains unchanged.");
            }
        }

        System.out.println("\n======================");
        System.out.println("FINAL MATCH RESULTS");
        System.out.println("=======================");

        System.out.println(player1.getName() + " total score: " + score1);

        System.out.println(player2.getName() + " total score: " + score2);

        player1.addMatch(score1);
        player2.addMatch(score2);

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

    private int getGuess(Player player, boolean simulation, int playerPosition, int firstGuess) {
        int guess;

        // Bot guesses during simulations.
        if (simulation) {
            if (playerPosition == 0) {
                guess = random.nextInt(RuleConfig.BOT_MAX_GUESS - RuleConfig.BOT_MIN_GUESS + 1) + RuleConfig.BOT_MIN_GUESS;
            } else {
                guess = firstGuess + RuleConfig.BOT_SECOND_OFFSET;
            }

            // A player cannot draw more than 13 cards
            // because each rank has only four suits.
            if (guess > 13) {
                guess = 13;
            }

            System.out.println(player.getName() + " guesses " + guess);

            return guess;
        }

        System.out.println(player.getName() + ", enter your card guess (1-13):");

        while (true) {
            if (input.hasNextInt()) {
                guess = input.nextInt();

                if (guess >= 1 && guess <= 13) {
                    return guess;
                }
            } else {
                input.next();
            }

            System.out.println(
                    "Invalid guess. Enter a number between 1 and 13:"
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

    private int getOptimisedTotal(Card[] hand, int count, int target) {

        int bestScore = Integer.MAX_VALUE;
        int bestTotal = 0;

        int aceCount = 0;
        int normalTotal = 0;

        for (int i = 0; i < count; i++) {
            normalTotal += hand[i].getValue();

            if (hand[i].isAce()) {
                aceCount++;
            }
        }

        int combinations = 1 << aceCount;
        for (int mask = 0; mask < combinations; mask++) {
            int total = normalTotal;
            for (int bit = 0; bit < aceCount; bit++) {
                if ((mask & (1 << bit)) != 0) {
                    total -= 10;
                }
            }

            int score = Scoring.getRoundScore(total, target);
            if (score < bestScore) {
                bestScore = score;
                bestTotal = total;
            }
        }

        return bestTotal;
    }

    private void displayHand(Player player, Card[] hand, int count, int total, int score) {
        System.out.print(player.getName() + " cards: ");

        for (int i = 0; i < count; i++) {
            System.out.print(hand[i] + " ");
        }

        System.out.println();
        System.out.println("Optimised total: " + total);
        System.out.println("Round score: " + score);
    }
}