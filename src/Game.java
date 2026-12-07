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

            // Work out who goes first and who goes second.
            Player first = player1;
            Player second = player2;

            if (startingPlayer == 1) {
                first = player2;
                second = player1;
            }

            // Each result holds: {guess, total, round score}
            System.out.println(first.getName() + " goes first.");
            int[] firstResult = playTurn(first, deck, simulation, 0, 0, target);

            System.out.println(second.getName() + " goes second.");
            int[] secondResult = playTurn(second, deck, simulation, 1, firstResult[0], target);

            // Match the results back to player 1 and player 2.
            int total1 = firstResult[1];
            int total2 = secondResult[1];

            int roundScore1 = firstResult[2];
            int roundScore2 = secondResult[2];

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

    // Plays one player's turn and returns {guess, total, round score}.
    private int[] playTurn(Player player, Deck deck, boolean simulation, int playerPosition, int firstGuess, int target) {
        int guess = getGuess(player, simulation, playerPosition, firstGuess);

        Card[] hand = drawCards(deck, guess);

        int total = getOptimisedTotal(hand, guess, target);

        int roundScore = Scoring.getRoundScore(total, target);

        displayHand(player, hand, guess, total, roundScore);

        return new int[] {guess, total, roundScore};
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
