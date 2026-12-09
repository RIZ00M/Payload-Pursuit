public class Scoring {
    // [Level 1] Hand total
    // Adds up the hand with every Ace counted as 11
    public static int getRawTotal(Card[] hand, int numberOfCards) {
        int total = 0;

        for (int i = 0; i < numberOfCards; i++) {
            total += hand[i].getValue();
        }
        return total;
    }

    //////////////////////////////////////////////////////////////////////////////////////////////////////////
    // [Level 3] Ace optimisation
    // Counts Aces in the hand, then tries every possibility for the best score from 11 to 1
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
            // Each reduced Ace takes 10 off the total
            int adjustedTotal = normalTotal - (reducedAces * 10);
            int score = getRoundScore(adjustedTotal, target);

            // Only switch to a reduced Ace if it gives a strictly better score otherwise keep it at 11
            if (score < bestScore) {
                bestScore = score;
                bestTotal = adjustedTotal;
            }
        }

        return bestTotal;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////////////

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
    // Both totals under 40: next round's target is 45.
    // Both totals over 40: next round's target is 35.
    // One under and one over: stays 40.
    // Either player lands exactly on 40: stays 40.
    public static int getNextTarget(int total1, int total2, int target) {
        // 1 = undershot, -1 = overshot, 0 = perfect hit.
        int direction1 = Integer.compare(target, total1);
        int direction2 = Integer.compare(target, total2);

        if (direction1 == direction2) {
            return target + (direction1 * RuleConfig.TARGET_SHIFT);
        }

        return target;
    }

}
