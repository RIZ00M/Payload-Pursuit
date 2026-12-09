import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;
// CODED BY AI TO TEST MY CODE AGAINST THE SPEC
public class Test_AI {

    private static int passed = 0;
    private static int failed = 0;
    private static int notes = 0;

    private static PrintStream originalOut = System.out;
    private static InputStream originalIn = System.in;
    private static ByteArrayOutputStream captured;

    public static void main(String[] args) {

        testCardValues();
        testScoringTable();
        testAceOptimisation();
        testWorkedExampleRound1();
        testFullFiveRoundExample();
        testTargetUpdateRules();
        testVariantAConfiguration();
        testDeck();
        testBotMatchRules();
        testSimulationMode();
        testLeaderboardAndHistory();
        testMenuAndMatchPlay();

        System.out.println("\n==============================");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Spec notes: " + notes);
        System.out.println("==============================");
    }

    // ---------------------------------------------------------------- Helpers

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    private static void checkEquals(String name, int actual, int expected) {
        if (actual == expected) {
            passed++;
            System.out.println("PASS: " + name + " (" + actual + ")");
        } else {
            failed++;
            System.out.println("FAIL: " + name + " (expected " + expected + " but got " + actual + ")");
        }
    }

    private static void note(String message) {
        notes++;
        System.out.println("NOTE: " + message);
    }

    // Turns "10D" into a Card with rank 10 and suit D.
    private static Card card(String text) {
        String suit = text.substring(text.length() - 1);
        String rank = text.substring(0, text.length() - 1);
        return new Card(rank, suit);
    }

    private static Card[] hand(String... cards) {
        Card[] result = new Card[cards.length];

        for (int i = 0; i < cards.length; i++) {
            result[i] = card(cards[i]);
        }

        return result;
    }

    private static void startCapture() {
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
    }

    private static String stopCapture() {
        System.out.flush();
        System.setOut(originalOut);
        return captured.toString();
    }

    private static boolean contains(String text, String part) {
        return text.contains(part);
    }

    // ---------------------------------------------------------------- Card values

    // Spec: Number cards = face value, J/Q/K = 10, Ace = 11 (or 1 when optimised).
    private static void testCardValues() {
        System.out.println("\n--- Card values ---");

        String[] numbers = {"2", "3", "4", "5", "6", "7", "8", "9", "10"};
        for (int i = 0; i < numbers.length; i++) {
            checkEquals("Number card " + numbers[i] + " is worth its face value",
                    new Card(numbers[i], "S").getValue(), Integer.parseInt(numbers[i]));
        }

        checkEquals("Jack is worth 10", new Card("J", "H").getValue(), 10);
        checkEquals("Queen is worth 10", new Card("Q", "D").getValue(), 10);
        checkEquals("King is worth 10", new Card("K", "C").getValue(), 10);
        checkEquals("Ace starts at 11", new Card("A", "S").getValue(), 11);
        check("Ace is identified as an Ace", new Card("A", "S").isAce());
        check("King is not identified as an Ace", !new Card("K", "S").isAce());

        // Suit is unimportant, only the value counts.
        checkEquals("Suit does not change the value", new Card("7", "S").getValue(), new Card("7", "H").getValue());
    }

    // ---------------------------------------------------------------- Scoring table

    // Spec scoring table (Variant A: target 38, x3 penalty, -4 perfect hit).
    private static void testScoringTable() {
        System.out.println("\n--- Scoring table ---");

        checkEquals("roundTotal < target: score = target - total (33 vs 38)", Scoring.getRoundScore(33, 38), 5);
        checkEquals("roundTotal < target: score = target - total (36 vs 38)", Scoring.getRoundScore(36, 38), 2);
        checkEquals("roundTotal > target: score = 3 x (total - target) (39 vs 38)", Scoring.getRoundScore(39, 38), 3);
        checkEquals("roundTotal > target: score = 3 x (total - target) (43 vs 38)", Scoring.getRoundScore(43, 38), 15);
        checkEquals("roundTotal == target: perfect hit bonus", Scoring.getRoundScore(38, 38), -4);
        checkEquals("Perfect hit at a different target (34 vs 34)", Scoring.getRoundScore(34, 34), -4);

        // Spec: negative scores are possible where perfect hits occur.
        Player player = new Player("Negative", false);
        player.addMatch("Opponent", -4, 5);
        checkEquals("Negative scores are possible", player.getTotalScore(), -4);
    }

    // ---------------------------------------------------------------- Ace optimisation

