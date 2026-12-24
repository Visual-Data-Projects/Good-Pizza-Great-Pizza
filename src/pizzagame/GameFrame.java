package pizzagame;

import java.awt.*;
import java.util.Random;
import javax.swing.*;
import manager.ScoreManager;
import model.Order;
import model.Pizza;
import ui.MenuPanel;
import ui.OvenPanel;
import ui.PizzaPanel;
import ui.RestaurantPanel;
import ui.ResultPanel;
import java.util.ArrayList;
import java.util.List;
import model.Ingredient;
import ui.CatPanel;

// Oyunun ana penceresi; ekran geçişlerini, zamanlayıcıları ve paneller arası iletişimi yönetir
public class GameFrame extends JFrame {

    private static final String MENU_CARD = "MENU";
    private static final String GAME_CARD = "GAME";
    private static final String RESULT_CARD = "RESULT";
    private static final int MAX_CUSTOMERS = 3;
    private static final int GAME_DURATION_SECONDS = 120; // 02:00 geri sayım

    // Ekranlar (Menü / Oyun / Sonuç) arasında geçiş yapmak için CardLayout
    private CardLayout cardLayout;
    private JPanel rootContainer;

    private MenuPanel menuPanel;
    private RestaurantPanel restaurantPanel;
    private PizzaPanel pizzaPanel;
    private OvenPanel ovenPanel;
    private CatPanel catPanel;
    private ResultPanel resultPanel;

    // Sağ üst HUD tabelası (SCORE | TIME LEFT)
    private JLabel hudScoreValueLabel;
    private JLabel hudTimeValueLabel;
    private JLabel hudDayLabel;
    private Timer gameClockTimer;
    private int remainingGameSeconds;

    private ScoreManager scoreManager;
    private Order currentOrder;
    private Random random;
    private Timer patienceTimer;
    private Timer changeMindTimer;
    private int customerCounter;
    private boolean shiftFinished;
    private boolean isPaused = false;
    private JButton pauseButton;

