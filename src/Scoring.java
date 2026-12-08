public class Scoring {

    // [Level 1] Hand total
    // Adds up the hand with every Ace counted as 11.
    public static int getRawTotal(Card[] hand, int numberOfCards) {
        int total = 0;

        for (int i = 0; i < numberOfCards; i++) {
            total += hand[i].getValue();
        }
        return total;
    }

    // [Level 3] Ace optimisation
    // Works out the best total for the hand by deciding how many Aces to drop from 11 to 1.
    // Every Ace is worth the same so I only need to try 0 Aces reduced, 1 Ace reduced, 2 and so on.
    public static int getOptimisedTotal(Card[] hand, int numberOfCards, int target) {
        int normalTotal = getRawTotal(hand, numberOfCards);

        int aceCount = 0;
        for (int i = 0; i < numberOfCards; i++) {
            if (hand[i].isAce()) {
                aceCount++;
            }
        }

        int bestScore = Integer.MAX_VALUE; // Stores the lowest score found.
        int bestTotal = normalTotal; // Stores the card total that created that score.

        for (int reducedAces = 0; reducedAces <= aceCount; reducedAces++) {
            // Each reduced Ace takes 10 off the total (11 -> 1)
            int adjustedTotal = normalTotal - (reducedAces * 10);
            int score = getRoundScore(adjustedTotal, target);

            // Only a strictly better score replaces it, so on a tie the Ace stays at 11.
            if (score < bestScore) {
                bestScore = score;
                bestTotal = adjustedTotal;
            }
        }

        return bestTotal;
    }

    // [Level 1] Score against the target (undershoot, overshoot penalty, perfect hit)
    public static int getRoundScore(int total, int target) {
        if (total < target) {
            return target - total;
        }

        if (total > target) {
            return (total - target) * RuleConfig.OVERSHOOT_MULTIPLIER;
        }

        return RuleConfig.PERFECT_HIT_BONUS;
    }

    // [Level 3] Target adjustment rules
    // Works out the target for the next round.
    public static int getNextTarget(int total1, int total2, int target) {
        // Efficient way to change target, 1 = undershot, -1 = overshot, 0 = perfect hit.
        int direction1 = Integer.compare(target, total1);
        int direction2 = Integer.compare(target, total2);

        // Both on the same side moves the target in that direction, otherwise it stays.
        if (direction1 == direction2) {
            return target + (direction1 * RuleConfig.TARGET_SHIFT);
        }

        return target;
    }
}