    private static void testAceOptimisation() {
        System.out.println("\n--- Ace optimisation ---");

        // Spec example: a hand totals 49 against a target of 38 with one Ace.
        // Reducing the Ace to 1 gives 39, a difference of 1, better than the penalised 49.
        Card[] hand49 = hand("AS", "KH", "QD", "JC", "8S");
        checkEquals("Hand with one Ace totals 49 before optimising", Scoring.getRawTotal(hand49, 5), 49);
        checkEquals("49 is optimised to 39 (Ace reduced to 1)", Scoring.getOptimisedTotal(hand49, 5, 38), 39);
        checkEquals("Score for 49 unoptimised would be 33", Scoring.getRoundScore(49, 38), 33);
        checkEquals("Score for the optimised 39 is 3", Scoring.getRoundScore(39, 38), 3);

        // Spec: if reducing the Ace worsens the score it stays at 11.
        // Jo44 R1: 39 would become 29, which is further from 38 than 39.
        Card[] joHand = hand("5S", "10D", "QC", "3S", "AS");
        checkEquals("Reducing the Ace worsens 39 so it stays at 11", Scoring.getOptimisedTotal(joHand, 5, 38), 39);

        // Ace optimisation is not only for going over the target: a total under the target
        // that is only made worse by reducing the Ace must also keep the Ace at 11.
        Card[] underHand = hand("AS", "5D");
        checkEquals("16 with an Ace under the target keeps the Ace at 11", Scoring.getOptimisedTotal(underHand, 2, 38), 16);

        // Extra case: a hand with two Aces, where each Ace is checked one at a time.
        Card[] twoAceHand = hand("AS", "KH", "QD", "JC", "8S", "AH");
        // 11 + 10 + 10 + 10 + 8 + 11 = 60. Reducing both Aces gives 40, one Ace gives 50, none gives 60.
        checkEquals("Two Aces: raw total is 60", Scoring.getRawTotal(twoAceHand, 6), 60);
        checkEquals("Two Aces: best total against 38 is 40 (both reduced)", Scoring.getOptimisedTotal(twoAceHand, 6, 38), 40);

        // Only part of the hand is used: the count controls how many cards are included.
        checkEquals("Only the first 3 cards are counted", Scoring.getRawTotal(hand49, 3), 31);
    }

    // ---------------------------------------------------------------- Worked example

    // Spec worked example: Jo44 and Sam89 across one round, Variant A.
    private static void testWorkedExampleRound1() {
        System.out.println("\n--- Worked example (Round 1, Jo44 vs Sam89) ---");

        int target = 38;

        // Jo44 guesses 5 cards: 5S 10D QC 3S AS, total 39, overshoot by 1, score 1 x 3 = 3.
        Card[] joHand = hand("5S", "10D", "QC", "3S", "AS");
        int joTotal = Scoring.getOptimisedTotal(joHand, 5, target);
        checkEquals("Jo44 total is 39", joTotal, 39);
        checkEquals("Jo44 score is 1 x 3 = 3", Scoring.getRoundScore(joTotal, target), 3);
        checkEquals("Reducing Jo44's Ace would give 29", Scoring.getRawTotal(joHand, 5) - 10, 29);

        // Sam89 guesses 6 cards: 6H 9H 7S AD 8S 2C, initial total 43, Ace to 1 gives 33.
        Card[] samHand = hand("6H", "9H", "7S", "AD", "8S", "2C");
        checkEquals("Sam89 initial total is 43", Scoring.getRawTotal(samHand, 6), 43);
        checkEquals("Total 43 overshoots by 5 so score would be 5 x 3 = 15", Scoring.getRoundScore(43, target), 15);
        checkEquals("Total 33 undershoots by 5 so score would be 5", Scoring.getRoundScore(33, target), 5);

        int samTotal = Scoring.getOptimisedTotal(samHand, 6, target);
        checkEquals("Sam89 Ace is optimised to 1 giving 33", samTotal, 33);
        checkEquals("Sam89 Round 1 score is 5", Scoring.getRoundScore(samTotal, target), 5);

        // After Round 1 Jo44 leads 3 vs 5.
        check("Jo44 leads with 3 vs Sam89's 5", Scoring.getRoundScore(joTotal, target) < Scoring.getRoundScore(samTotal, target));

        // As neither player both undershot / overshot, the target remains 38.
        checkEquals("Target remains 38 for Round 2", Scoring.getNextTarget(joTotal, samTotal, target), 38);
    }

    // ---------------------------------------------------------------- Full match example

