public class RuleConfig {
    // Variant A
    public static final int ROUNDS = 5;
    public static final int INITIAL_TARGET = 38;

    public static final int OVERSHOOT_MULTIPLIER = 3;
    public static final int PERFECT_HIT_BONUS = -4;

    // Both undershoot = target goes up by this, both overshoot = target goes down by this
    public static final int TARGET_SHIFT = 4;

    public static final int DECK_SIZE = 52;

    public static final String BOT_NAME_PREFIX = "BotPlayer"; // Used for bot usernames and to stop players from using this name
    public static final int BOT_NAME_COUNT = 10; // Bots are named BotPlayer1 to BotPlayer10
    public static final int BOT_MIN_GUESS = 2;
    public static final int BOT_MAX_GUESS = 6;
    public static final int BOT_SECOND_OFFSET = 1; // Second players in simulation guesses one above the player's

    public static final int HISTORY_MATCHES_SHOWN = 10;

    // Matchmaking match amount range to be compared to another player
    public static final int MATCHMAKING_MATCH_RANGE = 10;
}
