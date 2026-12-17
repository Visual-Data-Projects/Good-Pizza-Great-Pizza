package ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.*;
import model.Ingredient;
import model.Pizza;
import model.Pizza.PlacedTopping;

public class PizzaPanel extends JPanel {

    public interface SendToOvenListener { // pizzayı fırına gönder butonuna basıldığında diğer panellere haber vermek için arayüz
        void onSendToOven(Pizza pizza);
    }
    
    public interface FeedCatListener {
        void onFeedCat(Pizza pizza);
    }

    private static final int PIZZA_RADIUS = 115;
    private static final int SAUCE_RADIUS = 98; 
    private static final int CHEESE_RADIUS = 95; 
    private static final int TOPPING_LIMIT_RADIUS = 88; // malzemelerin kenarlardan taşmaması için eklenebileceği max mesafe

    private Pizza currentPizza; 
    private Ingredient selectedIngredient; 
    private Point hoverPoint; // javada hazır bulunan ekrandaki x y koordinatlarını tek nesnede tutan class
    private int pizzaCenterX; 
    private int pizzaCenterY;

    private final Map<Ingredient, JButton> ingredientButtons; // her malzeme enumuna karşılık gelen butonu tutan tablo (seçili olanı çerçevelemek için)
    private SendToOvenListener sendToOvenListener;
    private FeedCatListener feedCatListener;

    public PizzaPanel() { 
        this.currentPizza = new Pizza(); 
        this.selectedIngredient = Ingredient.TOMATO_SAUCE; 
        this.ingredientButtons = new EnumMap<>(Ingredient.class); // hashmap yerine enummap kullandım çünkü keyler Ingredient enum tipinde

        setLayout(new BorderLayout()); // butonları en alta sabitlemek için BorderLayout kullandım
        setPreferredSize(new Dimension(820, 620));
        setOpaque(false);
        
        initControls(); 
        initMouseInteractions(); 
        updateSelectedButtonHighlight(); 
    }