    // Spec full 5-round match example (Variant A). The 10 hands are in play order.
    private static void testFullFiveRoundExample() {
        System.out.println("\n--- Full 5-round match example (Jo44 vs Sam89) ---");

        // Entry order: R1 Jo44, R1 Sam89, R2 Sam89, R2 Jo44, R3 Jo44, R3 Sam89,
        //              R4 Sam89, R4 Jo44, R5 Jo44, R5 Sam89
        String[] players = {"Jo44", "Sam89", "Sam89", "Jo44", "Jo44", "Sam89", "Sam89", "Jo44", "Jo44", "Sam89"};

        Card[][] hands = {
                hand("5S", "10D", "QC", "3S", "AS"),
                hand("6H", "9H", "7S", "AD", "8S", "2C"),
                hand("6S", "10D", "2C", "KC", "9S", "2S"),
                hand("3D", "AS", "KS", "2H", "KH"),
                hand("3S", "JD", "8C", "KC", "AH"),
                hand("8D", "6S", "4H", "KH", "7S"),
                hand("6S", "JD", "2C", "KC"),
                hand("7D", "AS", "KS", "2H", "KH"),
                hand("9S", "3D", "7H", "9C", "KD"),
                hand("5C", "6D", "8S", "AC", "4H", "7D")
        };

        // The target for each round as printed in the spec.
        int[] roundTargets = {38, 38, 34, 34, 38};

        // What the spec prints for each hand's final total and score.
        int[] specTotal = {39, 33, 39, 36, 34, 35, 29, 30, 38, 31};
        int[] specScore = {3, 5, 3, 2, -4, 3, 5, 4, -4, 7};

        // What the cards and rules actually give (worked out by hand from the cards above).
        int[] rawTotal = {39, 43, 39, 36, 42, 35, 28, 40, 38, 41};
        int[] bestTotal = {39, 33, 39, 36, 32, 35, 28, 30, 38, 31};
        int[] bestScore = {3, 5, 3, 2, 2, 3, 6, 4, -4, 7};

        int joScore = 0;
        int samScore = 0;

        for (int i = 0; i < hands.length; i++) {
            int round = (i / 2) + 1;
            int target = roundTargets[i / 2];
            String label = "Round " + round + " " + players[i];

            int count = hands[i].length;

            checkEquals(label + " raw total (Aces as 11)", Scoring.getRawTotal(hands[i], count), rawTotal[i]);

            int total = Scoring.getOptimisedTotal(hands[i], count, target);
            checkEquals(label + " optimised total against target " + target, total, bestTotal[i]);

            int score = Scoring.getRoundScore(total, target);
            checkEquals(label + " score", score, bestScore[i]);

            if (bestTotal[i] != specTotal[i] || bestScore[i] != specScore[i]) {
                note(label + ": spec prints total " + specTotal[i] + " / score " + specScore[i]
                        + " but its cards give raw " + rawTotal[i] + ", total " + bestTotal[i]
                        + " / score " + bestScore[i]);
            }

            if (players[i].equals("Jo44")) {
                joScore += score;
            } else {
                samScore += score;
            }
        }

        // Spec final totals: Jo44 = 3 + 2 + (-4) + 4 + (-4) = 1, Sam89 = 5 + 3 + 3 + 5 + 7 = 23.
        checkEquals("Jo44 final total from the cards", joScore, 3 + 2 + 2 + 4 + (-4));
        checkEquals("Sam89 final total from the cards", samScore, 5 + 3 + 3 + 6 + 7);

        if (joScore != 1 || samScore != 23) {
            note("Spec prints final totals Jo44 = 1 and Sam89 = 23, but the cards give Jo44 = "
                    + joScore + " and Sam89 = " + samScore);
        }

        // Spec: Jo44 wins the match (lowest cumulative score).
        check("Jo44 wins the match (lowest total)", joScore < samScore);

        // Spec per-round target changes. Each round is checked from the target the spec prints for it.
        // Round 1: split, target stays 38.
        checkEquals("R1: split over/under keeps target 38", Scoring.getNextTarget(39, 33, 38), 38);

        // Round 2: spec header says "no adjustment (players split over/under)".
        checkEquals("R2: split over/under keeps target 38", Scoring.getNextTarget(36, 39, 38), 38);
        note("Spec Round 3 says target = 34 because 'both players overshot in Round 2', but Round 2 "
                + "was a split (36 and 39) with no adjustment, so the target should still be 38");

        // Round 3: target 34, Jo44 under / Sam89 over, no adjustment (spec: Round 4 target = 34).
        checkEquals("R3: split over/under keeps target 34", Scoring.getNextTarget(32, 35, 34), 34);

        // Round 4: both undershoot (30 and 28) so target + 4 = 38 (spec: Round 5 target = 38).
        checkEquals("R4: both undershot so target increases by 4 to 38", Scoring.getNextTarget(30, 28, 34), 38);

        // The Round 3 target of 34 does come from a both-overshoot rule: 38 - 4 = 34.
        checkEquals("Both overshot from 38 gives 34", Scoring.getNextTarget(45, 41, 38), 34);
    }