    public GameFrame() {
        setTitle("Pizza Restaurant Simulation - Holiday Edition");
        setSize(1340, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        scoreManager = new ScoreManager();
        random = new Random();

        cardLayout = new CardLayout();
        rootContainer = new JPanel(cardLayout);

        // Menü ekranı ve Start butonu dinleyicisi
        menuPanel = new MenuPanel();
        menuPanel.setStartGameListener(this::startNewGame);

        JPanel gameScreen = createGameScreen();

        // Sonuç ekranı butonu: vardiya bittiyse oyunu sıfırlar, bitmediyse sonraki müşteri/güne geçer
        resultPanel = new ResultPanel();
        resultPanel.getRestartButton().addActionListener((e) -> {
            if (shiftFinished) {
                startNewGame();
            } else {
                cardLayout.show(rootContainer, GAME_CARD);
                gameClockTimer.start();
                advanceToNextCustomer();
            }
        });

        JPanel resultWrapper = new JPanel(new GridBagLayout());
        resultWrapper.setBackground(new Color(18, 48, 38));
        resultWrapper.add(resultPanel);

        rootContainer.add(menuPanel, MENU_CARD);
        rootContainer.add(gameScreen, GAME_CARD);
        JPanel resultHolder = new JPanel(new GridBagLayout());
        resultHolder.setBackground(new Color(22, 54, 42));
        resultHolder.add(resultPanel);
        rootContainer.add(resultHolder, RESULT_CARD);

        add(rootContainer);
        initPatienceTimer();
        initGameClockTimer();

        // Uygulama açılışında ana menü ekranını göster
        cardLayout.show(rootContainer, MENU_CARD);
    }

    private JPanel createGameScreen() {
        // 1. Katmanlı oyun alanı (1340 x 685 iç alan)
        JPanel wrapper = new JPanel(new BorderLayout());
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(1340, 685));

        // KATMAN 0: Tek parça fayans duvar + yılbaşı ışıkları + ahşap tezgâh arka planı
        KitchenBackgroundPanel bgPanel = new KitchenBackgroundPanel();
        bgPanel.setBounds(0, 0, 1340, 685);
        layeredPane.add(bgPanel, JLayeredPane.DEFAULT_LAYER);

        // Panelleri oluştur
        restaurantPanel = new RestaurantPanel();
        pizzaPanel = new PizzaPanel();
        ovenPanel = new OvenPanel();

        catPanel = new CatPanel();
        catPanel.setBounds(25, 495, 180, 150);

        // Sol müşteri + konuşma balonu alanı (konuşma balonu kesilmeyecek genişlikte)
        restaurantPanel.setOpaque(false);
        restaurantPanel.setBounds(10, 25, 600, 305);

        // Orta pizza hazırlama tezgahı ve alt malzeme tepsisi
        pizzaPanel.setOpaque(false);
        pizzaPanel.setBounds(295, 175, 665, 510);

        // Sağ fırın ve servis butonları alanı
        ovenPanel.setOpaque(false);
        ovenPanel.setBounds(955, 220, 260, 465);

        // Sağ üst SCORE | TIME LEFT dijital tabelası
        JPanel topHudBoard = createTopScoreBoard();
        topHudBoard.setBounds(895, 22, 415, 110);
        
        // Sağ üst Pause / Resume butonu
        pauseButton = new JButton("PAUSE");
        pauseButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        pauseButton.setBackground(new Color(230, 138, 30));
        pauseButton.setForeground(Color.WHITE);
        pauseButton.setFocusPainted(false);
        pauseButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        pauseButton.setBounds(785, 22, 95, 42);
        pauseButton.addActionListener(e -> togglePause());

        connectPanels();

        // Katman sırası: Arka plan -> Pizza/Fırın -> Müşteri Balonu -> Skor Tabelası
        layeredPane.add(restaurantPanel, Integer.valueOf(100));
        layeredPane.add(pizzaPanel, Integer.valueOf(150));
        layeredPane.add(ovenPanel, Integer.valueOf(160));
        layeredPane.add(topHudBoard, Integer.valueOf(210));
        hudDayLabel = new JLabel("DAY 1 / " + ScoreManager.MAX_DAYS, SwingConstants.CENTER);
        hudDayLabel.setBounds(1038, 138, 130, 26);
        hudDayLabel.setOpaque(true);
        hudDayLabel.setBackground(new Color(42, 27, 20));
        hudDayLabel.setForeground(Color.WHITE);
        layeredPane.add(pauseButton, Integer.valueOf(220));
        layeredPane.add(hudDayLabel, Integer.valueOf(210));
        ////////////////////////////////////////
        layeredPane.add(catPanel, Integer.valueOf(170));

        wrapper.add(layeredPane, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createTopScoreBoard() { // score tabelasının oluşumu
        JPanel board = new JPanel(new GridLayout(1, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Koyu ahşap/çikolata zemin
                g2.setColor(new Color(42, 27, 20));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Turuncu dış çerçeve
                g2.setStroke(new BasicStroke(3f));
                g2.setColor(new Color(230, 138, 30));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);

                // Ortadaki dikey ayraç çizgisi
                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(new Color(120, 88, 70));
                g2.drawLine(getWidth() / 2, 16, getWidth() / 2, getHeight() - 16);

                g2.dispose();
            }
        };
        board.setOpaque(false);

        // Sol kutu: SCORE
        JPanel scoreCol = new JPanel(new GridLayout(2, 1, 0, 2));
        scoreCol.setOpaque(false);
        scoreCol.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));

        JLabel scoreTitle = new JLabel("SCORE", SwingConstants.CENTER);
        scoreTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        scoreTitle.setForeground(new Color(245, 195, 68));

        hudScoreValueLabel = new JLabel("0 pts", SwingConstants.CENTER);
        hudScoreValueLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        hudScoreValueLabel.setForeground(Color.WHITE);

        scoreCol.add(scoreTitle);
        scoreCol.add(hudScoreValueLabel);

