package ui;

import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.swing.*;

// Oyunun açılış ekranını (başlık, butonlar, kar yağışı, yılbaşı ışıkları ve ağaç) çizen panel
public class MenuPanel extends JPanel {

    public interface StartGameListener { // oyuna başla butonuna basıldığında GameFrame e haber vermek için arayüz
        void onStartGame();
    }

    private StartGameListener startGameListener;
    private final Point[] snowflakes; // ekranda yağacak 65 kar tanesinin x ve y koordinatlarını tutan dizi
    private final int[] snowSpeeds; // her kar tanesinin düşme hızı (derinlik hissi için farklı hızlarda)
    private final int[] snowSizes; // her kar tanesinin boyutu
    private final Random random;
    private boolean lightsPhase = false; // yılbaşı ışıklarının sırayla yanıp sönmesini sağlayan durum değişkeni
    private Timer lightsTimer; // ışıkları 550 ms'de bir değiştiren zamanlayıcı
    private Timer snowTimer; // kar yağışı animasyonunu 35 ms'de bir güncelleyen zamanlayıcı

    // Menü bileşenlerini, buton olaylarını ve animasyon zamanlayıcılarını kurar
    public MenuPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS)); // başlık ve butonları yukarıdan aşağıya tek sütunda dizmek için BoxLayout kullandım
        setPreferredSize(new Dimension(1240, 700));
        
        random = new Random();
        snowflakes = new Point[65];
        snowSpeeds = new int[65];
        snowSizes = new int[65];

        for (int i = 0; i < snowflakes.length; i++) { // başlangıçta kar tanelerini ekranın rastgele yerlerine dağıtıyoruz
            snowflakes[i] = new Point(random.nextInt(1240), random.nextInt(700));
            snowSpeeds[i] = 1 + random.nextInt(3); // 1 ile 3 piksel arası hız atadık
            snowSizes[i] = 4 + random.nextInt(4);
        }

        JLabel titleLabel = createTitleLabel("PIZZA RESTAURANT SIMULATION");
        JLabel subtitleLabel = createHolidayBadgeLabel(" Holiday Special Edition  •  Bake fast, serve fresh, spread joy! ");
        
        JButton startButton = createMenuButton("START GAME", new Color(27, 115, 58));
        JButton howToPlayButton = createMenuButton("HOW TO PLAY", new Color(185, 35, 45));
        JButton exitButton = createMenuButton("EXIT", new Color(120, 42, 42));

        startButton.addActionListener(e -> { // start butonuna tıklanınca listener üzerinden oyun ekranına geçişi tetikle
            if (startGameListener != null) {
                startGameListener.onStartGame();
            }
        });

        howToPlayButton.addActionListener(e -> { // nasıl oynanır butonuna basılınca oyun kurallarını açılır pencerede göster
            String rules = "1. Select sauce, cheese, and toppings from the bottom tray.\n"
                    + "2. Left-click on the dough to place ingredients (Right-click to undo).\n"
                    + "3. Click 'Send to Oven ->' and bake until the needle hits the green IDEAL zone (5s - 9s).\n"
                    + "4. Click 'SERVE PIZZA TO CUSTOMER' before it burns!";
            JOptionPane.showMessageDialog(
                    this,
                    rules,
                    "How To Play",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        exitButton.addActionListener(e -> System.exit(0)); // çıkış butonuna basılınca uygulamayı tamamen kapat

        add(Box.createVerticalGlue()); // üst ve alta esnek boşluk koyarak menüyü dikeyde tam ortaya hizaladık
        add(titleLabel);
        add(Box.createVerticalStrut(14)); // bileşenler arasına sabit dikey boşluk ekledik
        add(subtitleLabel);
        add(Box.createVerticalStrut(46));
        add(startButton);
        add(Box.createVerticalStrut(18));
        add(howToPlayButton);
        add(Box.createVerticalStrut(18));
        add(exitButton);
        add(Box.createVerticalGlue());
        
        lightsTimer = new Timer(550, e -> { // ışıkların yanma sırasını tersine çevirip ekranı yeniden çizdir
            lightsPhase = !lightsPhase;
            repaint();
        });
        lightsTimer.start();

        snowTimer = new Timer(35, e -> { // kar tanelerini aşağı kaydırıp ekranı yeniden çizdir
            updateSnowflakes();
            repaint();
        });
        snowTimer.start();
    }

    private void updateSnowflakes() { // her karede kar tanelerinin y koordinatını hızları kadar aşağı indirir
        int w = getWidth() > 0 ? getWidth() : 1240;
        int h = getHeight() > 0 ? getHeight() : 700;

        for (int i = 0; i < snowflakes.length; i++) {
            snowflakes[i].y += snowSpeeds[i];
            if (snowflakes[i].y > h) { // ekranın en altına inen kar tanesini tekrar en üstten rastgele bir x noktasından başlat
                snowflakes[i].y = -10;
                snowflakes[i].x = random.nextInt(w);
            }
        }
    }
    
    private JLabel createTitleLabel(String text) { // ana başlığa gölge ve altın sarısı katmanlı yazı efekti veren özel JLabel
        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); // yazı kenarlarını pürüzsüzleştir
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics(); // metni yatayda tam ortalamak için piksel genişliğini ölçtük
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = fm.getAscent();

                g2.setColor(new Color(140, 22, 32, 200)); // en alttaki koyu kırmızı derinlik gölgesi
                g2.drawString(getText(), x + 4, y + 4);
                
                g2.setColor(new Color(255, 215, 90));
                g2.drawString(getText(), x + 2, y + 2);

                g2.setColor(new Color(255, 215, 90)); // ön plandaki parlak altın sarısı ana yazı
                g2.drawString(getText(), x, y);
                g2.dispose(); // oluşturduğumuz grafik kopyasını bellekten temizle
            }
        };
        label.setFont(new Font("Georgia", Font.BOLD, 50));
        label.setForeground(new Color(255, 250, 235));
        label.setAlignmentX(Component.CENTER_ALIGNMENT); // BoxLayout içinde yatayda ortalamak için gerekli
        return label;
    }

    private JLabel createHolidayBadgeLabel(String text) { // alt başlık için yuvarlatılmış köşeli yılbaşı rozeti tasarımı
        JLabel badge = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(15, 38, 30, 185)); // yarı saydam koyu yeşil arka plan kutusu
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);

                g2.setColor(new Color(255, 215, 100, 210)); // altın rengi dış çerçeve çizgisi
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 24, 24);

                g2.dispose();
                super.paintComponent(g); // arka planı çizdikten sonra üstüne JLabel'in kendi yazısını çizdiriyoruz
            }
        };
        badge.setFont(new Font("Monotype Corsiva", Font.BOLD | Font.ITALIC, 24));
        badge.setForeground(new Color(255, 228, 130));
        badge.setBorder(BorderFactory.createEmptyBorder(6, 22, 6, 22)); // yazının çerçeveye yapışmaması için iç boşluk
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);
        return badge;
    }
    
    private JButton createMenuButton(String text, Color baseColor) { // ana menüdeki standart boyutlu ve altın çerçeveli butonları üreten metot
        JButton btn = new JButton(text);
        btn.setFont(new Font("Georgia", Font.BOLD, 16));
        btn.setForeground(Color.WHITE);
        btn.setBackground(baseColor);
        btn.setFocusPainted(false); // tıklanınca çıkan varsayılan odak çerçevesini kapattık
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); // üzerine gelince fare imleci el şeklinde olacak
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(250, 52)); // BoxLayout butonları genişletmesin diye max boyutu sabitledik
        btn.setPreferredSize(new Dimension(250, 52));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 215, 100), 2), // dış altın kenarlık
                BorderFactory.createEmptyBorder(8, 20, 8, 20) // iç dolgu boşluğu
        ));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { // fare butonun üzerine gelince rengi biraz parlat (hover efekti)
                btn.setBackground(baseColor.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) { // fare ayrılınca orijinal rengine geri döndür
                btn.setBackground(baseColor);
            }
        });

        return btn;
    }

    // Arka plan gradyanını, karlı zemini, kar tanelerini, ışıkları, ağacı ve hediye kutularını çizer
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // şekil kenarlarındaki tırtıklanmayı önler

        int w = getWidth();
        int h = getHeight();

        GradientPaint bgGrad = new GradientPaint( // yukarıdan aşağıya koyu çam yeşilinden açık tona geçişli arka plan
                0, 0, new Color(18, 48, 38),
                0, h, new Color(36, 82, 62)
        );
        g2.setPaint(bgGrad);
        g2.fillRect(0, 0, w, h);

        g2.setColor(new Color(240, 248, 255)); // ekranın en altındaki karlı zemin tepesi
        g2.fillOval(-60, h - 75, w + 120, 140);

        g2.setColor(new Color(255, 255, 255, 150)); // yarı saydam beyaz kar tanelerini çiz
        for (Point p : snowflakes) {
            int sx = p.x % Math.max(1, w);
            int sy = p.y % Math.max(1, h);
            g2.fillOval(sx, sy, 6, 6);
        }

        drawStringLights(g2, w, lightsPhase); // en üstte asılı yılbaşı ışıkları
        drawChristmasTree(g2, 165, h - 42, 1.35); // sol alt köşedeki süslü yılbaşı ağacı
        drawGiftBoxes(g2, w - 210, h - 45); // sağ alt köşedeki hediye paketleri

        g2.dispose();
    }

    public static void drawStringLights(Graphics2D g2, int width, boolean phase) { // static yaptım çünkü RestaurantPanel de üst duvarda bu ışıkları kullanabilir
        g2.setColor(new Color(25, 35, 28)); // ışıkların asılı olduğu sarkık siyah kablo çizgisi
        g2.setStroke(new BasicStroke(2.5f));

        int spacing = 48;
        for (int x = 0; x < width; x += spacing) {
            g2.drawArc(x, -12, spacing, 34, 180, 180); // her 48 pikselde bir yarım yay şeklinde kablo çiz
        }

        Color[] bulbColors = {
            new Color(235, 50, 50),
            new Color(255, 210, 40),
            new Color(55, 185, 255),
            new Color(70, 215, 95)
        };

        int index = 0;
        for (int x = spacing / 2; x < width; x += spacing) {
            Color c = bulbColors[(index + (phase ? 1 : 0)) % bulbColors.length]; // phase değiştikçe renkleri bir kaydırarak yanıp sönme efekti veriyoruz
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 85)); // ampul etrafındaki yarı saydam parlama halesi (glow)
            g2.fillOval(x - 11, 14, 22, 24);
            g2.setColor(c); // ampulün kendi parlak gövdesi
            g2.fillOval(x - 6, 18, 12, 16);
            index++;
        }
    }

    public static void drawChristmasTree(Graphics2D g2, int baseX, int baseY, double scale) { // üç katmanlı yılbaşı ağacı çizen yardımcı metot
        Graphics2D tg = (Graphics2D) g2.create(); // koordinat kaydırma ve ölçekleme diğer çizimleri bozmasın diye izole kopya aldık
        tg.translate(baseX, baseY); // ağacın taban merkezini (0,0) noktası yaptık
        tg.scale(scale, scale);

        tg.setColor(new Color(92, 56, 32)); // ağacın kahverengi gövdesi
        tg.fillRect(-14, -36, 28, 36);

        int[][] tiers = { // alttan üste doğru daralan 3 üçgen yaprak katmanının köşe koordinatları
            {-78, -32, 78, -32, 0, -115},
            {-64, -85, 64, -85, 0, -162},
            {-48, -135, 48, -135, 0, -205}
        };
        Color[] greens = {
            new Color(24, 96, 48),
            new Color(32, 118, 58),
            new Color(42, 138, 68)
        };

        for (int i = 0; i < tiers.length; i++) { // her üçgen katmanı Polygon ile oluşturup boyuyoruz
            Polygon poly = new Polygon(
                    new int[]{tiers[i][0], tiers[i][2], tiers[i][4]},
                    new int[]{tiers[i][1], tiers[i][3], tiers[i][5]},
                    3
            );
            tg.setColor(greens[i]);
            tg.fill(poly);
        }

        Color[] ornaments = { // ağaç üzerindeki renkli yılbaşı süs topları
            new Color(235, 48, 48),
            new Color(255, 215, 50),
            new Color(65, 175, 255),
            new Color(255, 105, 180)
        };
        int[][] coords = {
            {-36, -50}, {28, -48}, {0, -68},
            {-26, -102}, {24, -98}, {-8, -122},
            {-16, -152}, {15, -148}, {0, -172}
        };
        for (int i = 0; i < coords.length; i++) {
            tg.setColor(ornaments[i % ornaments.length]);
            tg.fillOval(coords[i][0] - 6, coords[i][1] - 6, 12, 12);
        }

        tg.setColor(new Color(255, 215, 40)); // ağacın en tepesindeki altın süs
        tg.fillOval(-11, -220, 22, 22);
        tg.dispose();
    }

    private void drawGiftBoxes(Graphics2D g2, int x, int y) { // sağ alt köşeye kurdeleli iki hediye kutusu çizer
        g2.setColor(new Color(198, 40, 40)); // büyük kırmızı hediye kutusu
        g2.fillRoundRect(x, y - 54, 62, 54, 8, 8);
        g2.setColor(new Color(255, 215, 64)); // sarı dikey ve yatay kurdele şeritleri
        g2.fillRect(x + 26, y - 54, 10, 54);
        g2.fillRect(x, y - 32, 62, 10);

        g2.setColor(new Color(34, 130, 68)); // yanındaki küçük yeşil hediye kutusu
        g2.fillRoundRect(x + 74, y - 40, 48, 40, 8, 8);
        g2.setColor(new Color(235, 65, 65)); // kırmızı kurdele şeritleri
        g2.fillRect(x + 94, y - 40, 8, 40);
        g2.fillRect(x + 74, y - 24, 48, 8);
    }
    
    public void setStartGameListener(StartGameListener listener) { // oyunu başlatma dinleyicisini dışarıdan bağlamak için setter
        this.startGameListener = listener;
    }
}