    // ---------------------------------------------------------------- Target update rules

    // Spec Target Update: both undershoot +4, both overshoot -4, otherwise unchanged.
    private static void testTargetUpdateRules() {
        System.out.println("\n--- Target update rules ---");

        checkEquals("Both undershoot: target + 4", Scoring.getNextTarget(30, 35, 38), 42);
        checkEquals("Both overshoot: target - 4", Scoring.getNextTarget(40, 45, 38), 34);
        checkEquals("One over and one under: unchanged", Scoring.getNextTarget(40, 30, 38), 38);
        checkEquals("One under and one over: unchanged", Scoring.getNextTarget(30, 40, 38), 38);
        checkEquals("One perfect hit and one under: unchanged", Scoring.getNextTarget(38, 30, 38), 38);
        checkEquals("One perfect hit and one over: unchanged", Scoring.getNextTarget(38, 40, 38), 38);
        checkEquals("Both perfect hits: unchanged", Scoring.getNextTarget(38, 38, 38), 38);
    }

    // ---------------------------------------------------------------- Variant A configuration

    private static void testVariantAConfiguration() {
        System.out.println("\n--- Variant A configuration (centralised in RuleConfig) ---");

        checkEquals("Rounds per match", RuleConfig.ROUNDS, 5);
        checkEquals("Initial target", RuleConfig.INITIAL_TARGET, 38);
        checkEquals("Overshoot penalty multiplier", RuleConfig.OVERSHOOT_MULTIPLIER, 3);
        checkEquals("Perfect hit bonus", RuleConfig.PERFECT_HIT_BONUS, -4);
        checkEquals("Target shift (both undershoot +4 / both overshoot -4)", RuleConfig.TARGET_SHIFT, 4);
        checkEquals("Simulation first-player guess range minimum", RuleConfig.BOT_MIN_GUESS, 2);
        checkEquals("Simulation first-player guess range maximum", RuleConfig.BOT_MAX_GUESS, 6);
        checkEquals("Simulation second-player offset", RuleConfig.BOT_SECOND_OFFSET, 1);
        checkEquals("Standard deck size", RuleConfig.DECK_SIZE, 52);

        // Spec: the variant must be stated in a comment at the top of the main entry-point class.
        String source = null;
        try {
            if (Files.exists(Paths.get("Main.java"))) {
                source = Files.readString(Paths.get("Main.java"));
            } else if (Files.exists(Paths.get("src/Main.java"))) {
                source = Files.readString(Paths.get("src/Main.java"));
            }
        } catch (Exception e) {
            source = null;
        }

        if (source == null) {
            note("Main.java was not found from the current folder so the Variant A comment was not checked");
        } else {
            check("Main.java states Variant A in a comment", source.contains("Variant A"));
        }
    }

    // ---------------------------------------------------------------- Deck

    // Spec: 52-card deck, restocked and shuffled at the start of each round.
    private static void testDeck() {
        System.out.println("\n--- Deck ---");

        Deck deck = new Deck();
        checkEquals("New deck holds 52 cards", deck.getCardsLeft(), 52);

        String[] ranks = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        int[] rankCounts = new int[ranks.length];
        String[] drawn = new String[52];
        boolean noNulls = true;

        for (int i = 0; i < 52; i++) {
            Card card = deck.drawCard();

            if (card == null) {
                noNulls = false;
                break;
            }

            drawn[i] = card.toString();

            for (int x = 0; x < ranks.length; x++) {
                if (card.getRank().equals(ranks[x])) {
                    rankCounts[x]++;
                }
            }
        }

        check("All 52 draws returned a card", noNulls);
        checkEquals("Deck is empty after 52 draws", deck.getCardsLeft(), 0);
        check("Drawing from an empty deck returns null", deck.drawCard() == null);

        boolean allDistinct = true;
        for (int i = 0; i < 52; i++) {
            for (int x = i + 1; x < 52; x++) {
                if (drawn[i] != null && drawn[i].equals(drawn[x])) {
                    allDistinct = false;
                }
            }
        }
        check("All 52 cards are different", allDistinct);

        boolean fourOfEachRank = true;
        for (int i = 0; i < rankCounts.length; i++) {
            if (rankCounts[i] != 4) {
                fourOfEachRank = false;
            }
        }
        check("There are four of every rank (one per suit)", fourOfEachRank);

        // Each round starts with a fresh shuffled deck, so two new decks should not be in the same order.
        Deck deckA = new Deck();
        Deck deckB = new Deck();
        boolean sameOrder = true;
        for (int i = 0; i < 52; i++) {
            if (!deckA.drawCard().toString().equals(deckB.drawCard().toString())) {
                sameOrder = false;
            }
        }
        check("Two new decks are shuffled into different orders", !sameOrder);
    }

