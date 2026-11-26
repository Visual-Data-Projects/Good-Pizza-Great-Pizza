package manager;

public class ScoreManager {

    private int score;
    private int correctCount;
    private int wrongCount;

    public ScoreManager() {
        this.score = 0;
        this.correctCount = 0;
        this.wrongCount = 0;
    }

    public void addCorrectOrder(int remainingPatience) {
        int bonus = remainingPatience / 4; 
        score += 100 + bonus;
        correctCount++;
    }

    public void addWrongOrder() {
        score -= 20;
        if (score < 0) {
            score = 0;
        }
        wrongCount++;
    }

    public void reset() {
        score = 0;
        correctCount = 0;
        wrongCount = 0;
    }

    public int getScore() {
        return score;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getWrongCount() {
        return wrongCount;
    }
}
