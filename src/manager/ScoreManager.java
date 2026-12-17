package manager;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ScoreManager {

    private static final int BASE_CORRECT_SCORE = 100;
    private static final int WRONG_ORDER_PENALTY = 20;
    private static final int STREAK_BONUS_PER_STEP = 15;
    private static final int PATIENCE_BONUS_DIVISOR = 4;
    private static final int PEEK_HINT_PENALTY = 5;
    public static final int MAX_DAYS = 5;

    private int score;
    private int correctCount;
    private int wrongCount;
    private int currentStreak;
    private int lastPointsDelta;
    private int currentDay;
    private int fedToCatCount;
    private List<String> orderHistory;
    private Map<String, Integer> pizzaTypeCounts;

    public ScoreManager() {
        orderHistory = new ArrayList<>();
        pizzaTypeCounts = new LinkedHashMap<>();
        reset();
    }

    public void addCorrectOrder(int remainingPatience) {
        addCorrectOrder(remainingPatience, false);
    }

    public void addCorrectOrder(int remainingPatience, boolean isVip) {
        currentStreak++;

        int patienceBonus = Math.max(0, remainingPatience) / PATIENCE_BONUS_DIVISOR;
        int streakBonus = (currentStreak >= 2) ? (currentStreak - 1) * STREAK_BONUS_PER_STEP : 0;
        int gained = BASE_CORRECT_SCORE + patienceBonus + streakBonus;

        if (isVip) {
            gained *= 2; // Noel Baba siparişi 2 kat puan verir
        }

        score += gained;
        correctCount++;
        lastPointsDelta = gained;
    }

    public void addWrongOrder() {
        currentStreak = 0;
        int previousScore = score;
        score = Math.max(0, score - WRONG_ORDER_PENALTY);
        wrongCount++;
        lastPointsDelta = score - previousScore;
    }

    public void addMissedOrder() {
        addWrongOrder();
    }

    public void recordOrder(String pizzaName, boolean correct) {
        String safeName = (pizzaName == null || pizzaName.isBlank()) ? "Custom Pizza" : pizzaName;
        String status = correct ? "CORRECT" : "WRONG";
        orderHistory.add("Day " + currentDay + " | " + safeName + " -> " + status);
        pizzaTypeCounts.put(safeName, pizzaTypeCounts.getOrDefault(safeName, 0) + 1);
    }

    public void addFedToCat() {
        fedToCatCount++;
    }

    public boolean advanceDay() {
        if (currentDay < MAX_DAYS) {
            currentDay++;
            return true;
        }
        return false;
    }

    public boolean isAllDaysCompleted() {
        return currentDay >= MAX_DAYS;
    }

    public void reset() {
        score = 0;
        correctCount = 0;
        wrongCount = 0;
        currentStreak = 0;
        lastPointsDelta = 0;
        currentDay = 1;
        fedToCatCount = 0;
        if (orderHistory == null) {
            orderHistory = new ArrayList<>();
        } else {
            orderHistory.clear();
        }
        if (pizzaTypeCounts == null) {
            pizzaTypeCounts = new LinkedHashMap<>();
        } else {
            pizzaTypeCounts.clear();
        }
    }

    public void applyPeekPenalty() {//ipucu cezası
        int previousScore = score;
        score = Math.max(0, score - PEEK_HINT_PENALTY);
        lastPointsDelta = score - previousScore;
    }

    public String getFiveDayReportText() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 5-DAY SHIFT SUMMARY ===\n");
        sb.append("Total Score: ").append(score).append(" pts\n");
        sb.append("Correct Orders: ").append(correctCount).append("\n");
        sb.append("Wrong / Missed Orders: ").append(wrongCount).append("\n");
        sb.append("Pizzas Fed to Cat: ").append(fedToCatCount).append("\n\n");

        sb.append("--- Pizza Types Made ---\n");
        if (pizzaTypeCounts.isEmpty()) {
            sb.append("None\n");
        } else {
            for (Map.Entry<String, Integer> entry : pizzaTypeCounts.entrySet()) {
                sb.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            }
        }

        sb.append("\n--- Order History ---\n");
        if (orderHistory.isEmpty()) {
            sb.append("No orders recorded.\n");
        } else {
            for (String line : orderHistory) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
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

    public int getCurrentDay() {
        return currentDay;
    }

    public int getFedToCatCount() {
        return fedToCatCount;
    }

    public List<String> getOrderHistory() {
        return orderHistory;
    }

    public Map<String, Integer> getPizzaTypeCounts() {
        return pizzaTypeCounts;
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