    // ---------------------------------------------------------------- Bot matches (game flow)

    // Runs full bot matches and checks the match rules from the spec in the printed output.
    private static void testBotMatchRules() {
        System.out.println("\n--- Match rules checked over 100 full bot matches ---");

        Game game = new Game(new Scanner(""));

        boolean firstGuessInRange = true;
        boolean secondGuessIsOffset = true;
        boolean guessCountCorrect = true;
        boolean fiveRounds = true;
        boolean targetStartsAt38 = true;
        boolean turnOrderAlternates = true;
        boolean roundWinnerCorrect = true;
        boolean matchWinnerLowest = true;
        boolean secondPlayerSeesFirst = true;
        boolean firstPlayerVaries = false;
        int firstPlayerOfRound1 = -1;

        for (int match = 0; match < 100; match++) {
            Player bot1 = new Player("BotPlayer1", true);
            Player bot2 = new Player("BotPlayer2", true);

            startCapture();
            game.playMatch(bot1, bot2);
            String output = stopCapture();
            String[] lines = output.split("\\R");

            // Collect guesses, first/second order, scores and round results.
            int guessCount = 0;
            int roundHeaders = 0;
            String[] firstNames = new String[RuleConfig.ROUNDS];
            String[] secondNames = new String[RuleConfig.ROUNDS];
            int firstCount = 0;
            int secondCount = 0;
            int lastGuess = 0;
            int score1 = 0;
            int score2 = 0;
            String result = "";
            boolean sawFirstTarget = false;

            for (int i = 0; i < lines.length; i++) {
                String line = lines[i];

                if (line.matches("ROUND \\d+")) {
                    roundHeaders++;
                }

                if (!sawFirstTarget && line.startsWith("Current target: ")) {
                    sawFirstTarget = true;
                    if (!line.equals("Current target: 38")) {
                        targetStartsAt38 = false;
                    }
                }

                if (line.endsWith(" goes first.") && firstCount < RuleConfig.ROUNDS) {
                    firstNames[firstCount] = line.substring(0, line.indexOf(" goes first."));
                    firstCount++;
                }

                if (line.endsWith(" goes second.") && secondCount < RuleConfig.ROUNDS) {
                    secondNames[secondCount] = line.substring(0, line.indexOf(" goes second."));
                    secondCount++;
                }

                if (line.contains(" guesses ")) {
                    int guess = Integer.parseInt(line.substring(line.indexOf(" guesses ") + 9).trim());

                    if (guessCount % 2 == 0) {
                        // First player of the round: random 2-6.
                        if (guess < RuleConfig.BOT_MIN_GUESS || guess > RuleConfig.BOT_MAX_GUESS) {
                            firstGuessInRange = false;
                        }
                        lastGuess = guess;
                    } else {
                        // Second player: first player's count + offset.
                        if (guess != lastGuess + RuleConfig.BOT_SECOND_OFFSET) {
                            secondGuessIsOffset = false;
                        }
                    }
                    guessCount++;
                }

                // ROUND RESULTS: two score lines then the round winner line.
                if (line.equals("ROUND RESULTS")) {
                    String name1Line = lines[i + 1];
                    String name2Line = lines[i + 2];
                    int roundScore1 = Integer.parseInt(name1Line.substring(name1Line.lastIndexOf(": ") + 2).trim());
                    int roundScore2 = Integer.parseInt(name2Line.substring(name2Line.lastIndexOf(": ") + 2).trim());
                    String winnerLine = lines[i + 3];

                    if (roundScore1 < roundScore2 && !winnerLine.equals("Round winner: BotPlayer1")) {
                        roundWinnerCorrect = false;
                    } else if (roundScore2 < roundScore1 && !winnerLine.equals("Round winner: BotPlayer2")) {
                        roundWinnerCorrect = false;
                    } else if (roundScore1 == roundScore2 && !winnerLine.equals("Round draw")) {
                        roundWinnerCorrect = false;
                    }
                }

                if (line.startsWith("BotPlayer1 total score: ")) {
                    score1 = Integer.parseInt(line.substring(line.lastIndexOf(": ") + 2).trim());
                }

                if (line.startsWith("BotPlayer2 total score: ")) {
                    score2 = Integer.parseInt(line.substring(line.lastIndexOf(": ") + 2).trim());
                }

                if (line.endsWith(" Wins") || line.equals("Both players draw")) {
                    result = line;
                }
            }

            if (guessCount != RuleConfig.ROUNDS * 2) {
                guessCountCorrect = false;
            }

            if (roundHeaders != RuleConfig.ROUNDS) {
                fiveRounds = false;
            }

            // Turn order alternates every round after Round 1.
            for (int round = 1; round < RuleConfig.ROUNDS; round++) {
                if (!firstNames[round].equals(secondNames[round - 1])) {
                    turnOrderAlternates = false;
                }
            }

            // Track that Round 1 first player is not always the same (random).
            int currentFirst = firstNames[0].equals("BotPlayer1") ? 1 : 2;
            if (firstPlayerOfRound1 == -1) {
                firstPlayerOfRound1 = currentFirst;
            } else if (firstPlayerOfRound1 != currentFirst) {
                firstPlayerVaries = true;
            }

            // The second player always acts after the first player's hand is shown.
            int firstHandLine = -1;
            int secondGuessLine = -1;
            for (int i = 0; i < lines.length; i++) {
                if (firstHandLine == -1 && lines[i].contains(" cards: ")) {
                    firstHandLine = i;
                }
                if (secondGuessLine == -1 && lines[i].endsWith(" goes second.")) {
                    secondGuessLine = i;
                }
            }
            if (firstHandLine == -1 || secondGuessLine == -1 || firstHandLine > secondGuessLine) {
                secondPlayerSeesFirst = false;
            }

            // Lowest cumulative score wins.
            if (score1 < score2 && !result.equals("BotPlayer1 Wins")) {
                matchWinnerLowest = false;
            } else if (score2 < score1 && !result.equals("BotPlayer2 Wins")) {
                matchWinnerLowest = false;
            } else if (score1 == score2 && !result.equals("Both players draw")) {
                matchWinnerLowest = false;
            }
        }

        check("Each match has 5 rounds (Variant A)", fiveRounds);
        check("Match starts with target 38", targetStartsAt38);
        check("Every round has exactly one guess per player", guessCountCorrect);
        check("Simulation: first player guesses randomly from 2-6 cards", firstGuessInRange);
        check("Simulation: second player guesses first player's count + 1", secondGuessIsOffset);
        check("Turn order alternates every round after Round 1", turnOrderAlternates);
        check("Round 1 first player is randomly selected (varies across matches)", firstPlayerVaries);
        check("Second player acts after seeing the first player's hand", secondPlayerSeesFirst);
        check("Round winner is the player with the lower round score (or draw)", roundWinnerCorrect);
        check("Match winner is the lowest cumulative score (or draw)", matchWinnerLowest);
    }