        // Sağ kutu: TIME LEFT
        JPanel timeCol = new JPanel(new GridLayout(2, 1, 0, 2));
        timeCol.setOpaque(false);
        timeCol.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));

        JLabel timeTitle = new JLabel("TIME LEFT", SwingConstants.CENTER);
        timeTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        timeTitle.setForeground(new Color(135, 210, 115));

        hudTimeValueLabel = new JLabel("02:00", SwingConstants.CENTER);
        hudTimeValueLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        hudTimeValueLabel.setForeground(Color.WHITE);

        timeCol.add(timeTitle);
        timeCol.add(hudTimeValueLabel);

        board.add(scoreCol);
        board.add(timeCol);
        return board;
    }

    // Sağ üstteki skor tabelasını günceller
    private void updateHudScore(int score) {
        restaurantPanel.updateScore(score);
        if (hudScoreValueLabel != null) {
            hudScoreValueLabel.setText(score + " pts");
        }
    }

    // Kalan süreyi MM:SS formatında yazar; son 20 saniyede kırmızıya döner
    private void updateHudClockText() {
        if (hudTimeValueLabel == null) {
            return;
        }
        int mins = remainingGameSeconds / 60;
        int secs = remainingGameSeconds % 60;
        hudTimeValueLabel.setText(String.format("%02d:%02d", mins, secs));
        if (remainingGameSeconds <= 20) {
            hudTimeValueLabel.setForeground(new Color(255, 105, 97));
        } else {
            hudTimeValueLabel.setForeground(Color.WHITE);
        }
    }

    private void connectPanels() { // pizzapanelden çıkan pizzayı ovenpanele ordan da değerlendirme metotuna bağlar
        pizzaPanel.setSendToOvenListener(preparedPizza -> {
            boolean loaded = ovenPanel.loadPizzaIntoOven(preparedPizza);
            if (loaded) {
                pizzaPanel.setPizza(new Pizza());
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Oven is full! Serve the current pizza first.",
                        "Oven Busy",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });

        ovenPanel.setServePizzaListener(this::evaluateAndServePizza); //metot referansı

        // Zil çalındığında sipariş gizliyse -5 puan ceza kesip geçici olarak tekrar gösterir
        restaurantPanel.setBellRingListener(() -> {
            if (currentOrder != null && restaurantPanel.isOrderHidden()) {
                if (!isPaused && currentOrder != null && restaurantPanel.isOrderHidden()) {
                scoreManager.applyPeekPenalty();
                updateHudScore(scoreManager.getScore());
                restaurantPanel.peekOrderTemporarily();
                } 
            }
        });
        
        catPanel.setCatClickListener(() -> {
            Pizza current = pizzaPanel.getPizza();
            if (current == null) {
                return;
            }
            if (current.getToppings().isEmpty() && !current.hasSauce() && !current.hasChocolateSauce()) {
                return;
            }
            current.clear();
            pizzaPanel.repaint();
            catPanel.feed();
            scoreManager.addFedToCat();
        });

        // "Feed Cat" butonuna basılınca aynı besleme işlemini yapar
        pizzaPanel.setFeedCatListener(current -> {
            if (current == null) {
                return;
            }
            if (current.getToppings().isEmpty() && !current.hasSauce() && !current.hasChocolateSauce()) {
                return;
            }
            current.clear();
            pizzaPanel.repaint();
            catPanel.feed();
            scoreManager.addFedToCat();
        });
    }

    private void initPatienceTimer() { // müşteri sabrını (1.8 sn azalan) ve vardiya süresini(2 dk-1 sn azalan) yönetir
        patienceTimer = new Timer(1800, e -> {
            if (currentOrder == null) {
                return;
            }
            currentOrder.getCustomer().decreasePatience(1);
            restaurantPanel.updateOrderView(currentOrder);

            if (currentOrder.getCustomer().isPatienceExpired()) {
                patienceTimer.stop();
                if (changeMindTimer != null) {
                    changeMindTimer.stop();
                }
                scoreManager.addWrongOrder();
                updateHudScore(scoreManager.getScore());

                showRoundResult(currentOrder.getCustomer().getName() + "Left! (-20 pts)");
            }
        });
    }

    // Müşterinin siparişi verdikten sonra fikrini değiştirme mekanizması
    private void scheduleChangeOfMind(Order order) {
        if (changeMindTimer != null) {
            changeMindTimer.stop();
        }

        if (random.nextDouble() > 0.20) { // yüzde 20 olasılıkla değişir
            return;
        }

        int delayMs = 2500 + random.nextInt(1500); // 2.5 - 4 sn arasında değişebilir
        changeMindTimer = new Timer(delayMs, e -> {
            if (currentOrder == null || currentOrder != order || order.hasChangedMind()) {
                return;
            }

            // Taban katmanı olmayan (üst malzeme) mevcut içerikleri topla
            List<Ingredient> toppings = new ArrayList<>();
            for (Ingredient ing : order.getRequiredIngredients()) {
                if (!ing.isBaseLayer()) {
                    toppings.add(ing);
                }
            }
            if (toppings.isEmpty()) {
                return;
            }

            Ingredient oldIng = toppings.get(random.nextInt(toppings.size()));

            // Siparişte olmayan başka bir üst malzeme seç
            List<Ingredient> candidates = new ArrayList<>();
            for (Ingredient ing : Ingredient.values()) {
                if (!ing.isBaseLayer() && ing != oldIng && !order.getRequiredIngredients().contains(ing)) {
                    candidates.add(ing);
                }
            }
            if (candidates.isEmpty()) {
                return;
            }

            Ingredient newIng = candidates.get(random.nextInt(candidates.size()));
            if (order.replaceIngredient(oldIng, newIng)) {
                restaurantPanel.updateOrderView(order);
            }
        });
        changeMindTimer.setRepeats(false); // Her müşteride yalnızca bir kez çalışır
        changeMindTimer.start();
    }

    // 1 saniyede bir vardiya süresini azaltan zamanlayıcı
    private void initGameClockTimer() {
        gameClockTimer = new Timer(1000, e -> {
            if (remainingGameSeconds > 0) {
                remainingGameSeconds--;
                updateHudClockText();
            } else {
                gameClockTimer.stop();
                patienceTimer.stop();
                if (currentOrder != null) {
                    scoreManager.addWrongOrder();
                    updateHudScore(scoreManager.getScore());
                }
                JOptionPane.showMessageDialog(
                        this,
                        "Time is up! Let's check your final score.",
                        "Shift Ended",
                        JOptionPane.INFORMATION_MESSAGE
                );
                finishGame();
            }
        });
    }
    private void togglePause() {
        if (currentOrder == null || shiftFinished) {
            return;
        }
        isPaused = !isPaused;


        if (isPaused) {
            gameClockTimer.stop();
            patienceTimer.stop();
            restaurantPanel.pauseMemoryTimer();
            pauseButton.setText("RESUME");
            pauseButton.setBackground(new Color(42, 157, 78));
            pizzaPanel.setEnabled(false);
            ovenPanel.setEnabled(false);

            JOptionPane.showMessageDialog(
                    this,
                    "Game Paused!\nClick OK or press RESUME to continue.",
                    "Paused",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            gameClockTimer.start();
            patienceTimer.start();
            restaurantPanel.resumeMemoryTimer();
            pauseButton.setText("PAUSE");
            pauseButton.setBackground(new Color(230, 138, 30));
            pizzaPanel.setEnabled(true);
            ovenPanel.setEnabled(true);
        }
    }
    public void startNewGame() { //oyunu yeniden başlatır 

   

        scoreManager.reset();
        customerCounter = 0;
        shiftFinished = false;
        isPaused = false;
        if (pauseButton != null) {
            pauseButton.setText("PAUSE");
            pauseButton.setBackground(new Color(230, 138, 30));
        }
        remainingGameSeconds = GAME_DURATION_SECONDS;
        updateHudClockText();

        if (ovenPanel.getOven().hasPizza()) {
            ovenPanel.getOven().removePizza();
            ovenPanel.repaint();
        }
        pizzaPanel.setPizza(new Pizza());
        updateHudScore(0);

        cardLayout.show(rootContainer, GAME_CARD);
        gameClockTimer.start();
        advanceToNextCustomer();
    }

    private void advanceToNextCustomer() { // max 5 müşteriye kadar random sipariş üretir
        if (customerCounter >= MAX_CUSTOMERS) {
            finishGame();
            return;
        }
        customerCounter++;
        hudDayLabel.setText("DAY " + scoreManager.getCurrentDay() + " / " + ScoreManager.MAX_DAYS);
        currentOrder = Order.createRandomOrder(random, customerCounter);
        restaurantPanel.updateOrderView(currentOrder);
        patienceTimer.start();
        scheduleChangeOfMind(currentOrder);
    }

    private void evaluateAndServePizza(Pizza bakedPizza) { // servis edilen pizzayı siparişle kıyaslar
        if (currentOrder == null || bakedPizza == null) {
            return;
        }
        patienceTimer.stop();
        if (changeMindTimer != null) {
            changeMindTimer.stop();
        }

        boolean correct = currentOrder.isOrderCorrect(bakedPizza);
        String roundTitle;
        if (correct) {
            int remainingPatience = currentOrder.getCustomer().getCurrentPatience();
            boolean isVip = currentOrder.getCustomer().isVip();
            scoreManager.addCorrectOrder(remainingPatience, isVip);
            updateHudScore(scoreManager.getScore());
            String vipText = isVip ? "<br><span style='color:#D48806; font-size:13px;'>★ SANTA VIP 2X BONUS! ★</span>" : "";
            ////////////////////////
            
            roundTitle = "<html><center>Great Job! Order Matched! (" + bakedPizza.getBakeStatus().getLabel() + ")" + vipText + "</center></html>";

          
            /////////////////////////
        } else {
            scoreManager.addWrongOrder();
            updateHudScore(scoreManager.getScore());
            roundTitle = "Wrong Recipe or Bake! (" + bakedPizza.getBakeStatus().getLabel() + ")";
        }
        scoreManager.recordOrder(currentOrder.getPizzaName(), correct);

        showRoundResult(roundTitle);
    }

    // Tur/gün/oyun sonu durumuna göre ResultPanel'i ayarlar ve gösterir
    private void showRoundResult(String roundTitle) {
        if (gameClockTimer != null) {
            gameClockTimer.stop();
        }
        if (changeMindTimer != null) {
            changeMindTimer.stop();
        }
        if (ovenPanel.getOven().hasPizza()) {
            ovenPanel.getOven().removePizza();
            ovenPanel.repaint();
        }
        pizzaPanel.setPizza(new Pizza());

        resultPanel.updateResultView(scoreManager);
        if (customerCounter >= MAX_CUSTOMERS) {
            if (!scoreManager.isAllDaysCompleted()) {
                shiftFinished = false;
                currentOrder = null;
                scoreManager.advanceDay();
                customerCounter = 0;
                remainingGameSeconds = GAME_DURATION_SECONDS;
                updateHudClockText();
                resultPanel.setRoundMode("Day " + (scoreManager.getCurrentDay() - 1) + " Complete!", "Start Day " + scoreManager.getCurrentDay());
                resultPanel.hideFiveDayReport();
            } else {
                shiftFinished = true;
                currentOrder = null;
                resultPanel.setRoundMode("5-Day Shift Complete!", "Play Again");
                resultPanel.showFiveDayReport(scoreManager);
            }
        } else {
            shiftFinished = false;
            resultPanel.setRoundMode(roundTitle, "Next Customer");
            resultPanel.hideFiveDayReport();
        }
        cardLayout.show(rootContainer, RESULT_CARD);
    }

    // Süre dolduğunda tüm zamanlayıcıları durdurup final raporunu gösterir
    private void finishGame() {
        patienceTimer.stop();
        if (changeMindTimer != null) {
            changeMindTimer.stop();
        }
        if (gameClockTimer != null) {
            gameClockTimer.stop();
        }
        if (ovenPanel.getOven().hasPizza()) {
            ovenPanel.getOven().removePizza();
            ovenPanel.repaint();
        }
        pizzaPanel.setPizza(new Pizza());

        shiftFinished = true;
        currentOrder = null;
        resultPanel.updateResultView(scoreManager);
        resultPanel.setRoundMode("New Year Shift Complete!", "Play Again");
        resultPanel.showFiveDayReport(scoreManager);
        cardLayout.show(rootContainer, RESULT_CARD);
    }

    /**
     * - Taslaktaki bütünleşik mutfak duvarı (fayans + yılbaşı ışıkları) ve tek
     * parça ahşap tezgâh arka planı.
     */
    private static class KitchenBackgroundPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int counterTopY = 395; // Tezgâhın başlangıç yüksekliği

            // 1. Üst Krem Fayans Duvar
            g2.setColor(new Color(245, 236, 220));
            g2.fillRect(0, 0, w, counterTopY);

            g2.setColor(new Color(228, 215, 194));
            g2.setStroke(new BasicStroke(1.2f));
            int tileSize = 68;
            for (int x = 0; x < w; x += tileSize) {
                g2.drawLine(x, 0, x, counterTopY);
            }
            for (int y = 0; y < counterTopY; y += tileSize) {
                g2.drawLine(0, y, w, y);
            }

            // 2. Sol Üstte Yılbaşı Süs Işıkları (Taslaktaki gibi)
            g2.setColor(new Color(45, 95, 55));
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawLine(18, 14, w - 18, 14);
            Color[] bulbColors = {
                new Color(220, 53, 69),
                new Color(255, 193, 7),
                new Color(40, 167, 69),
                new Color(23, 162, 184)
            };
            for (int bx = 48; bx < w - 30; bx += 68) {
                g2.setColor(bulbColors[(bx / 68) % bulbColors.length]);
                g2.fillOval(bx - 5, 14, 10, 13);
            }

            // 3. Alt Tek Parça Ahşap Tezgâh
            g2.setColor(new Color(110, 68, 36));
            g2.fillRect(0, counterTopY, w, 16); // Tezgâh üst kenar çıtası

            g2.setColor(new Color(142, 92, 52));
            g2.fillRect(0, counterTopY + 16, w, h - (counterTopY + 16));

            // Yatay ahşap tahta çizgileri
            g2.setColor(new Color(118, 74, 40));
            g2.setStroke(new BasicStroke(1.5f));
            for (int y = counterTopY + 56; y < h; y += 44) {
                g2.drawLine(0, y, w, y);
            }

            g2.dispose();
        }
    }
}
