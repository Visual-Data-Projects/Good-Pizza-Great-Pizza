package manager;

public class ScoreManager {

    private static final int BASE_CORRECT_SCORE = 100;
    private static final int WRONG_ORDER_PENALTY = 20;
    private static final int STREAK_BONUS_PER_STEP = 15;
    private static final int PATIENCE_BONUS_DIVISOR = 4;

    private int score;
    private int correctCount;
    private int wrongCount;
    private int currentStreak;
    private int lastPointsDelta;
    
  public ScoreManager(){
      reset();
    }

    public void addCorrectOrder(int remainingPatience) {
        addCorrectOrder(remainingPatience, false);
    }
    public void addCorrectOrder(int remainingPatience, boolean isVip) {
        currentStreak++;
        
        int patienceBonus =Math.max(0,remainingPatience) / PATIENCE_BONUS_DIVISOR ;
        int streakBonus=(currentStreak >= 2) ? (currentStreak - 1) * STREAK_BONUS_PER_STEP : 0;
        int gained=BASE_CORRECT_SCORE + patienceBonus + streakBonus;
        
        if (isVip) {
            gained *= 2; // Noel Baba siparişi 2 kat puan verir
        }
        
        score += gained;
        correctCount++;
        lastPointsDelta=gained;
    }

    public void addWrongOrder() {
        currentStreak=0;
        int previousScore=score;
           score = Math.max(0, score - WRONG_ORDER_PENALTY);
            wrongCount++;
            lastPointsDelta = score - previousScore;
        }
    public void addMissedOrder() {
        addWrongOrder();
    }
    
    public void reset() {
        score = 0;
        correctCount = 0;
        wrongCount = 0;
        currentStreak=0;
        lastPointsDelta=0;
    }
    private static final int PEEK_HINT_PENALTY = 5;

    public void applyPeekPenalty() {//ipucu cezası
        int previousScore = score;
        score = Math.max(0, score - PEEK_HINT_PENALTY);
        lastPointsDelta = score - previousScore;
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
    public int getLastPointsDelta() {
        return lastPointsDelta;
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
GmeManager'a bağlarken kolaylık sağlaması için değişiklikler:
Puanları tek bir yerden değiştirebilmek için puanlama sabitleri başa eklendi
Yapıcı metot doğrudan reset() çağırabiliyro.yeni bi sayaç eklemek istersem ayrı ayrı sıfırlamayı unutmamak için(yani kod tekrarını önlemek için)
okunabilirlik için addMissedOrder()
Sipariş teslim edildikten sonra ekranda oyuncuya anlık puan değişimini gösterebilmek için lastPointsDelta()
*/