    // ---------------------------------------------------------------- Simulation mode

    private static void testSimulationMode() {
        System.out.println("\n--- Simulation mode ---");

        Leaderboard leaderboard = new Leaderboard();
        Simulation simulation = new Simulation(leaderboard, new Scanner(""));

        startCapture();
        simulation.runSimulation(30);
        String output = stopCapture();

        check("Simulation reports 30 matches simulated", contains(output, "Matches simulated: 30"));

        // Simulated players are named BotPlayerYY where YY is any number between 1 and 10.
        boolean namesValid = true;
        boolean allBots = true;
        int totalMatches = 0;
        int totalWins = 0;

        for (int i = 0; i < leaderboard.getPlayerCount(); i++) {
            Player player = leaderboard.getPlayer(i);

            if (!player.getName().matches("BotPlayer([1-9]|10)")) {
                namesValid = false;
            }

            if (!player.isBot()) {
                allBots = false;
            }

            totalMatches += player.getTotalMatches();
            totalWins += player.getTotalWins();
        }

        check("Simulated players are named BotPlayer1 to BotPlayer10", namesValid);
        check("Simulated players are flagged as bots", allBots);
        check("Simulation created at least 2 bots", leaderboard.getPlayerCount() >= 2);
        check("Simulation created at most 10 bots", leaderboard.getPlayerCount() <= 10);
        checkEquals("Each simulated match gives 2 players a match (30 x 2)", totalMatches, 60);
        check("Simulated wins never exceed matches played", totalWins <= 30);

        // The number of matches must be positive.
        startCapture();
        simulation.runSimulation(0);
        String zeroOutput = stopCapture();
        check("Zero matches is rejected", contains(zeroOutput, "Enter a positive number."));

        startCapture();
        simulation.runSimulation(-5);
        String negativeOutput = stopCapture();
        check("Negative matches is rejected", contains(negativeOutput, "Enter a positive number."));
    }