    private void initControls() {
        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.setOpaque(false); // arka planı şeffaf yaptım ki alttaki ahşap tezgâh çizimi görünsün
        bottomContainer.setBorder(BorderFactory.createEmptyBorder(8, 12, 14, 12)); // kenarlardan biraz iç boşluk bıraktım

        JPanel trayPanel = new JPanel(new GridLayout(2,5,5,5)); // malzemeleri yan yana ortalayarak dizen tepsi paneli
        trayPanel.setBackground(new Color(62, 39, 35, 230)); 
        trayPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(141, 110, 99), 2), // dış çerçeve çizgisi
                BorderFactory.createEmptyBorder(6,8,6,8) // iç dolgu boşluğu
        ));

        for (Ingredient ing : Ingredient.values()) { 
            JButton btn = createIngredientButton(ing);
            ingredientButtons.put(ing, btn); // daha sonra seçili olanı bulabilmek için map'e kaydettik
            trayPanel.add(btn); 
        }

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 6)); // geri al çöpe at ve fırına gönder butonları için üst satır
        actionPanel.setOpaque(false); 

        JButton undoBtn = createActionButton("Undo Last Ing", new Color(245, 124, 0));
        undoBtn.addActionListener(e -> { 
            if (currentPizza.removeLastIngredient()) {
                repaint(); 
            }
        });

        JButton clearBtn = createActionButton("Feed Cat", new Color(198, 40, 40));
        clearBtn.addActionListener(e -> {
            if (feedCatListener != null) {
                feedCatListener.onFeedCat(currentPizza);
            } else {
                currentPizza.clear();
                repaint();
            }
        });

        JButton ovenBtn = createActionButton("Send to Oven ->", new Color(46, 125, 50));
        ovenBtn.addActionListener(e -> { 
            if (sendToOvenListener != null) {
                sendToOvenListener.onSendToOven(currentPizza);
            }
        });

        actionPanel.add(undoBtn);
        actionPanel.add(clearBtn);
        actionPanel.add(ovenBtn);

        bottomContainer.add(actionPanel, BorderLayout.NORTH); // aksiyon butonları alt kutunun üstünde
        bottomContainer.add(trayPanel, BorderLayout.CENTER); // malzeme tepsisi alt kutunun merkezinde
        add(bottomContainer, BorderLayout.SOUTH); // tüm alt kutuyu ekranın en altına yerleştirdik
    }

    private JButton createIngredientButton(Ingredient ing) {
        JButton btn = new JButton(ing.getDisplayName());
        btn.setFont(new Font("SansSerif", Font.BOLD, 11)); 
        btn.setMargin(new Insets(2, 2, 2, 2)); 
        btn.setForeground(Color.WHITE); 
        btn.setBackground(ing.getBaseColor().darker()); 
        btn.setFocusPainted(false); 
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); // üzerine gelince fare imleci el şeklinde olucak
        btn.setPreferredSize(new Dimension(112, 30));
        btn.addActionListener(e -> { 
            selectedIngredient = ing;
            updateSelectedButtonHighlight(); 
            repaint(); 
        });
        return btn;
    }

    private JButton createActionButton(String text, Color bg) { // alt-orta kısımdaki büyük kontrol butonlarını üreten yardımcı metot
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(145, 36));
        return btn;
    }

    private void updateSelectedButtonHighlight() { // hangi malzeme seçiliyse onun butonuna sarı çerçeve çizer
        for (Map.Entry<Ingredient, JButton> entry : ingredientButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey() == selectedIngredient) {
                btn.setBorder(BorderFactory.createLineBorder(new Color(255, 238, 88), 3)); // seçili olana kalın sarı kenarlık
            } else {
                btn.setBorder(BorderFactory.createLineBorder(new Color(215, 204, 200), 1)); // diğerlerine ince gri kenarlık
            }
        }
    }

    private void initMouseInteractions() {
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) { // fare hareket ettikçe anlık koordinatı kaydet (hayalet önizleme için)
                hoverPoint = e.getPoint();
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) { // fare panel dışına çıkınca önizlemeyi gizle
                hoverPoint = null;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON3) { // sağ tık yapılırsa son eklenen malzemeyi geri al
                    if (currentPizza.removeLastIngredient()) {
                        repaint();
                    }
                    return;
                }

                if (e.getButton() == MouseEvent.BUTTON1 && selectedIngredient != null) { // sol tık yapılırsa malzeme ekle
                    int dx = e.getX() - pizzaCenterX; 
                    int dy = e.getY() - pizzaCenterY; 
                    double distance = Math.hypot(dx, dy); // pisagor teoremiyle merkeze olan kuş uçuşu mesafe

                    if (selectedIngredient.isBaseLayer() && distance <= PIZZA_RADIUS - 15) { 
                        currentPizza.addIngredient(selectedIngredient, dx, dy);
                        repaint();
                    } else if (!selectedIngredient.isBaseLayer() && distance <= TOPPING_LIMIT_RADIUS) { 
                        currentPizza.addIngredient(selectedIngredient, dx, dy);
                        repaint();
                    }
                }
            }
        };

        addMouseListener(adapter); 
        addMouseMotionListener(adapter); 
    }

    @Override
    protected void paintComponent(Graphics g) { 
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create(); 
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // daire kenarlarındaki tırtıklanmayı önler
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY); // yüksek çizim kalitesi ayarı

        pizzaCenterX = getWidth() / 2; 
        pizzaCenterY = (getHeight() - 135) / 2; 

        //drawWoodenCounter(g2); // 1. katman: ahşap tezgâh arka planı
        drawHeaderBanner(g2); // 2. katman: seçili malzeme bilgi kutusu
        drawPizzaPan(g2, pizzaCenterX, pizzaCenterY); // 3. katman: metal pizza tepsisi
        drawPizzaDough(g2, pizzaCenterX, pizzaCenterY, currentPizza); // 4. katman: pizza hamuru

        if (currentPizza.hasSauce()) { 
            drawTomatoSauce(g2, pizzaCenterX, pizzaCenterY, currentPizza);
        }
        if (currentPizza.hasChocolateSauce()) {
            drawChocolateSauce(g2, pizzaCenterX, pizzaCenterY, currentPizza);
        }
        if (currentPizza.hasCheese()) { 
            drawCheeseLayer(g2, pizzaCenterX, pizzaCenterY, currentPizza);
        }

        for (PlacedTopping topping : currentPizza.getToppings()) { 
            int absX = pizzaCenterX + topping.getX(); 
            int absY = pizzaCenterY + topping.getY(); 
            drawSingleTopping(g2, topping.getIngredient(), absX, absY, topping.getRotationAngle(), 1.0f);
        }

        drawHoverPreview(g2); // en üst katman: fare ucundaki yarı saydam malzeme önizlemesi
        g2.dispose(); // oluşturduğumuz grafik nesnesini bellekten temizle
    }

    private void drawWoodenCounter(Graphics2D g2) {
        GradientPaint woodBg = new GradientPaint( // yukarıdan aşağıya hafif koyulaşan ahşap renk geçişi
                0, 0, new Color(161, 112, 72),
                0, getHeight(), new Color(115, 73, 41)
        );
        g2.setPaint(woodBg);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(new Color(85, 50, 25, 55)); // tezgâh tahtası çizgileri için yarı saydam koyu kahve
        g2.setStroke(new BasicStroke(2f));
        for (int y = 0; y < getHeight(); y += 48) { // her 48 pikselde bir yatay ahşap birleşim çizgisi çiz
            g2.drawLine(0, y, getWidth(), y);
        }
    }

    private void drawHeaderBanner(Graphics2D g2) {
        g2.setColor(new Color(45, 28, 18, 190)); // sol üstteki yarı saydam koyu bilgi kutusu
        g2.fillRoundRect(265, 12, 290, 44, 14, 14);
        g2.setColor(new Color(255, 243, 224));
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        String activeName = selectedIngredient != null ? selectedIngredient.getDisplayName() : "None";
        g2.drawString("Selected: " + activeName, 279, 32); 
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(new Color(215, 204, 200));
        g2.drawString("Left-click to add  |  Right-click to undo", 279, 48); 
    }

    private void drawPizzaPan(Graphics2D g2, int cx, int cy) {
        int panRadius = PIZZA_RADIUS + 24; 

        g2.setColor(new Color(20, 10, 5, 110)); // tepsinin tezgâha düşen gölgesi
        g2.fillOval(cx - panRadius + 6, cy - panRadius + 10, panRadius * 2, panRadius * 2);

        RadialGradientPaint metalGrad = new RadialGradientPaint( // metalik parlama efekti için dairesel renk geçişi
                new Point(cx - 40, cy - 40),
                panRadius * 1.4f,
                new float[]{0.0f, 0.85f, 1.0f},
                new Color[]{new Color(210, 215, 220), new Color(155, 162, 168), new Color(105, 110, 115)}
        );
        g2.setPaint(metalGrad);
        g2.fillOval(cx - panRadius, cy - panRadius, panRadius * 2, panRadius * 2);

        g2.setColor(new Color(90, 95, 100)); // tepsinin iç kenar girinti çizgisi
        g2.setStroke(new BasicStroke(3f));
        g2.drawOval(cx - panRadius + 4, cy - panRadius + 4, (panRadius - 4) * 2, (panRadius - 4) * 2);
    }

    public static void drawPizzaDough(Graphics2D g2, int cx, int cy, Pizza pizza) { // static yaptım çünkü OvenPanel de bu metodu kullanıp pişmiş hamuru çizecek
        float bakeFactor = getBakeFactor(pizza); // pişme süresine göre 0.0 (çiğ) ile 1.0 (yanmış) arası oran

        Color rawEdge = new Color(235, 205, 155); // çiğ hamur kenarı rengi
        Color bakedEdge = new Color(198, 132, 58); // ideal pişmiş kenar rengi
        Color burntEdge = new Color(48, 34, 26); // yanmış kenar rengi

        Color rawCenter = new Color(248, 228, 185);
        Color bakedCenter = new Color(228, 178, 102);
        Color burntCenter = new Color(65, 48, 38);

        Color edgeColor = interpolateBakeColor(rawEdge, bakedEdge, burntEdge, bakeFactor); // pişme oranına göre kenar rengini hesapla
        Color centerColor = interpolateBakeColor(rawCenter, bakedCenter, burntCenter, bakeFactor); // pişme oranına göre orta rengi hesapla

        g2.setColor(new Color(40, 20, 10, 90)); // hamurun tepsiye düşen hafif gölgesi
        g2.fillOval(cx - PIZZA_RADIUS + 3, cy - PIZZA_RADIUS + 5, PIZZA_RADIUS * 2, PIZZA_RADIUS * 2);

        RadialGradientPaint crustGrad = new RadialGradientPaint( // hamurun dış kenarlarının kabarık/kızarmış görünmesi için gradyan
                new Point(cx, cy),
                PIZZA_RADIUS,
                new float[]{0.0f, 0.82f, 0.93f, 1.0f},
                new Color[]{centerColor, centerColor, edgeColor, edgeColor.darker()}
        );
        g2.setPaint(crustGrad);
        g2.fillOval(cx - PIZZA_RADIUS, cy - PIZZA_RADIUS, PIZZA_RADIUS * 2, PIZZA_RADIUS * 2);

        if (bakeFactor > 0.25f) { // pizza fırında pişmeye başladıysa kenarlara kızarma benekleri ekle
            int spotAlpha = Math.min(200, (int) (bakeFactor * 180));
            g2.setColor(new Color(75, 40, 15, spotAlpha));
            for (int i = 0; i < 18; i++) {
                double angle = (Math.PI * 2 / 18) * i + 0.2;
                int dist = PIZZA_RADIUS - 12 + (i % 3) * 3;
                int sx = cx + (int) (Math.cos(angle) * dist);
                int sy = cy + (int) (Math.sin(angle) * dist);
                g2.fillOval(sx - 5, sy - 3, 10, 6);
            }
        }
    }

    public static void drawTomatoSauce(Graphics2D g2, int cx, int cy, Pizza pizza) {
        float bakeFactor = getBakeFactor(pizza);
        Color rawSauce = new Color(205, 42, 36);
        Color bakedSauce = new Color(168, 30, 24);
        Color burntSauce = new Color(55, 20, 18);
        Color sauceColor = interpolateBakeColor(rawSauce, bakedSauce, burntSauce, bakeFactor);

        Path2D wavySauce = new Path2D.Double(); // dümdüz daire yerine elle sürülmüş gibi dalgalı sos şekli
        int points = 48;
        for (int i = 0; i <= points; i++) {
            double angle = (Math.PI * 2 * i) / points;
            double wave = Math.sin(angle * 8) * 3.5; // sinüs dalgasıyla kenarlara doğal girinti çıkıntı verdim
            double r = SAUCE_RADIUS + wave;
            double px = cx + Math.cos(angle) * r;
            double py = cy + Math.sin(angle) * r;
            if (i == 0) {
                wavySauce.moveTo(px, py);
            } else {
                wavySauce.lineTo(px, py);
            }
        }
        wavySauce.closePath();

        g2.setColor(sauceColor);
        g2.fill(wavySauce);

        g2.setColor(new Color(235, 85, 70, 90)); //sosun üzerinde kepçeyle yayılmış dairesel izler
        g2.setStroke(new BasicStroke(4f));
        g2.drawArc(cx - 95, cy - 95, 190, 190, 30, 110);
        g2.drawArc(cx - 60, cy - 60, 120, 120, 200, 120);
    }
    
    public static void drawChocolateSauce(Graphics2D g2, int cx, int cy, Pizza pizza) {
        float bakeFactor = getBakeFactor(pizza);
        Color rawChoc = new Color(82, 44, 24);
        Color bakedChoc = new Color(62, 32, 16);
        Color burntChoc = new Color(28, 16, 12);
        Color chocColor = interpolateBakeColor(rawChoc, bakedChoc, burntChoc, bakeFactor);

        Path2D wavySauce = new Path2D.Double();
        int points = 48;
        for (int i = 0; i <= points; i++) {
            double angle = (Math.PI * 2 * i) / points;
            double wave = Math.sin(angle * 8) * 3.5;
            double r = SAUCE_RADIUS + wave;
            double px = cx + Math.cos(angle) * r;
            double py = cy + Math.sin(angle) * r;
            if (i == 0) {
                wavySauce.moveTo(px, py);
            } else {
                wavySauce.lineTo(px, py);
            }
        }
        wavySauce.closePath();

        g2.setColor(chocColor);
        g2.fill(wavySauce);

        g2.setColor(new Color(125, 75, 45, 95));
        g2.setStroke(new BasicStroke(3.5f));
        g2.drawArc(cx - 75, cy - 75, 150, 150, 30, 110);
        g2.drawArc(cx - 45, cy - 45, 90, 90, 200, 120);
    }

    public static void drawCheeseLayer(Graphics2D g2, int cx, int cy, Pizza pizza) {
        float bakeFactor = getBakeFactor(pizza);
        Color rawCheese = new Color(255, 244, 178);
        Color bakedCheese = new Color(248, 206, 92);
        Color burntCheese = new Color(72, 48, 28);
        Color cheeseColor = interpolateBakeColor(rawCheese, bakedCheese, burntCheese, bakeFactor);

        Path2D meltedCheese = new Path2D.Double(); //peynirin de kenarları doğal erimiş görünsün diye dalgalı çiziyoruz
        int points = 60;
        for (int i = 0; i <= points; i++) {
            double angle = (Math.PI * 2 * i) / points;
            double wave = Math.cos(angle * 11) * 4.5 + Math.sin(angle * 5) * 2.5;
            double r = CHEESE_RADIUS + wave;
            double px = cx + Math.cos(angle) * r;
            double py = cy + Math.sin(angle) * r;
            if (i == 0) {
                meltedCheese.moveTo(px, py);
            } else {
                meltedCheese.lineTo(px, py);
            }
        }
        meltedCheese.closePath();

        g2.setColor(cheeseColor);
        g2.fill(meltedCheese);

        if (bakeFactor > 0.3f) { // fırında piştikçe peynir üzerinde kızarmış kabarcıklar oluşsun
            Color bubbleColor = bakeFactor > 0.75f
                    ? new Color(35, 22, 15, 180) //çok piştiyse koyu yanık kabarcıklar
                    : new Color(195, 125, 35, 130); //ideal piştiyse altın rengi kabarcıklar
            g2.setColor(bubbleColor);
            int[] offsetsX = {-70, -25, 35, 75, -55, 15, 60, -15, 45, -80};
            int[] offsetsY = {-45, -75, -60, -20, 35, 65, 45, 10, -5, 5};
            int[] sizes = {14, 10, 16, 12, 15, 11, 13, 18, 9, 12};
            for (int i = 0; i < offsetsX.length; i++) {
                g2.fillOval(cx + offsetsX[i], cy + offsetsY[i], sizes[i], sizes[i] - 3);
            }
        }
    }

    public static void drawSingleTopping(Graphics2D g2, Ingredient ing, int x, int y, double angle, float alpha) {
        Graphics2D tg = (Graphics2D) g2.create(); // sadece bu malzemeyi döndürüp çizmek için izole grafik kopyası
        tg.translate(x, y); //koordinat merkezini malzemenin konulacağı noktaya taşıdık
        tg.rotate(angle); //malzemeyi kendi rastgele açısı kadar döndürdük

        int a = (int) (alpha * 255); // saydamlık değerini 0-255 aralığına çevirdik (önizlemede yarı saydam olması için)
        //gölgeleri sildim :( -yeter

        switch (ing) {
          
            case CANDY_CANE: // kırmızı-beyaz çizgili yılbaşı baston şekeri
                tg.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                tg.setColor(new Color(255, 250, 250, a));
                tg.drawLine(-4, 10, -4, -4);
                tg.draw(new Arc2D.Double(-4, -12, 12, 14, 0, 180, Arc2D.OPEN));

                // Kırmızı şeker şeritleri
                tg.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                tg.setColor(new Color(220, 35, 50, a));
                tg.drawLine(-4, 7, -4, 4);
                tg.drawLine(-4, 0, -4, -3);
                tg.draw(new Arc2D.Double(-4, -12, 12, 14, 35, 55, Arc2D.OPEN));
                tg.draw(new Arc2D.Double(-4, -12, 12, 14, 125, 45, Arc2D.OPEN));
                break;
               
            case MARSHMALLOW: // yumuşak silindirik yılbaşı marshmallowu
                tg.setColor(new Color(255, 245, 248, a));
                tg.fill(new RoundRectangle2D.Double(-11, -9, 22, 18, 9, 9));
                tg.setColor(new Color(245, 190, 208, a));
                tg.fill(new RoundRectangle2D.Double(-11, 1, 22, 8, 7, 7));
                tg.setColor(new Color(210, 165, 180, a));
                tg.setStroke(new BasicStroke(1.4f));
                tg.draw(new RoundRectangle2D.Double(-11, -9, 22, 18, 9, 9));
                tg.setColor(new Color(255, 255, 255, (int) (alpha * 220)));
                tg.fillOval(-7, -6, 10, 4);
                break;
                
            case PEPPERONI: // kırmızı yuvarlak sucuk dilimi ve üzerindeki beyaz yağ benekleri
                tg.setColor(new Color(178, 34, 34, a));
                tg.fill(new Ellipse2D.Double(-16, -16, 32, 32));
                tg.setColor(new Color(130, 20, 20, a));
                tg.setStroke(new BasicStroke(1.8f));
                tg.draw(new Ellipse2D.Double(-16, -16, 32, 32));
                tg.setColor(new Color(245, 195, 185, (int) (alpha * 210)));
                tg.fillOval(-8, -7, 4, 4);
                tg.fillOval(5, -5, 3, 4);
                tg.fillOval(-3, 6, 5, 3);
                tg.fillOval(6, 5, 3, 3);
                break;

            case MUSHROOM: // mantar sapı ve yarım daire şapkası
                tg.setColor(new Color(210, 198, 184, a));
                tg.fill(new RoundRectangle2D.Double(-5, 2, 10, 12, 4, 4));
                tg.setColor(new Color(188, 172, 156, a));
                tg.fill(new Arc2D.Double(-15, -13, 30, 24, 0, 180, Arc2D.CHORD));
                tg.setColor(new Color(125, 108, 92, a));
                tg.setStroke(new BasicStroke(1.5f));
                tg.draw(new Arc2D.Double(-15, -13, 30, 24, 0, 180, Arc2D.CHORD));
                tg.setColor(new Color(110, 92, 78, a));
                tg.fillRect(-11, -1, 22, 3);
                break;

            case OLIVE: // siyah zeytin halkası ve ortasındaki boşluk
                tg.setColor(new Color(32, 32, 36, a));
                tg.fill(new Ellipse2D.Double(-11, -11, 22, 22));
                tg.setColor(new Color(120, 125, 135, (int) (alpha * 160)));
                tg.drawArc(-8, -8, 16, 16, 45, 90);
                tg.setColor(new Color(245, 215, 120, a));
                tg.fill(new Ellipse2D.Double(-4.5, -4.5, 9, 9));
                break;

            case GREEN_PEPPER: // yay şeklinde kesilmiş yeşil biber dilimi
                tg.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                tg.setColor(new Color(46, 125, 50, a));
                tg.draw(new Arc2D.Double(-14, -10, 28, 22, 20, 140, Arc2D.OPEN));
                tg.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                tg.setColor(new Color(129, 199, 132, a));
                tg.draw(new Arc2D.Double(-13, -9, 26, 20, 30, 120, Arc2D.OPEN));
                break;

            case CORN: // parlak sarı mısır tanesi
                tg.setColor(new Color(255, 193, 7, a));
                tg.fill(new RoundRectangle2D.Double(-6, -5, 12, 10, 6, 6));
                tg.setColor(new Color(255, 245, 157, a));
                tg.fillOval(-3, -3, 5, 3);
                break;

            default:
                break;
        }

        tg.dispose();
    }

    private void drawHoverPreview(Graphics2D g2) { // fare hamurun üzerindeyken nereye ekleneceğini gösteren yarı saydam hayalet malzeme
        if (hoverPoint == null || selectedIngredient == null || selectedIngredient.isBaseLayer()) {
            return; // sos veya peynir seçiliyse önizleme çizmeye gerek yok
        }
        double dist = Math.hypot(hoverPoint.x - pizzaCenterX, hoverPoint.y - pizzaCenterY);
        if (dist <= TOPPING_LIMIT_RADIUS) { // sadece geçerli ekleme sınırının içindeyse çiz
            drawSingleTopping(g2, selectedIngredient, hoverPoint.x, hoverPoint.y, 0.0, 0.55f); // 0.55f ile yarı saydam çizdik
        }
    }

    private static float getBakeFactor(Pizza pizza) { // pizzanın pişme süresini 0.0 ile 1.0 arasına sıkıştıran yardımcı metot
        if (pizza == null) {
            return 0f;
        }
        return (float) Math.min(1.0, pizza.getBakeTimeSeconds() / 11.0);
    }

    private static Color interpolateBakeColor(Color raw, Color ideal, Color burnt, float factor) { // pişme oranına göre çiğ -> ideal -> yanık renk geçişi yapar
        if (factor <= 0.6f) { // %60'a kadar çiğ renkten ideal kızarmış renge geç
            float t = factor / 0.6f;
            return blend(raw, ideal, t);
        } else { // %60'tan sonra ideal renkten yanık siyaha doğru geç
            float t = (factor - 0.6f) / 0.4f;
            return blend(ideal, burnt, t);
        }
    }

    private static Color blend(Color c1, Color c2, float ratio) { // iki rengi verilen oranda (ratio) karıştıran metot
        ratio = Math.max(0f, Math.min(1f, ratio));
        int r = (int) (c1.getRed() * (1 - ratio) + c2.getRed() * ratio);
        int g = (int) (c1.getGreen() * (1 - ratio) + c2.getGreen() * ratio);
        int b = (int) (c1.getBlue() * (1 - ratio) + c2.getBlue() * ratio);
        return new Color(r, g, b);
    }

    public void setPizza(Pizza pizza) { // yeni müşteri geldiğinde tezgâha yeni boş pizza koymak için setter
        this.currentPizza = pizza != null ? pizza : new Pizza();
        repaint();
    }

    public Pizza getPizza() { // hazırlanan pizzayı dışarıdan okumak için getter
        return currentPizza;
    }

    public void setSendToOvenListener(SendToOvenListener listener) { // fırına gönderme dinleyicisini bağlamak için setter
        this.sendToOvenListener = listener;
    }
    
    public void setFeedCatListener(FeedCatListener listener) {
        this.feedCatListener = listener;
    }
}

