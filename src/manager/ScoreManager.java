package manager;

public class ScoreManager {

    private int score;
    private int correctCount;
    private int wrongCount;
    private int currentStreak;

    public ScoreManager() {
        this.score = 0;
        this.correctCount = 0;
        this.wrongCount = 0;
        this.currentStreak = 0;
    }

    public void addCorrectOrder(int remainingPatience) {
        currentStreak++;
        
        int patienceBonus =Math.max(0,remainingPatience) / 4;
        int streakBonus=(currentStreak>=2)?(currentStreak-1)*15:0;
        score += 100 + patienceBonus+streakBonus;
        correctCount++;
    }

    public void addWrongOrder() {
        currentStreak=0;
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
        currentStreak=0;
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

    public int getCurrentStreak() {
        return currentStreak;
    }
    
}
/*
1.hafta:
Oyuncunun toplam puanını (score), doğru sipariş sayısını (correctCount) ve yanlış/kaçırılan sipariş sayısını (wrongCount) yöneten sınıfı oluşturdum
Kalan sabra göre bonus puan ekleme metodu ekledim ->addCorrectOrder
Yanlış siparişte puan düşürme metodu ekledim ->addWrongOrder
reset metodu ekledim oyuna temiz bi başalgıç için
2.hafta:
Üst üste doğru sipariş sayacı ekledim ->currentStreak.ilkinde 0 bonus,ikincide +15,üçüncüde +30 eklenir.yanlışta seri bozulur=0.
*/