    // ---------------------------------------------------------------- Leaderboard and history

    private static void testLeaderboardAndHistory() {
        System.out.println("\n--- Leaderboard, history, compare and wins filter ---");

        Leaderboard leaderboard = new Leaderboard();
        PlayerHistory history = new PlayerHistory(leaderboard);

        // Jo44 plays 4 matches and wins 3, Sam89 plays 2 and wins 1, Alex plays 2 and wins 2.
        Player jo = leaderboard.getOrCreatePlayer("Jo44", false);
        Player sam = leaderboard.getOrCreatePlayer("Sam89", false);
        Player alex = leaderboard.getOrCreatePlayer("Alex", false);

        jo.addMatch("Sam89", 1, 23);
        jo.addWin();
        jo.addMatch("Alex", 5, 9);
        jo.addWin();
        jo.addMatch("Sam89", 8, 3);
        jo.addMatch("Alex", 2, 6);
        jo.addWin();

        sam.addMatch("Jo44", 23, 1);
        sam.addMatch("Jo44", 3, 8);
        sam.addWin();

        alex.addMatch("Jo44", 9, 5);
        alex.addWin();
        alex.addMatch("Jo44", 6, 2);
        alex.addWin();

        // Spec: an existing name has its history and win tally retrieved and carried forward.
        Player joAgain = leaderboard.getOrCreatePlayer("Jo44", false);
        check("Existing player name returns the same player", joAgain == jo);
        checkEquals("Existing player's win tally is carried forward", joAgain.getTotalWins(), 3);
        checkEquals("Existing player's matches are carried forward", joAgain.getTotalMatches(), 4);

        Player joLower = leaderboard.getOrCreatePlayer("jo44", false);
        check("Existing name is matched ignoring case", joLower == jo);
        checkEquals("No duplicate player was created", leaderboard.getPlayerCount(), 3);

        // Leaderboard ordered by most wins.
        Player[] sorted = leaderboard.getSortedPlayers();
        check("Leaderboard: most wins first (Jo44, 3 wins)", sorted[0] == jo);
        check("Leaderboard: second most wins (Alex, 2 wins)", sorted[1] == alex);
        check("Leaderboard: fewest wins last (Sam89, 1 win)", sorted[2] == sam);

        startCapture();
        leaderboard.displayLeaderboard();
        String board = stopCapture();
        check("Leaderboard shows total wins tally per player", contains(board, "Jo44") && contains(board, "Wins"));
        check("Leaderboard lists Jo44 above Alex above Sam89",
                board.indexOf("Jo44") < board.indexOf("Alex") && board.indexOf("Alex") < board.indexOf("Sam89"));

        // Search Player History.
        startCapture();
        history.searchPlayer("Jo44");
        String found = stopCapture();
        check("Search shows matches played", contains(found, "Matches played: 4"));
        check("Search shows total wins", contains(found, "Total wins: 3"));
        check("Search shows win percentage", contains(found, "75.00%"));
        check("Search shows the individual match history", contains(found, "vs Sam89: 1 - 23 (Win)"));

        startCapture();
        history.searchPlayer("Nobody");
        String missing = stopCapture();
        check("Search for an unknown player says not found", contains(missing, "Player not found."));

        // Compare Two Players: total matches, total wins, win percentage.
        startCapture();
        history.comparePlayers("Jo44", "Sam89");
        String compare = stopCapture();
        check("Compare shows total matches played", contains(compare, "Matches: 4 vs 2"));
        check("Compare shows total wins", contains(compare, "Wins: 3 vs 1"));
        check("Compare shows win percentage", contains(compare, "75.00% vs 50.00%"));

        startCapture();
        history.comparePlayers("Jo44", "Nobody");
        String compareMissing = stopCapture();
        check("Compare with an unknown player says not found", contains(compareMissing, "not found"));

        startCapture();
        history.comparePlayers("Jo44", "Jo44");
        String compareSame = stopCapture();
        check("Compare rejects the same player twice", contains(compareSame, "two different players"));

        // List Players with > X match wins (strictly greater than).
        startCapture();
        history.playersAboveWins(1);
        String above1 = stopCapture();
        check("Wins > 1 lists Jo44 (3 wins)", contains(above1, "Jo44"));
        check("Wins > 1 lists Alex (2 wins)", contains(above1, "Alex"));
        check("Wins > 1 does not list Sam89 (1 win)", !contains(above1, "Sam89"));

        startCapture();
        history.playersAboveWins(2);
        String above2 = stopCapture();
        check("Wins > 2 lists Jo44 (3 wins)", contains(above2, "Jo44"));
        check("Wins > 2 does not list Alex (exactly 2 wins)", !contains(above2, "Alex"));

        startCapture();
        history.playersAboveWins(3);
        String above3 = stopCapture();
        check("Wins > 3 lists nobody", contains(above3, "No players meet this requirement."));

        // Win percentage with no matches.
        checkEquals("Win percentage with no matches is 0", (int) new Player("New", false).getWinPercentage(), 0);
    }

