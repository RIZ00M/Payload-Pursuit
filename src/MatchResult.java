// [Level 4] One finished round, stored as a linked list node
public class MatchResult {
    private String opponentName;
    private int score;
    private int opponentScore;
    private MatchResult next;

    public MatchResult(String opponentName, int score, int opponentScore) {
        this.opponentName = opponentName;
        this.score = score;
        this.opponentScore = opponentScore;
        next = null;
    }

    public String getOpponentName() {
        return opponentName;
    }

    public int getScore() {
        return score;
    }

    public int getOpponentScore() {
        return opponentScore;
    }

    // Lowest score wins.
    public String getResult() {
        if (score < opponentScore) {
            return "Win";
        } else if (score > opponentScore) {
            return "Loss";
        }

        return "Draw";
    }

    public MatchResult getNext() {
        return next;
    }

    public void setNext(MatchResult next) {
        this.next = next;
    }
}