    // ---------------------------------------------------------------- Menu and match play

    private static void testMenuAndMatchPlay() {
        System.out.println("\n--- Game menu and Match Play ---");

        // Spec menu: 7 options.
        String menuOutput = runMain("7\n");
        check("Menu option 1: Play Match", contains(menuOutput, "1. Play Match"));
        check("Menu option 2: View Leaderboard", contains(menuOutput, "2. View Leaderboard"));
        check("Menu option 3: Run a Simulation", contains(menuOutput, "3. Run a Simulation"));
        check("Menu option 4: Compare Two Players", contains(menuOutput, "4. Compare Two Players"));
        check("Menu option 5: Search Player History", contains(menuOutput, "5. Search Player History"));
        check("Menu option 6: List Players with > X Match Wins", contains(menuOutput, "6. List Players with > X Match Wins"));
        check("Menu option 7: Exit", contains(menuOutput, "7. Exit"));
        check("Exit option ends the program", contains(menuOutput, "Exiting the program."));

        // Setup: each player enters a unique player name.
        String sameNames = runMain("1\nJo44\n1\nJo44\n7\n");
        check("Two players cannot use the same name", contains(sameNames, "Player names must be different"));

        // Real players can play against simulated players in normal Match Play.
        // Jo44 enters a guess of 5 for each of the 5 rounds.
        String humanVsBot = runMain("1\nJo44\n2\n5\n5\n5\n5\n5\n2\n7\n");
        check("Real player can play against a bot", contains(humanVsBot, "Jo44 vs BotPlayer"));
        check("Real player is asked for their guess", contains(humanVsBot, "Jo44, enter your card guess"));
        check("Bot opponent guesses automatically", contains(humanVsBot, "BotPlayer") && contains(humanVsBot, " guesses "));
        check("Match finishes with final results", contains(humanVsBot, "FINAL MATCH RESULTS"));
        check("Played match appears on the leaderboard", contains(humanVsBot, "Jo44") && contains(humanVsBot, "LEADERBOARD"));

        // Invalid guesses are rejected until a valid guess is entered.
        String badGuess = runMain("1\nJo44\n2\n0\n99\nabc\n5\n5\n5\n5\n5\n7\n");
        check("Invalid guesses are rejected", contains(badGuess, "Invalid guess."));
        check("Match still completes after invalid guesses", contains(badGuess, "FINAL MATCH RESULTS"));

        // Simulation from the menu: the user enters the number of simulation matches.
        String menuSimulation = runMain("3\n2\n7\n");
        check("Menu simulation asks how many matches", contains(menuSimulation, "How many simulation matches?"));
        check("Menu simulation runs the entered number of matches", contains(menuSimulation, "Matches simulated: 2"));
    }

    // Runs the real Main program with the given keyboard input and returns everything it printed.
    private static String runMain(String keyboardInput) {
        System.setIn(new ByteArrayInputStream(keyboardInput.getBytes()));
        startCapture();

        try {
            Main.main(new String[0]);
        } catch (Exception e) {
            System.out.println("EXCEPTION: " + e);
        }

        String output = stopCapture();
        System.setIn(originalIn);
        return output;
    }
}
