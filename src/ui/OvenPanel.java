package ui;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import model.Oven;
import model.Pizza;
import model.Pizza.PlacedTopping;

public class OvenPanel extends JPanel{

    public interface ServePizzaListener{ // pizza fırından çıkarılıp müşteriye servis edildiğinde üst panele haber veren arayüz
        void onServePizza(Pizza bakedPizza);
    }
    
    private Oven oven;
    private Timer bakeTimer;
    private ServePizzaListener servePizzaListener;
    
    private JButton toggleBakeButton; //fırını başlatıp durduran veya fırından pizzayı çıkaran buton
    private JButton serveButton;
    
    public OvenPanel(){
        this.oven = new Oven();
        
        setLayout(new BorderLayout()); //butonları aşağı yerleştirmek için
        setPreferredSize(new Dimension(420, 620));
        setOpaque(false);
        
        initControls();
        initBakeTimer();
    }
    
    private void initControls(){
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 8, 8)); //tuşları alt alta koyucak 2 satırlar layout
        bottomPanel.setOpaque(false); //arkadaki çizim görünsün diye şeffaf
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(8, 18, 14, 18));
        
        toggleBakeButton = createButton("Start Baking", new Color(230, 126, 34));
        toggleBakeButton.setEnabled(false); //fırında pizza yokken pasif başlasın
        toggleBakeButton.addActionListener((e) -> { 
            if(!oven.hasPizza()){
                return;
            }
            if(oven.isBaking()){
                oven.setBaking(false);
                bakeTimer.stop();
                toggleBakeButton.setText("Resume Baking");
            } else {
                oven.setBaking(true);
                bakeTimer.start();
                toggleBakeButton.setText("Stop Baking");
            }
            repaint();
        });
        
        serveButton = createButton("SERVE PIZZA TO CUSTOMER", new Color(46, 125, 50));
        serveButton.setEnabled(false);
        serveButton.addActionListener((e) -> {
            if(!oven.hasPizza()){
                return;
            }
            bakeTimer.stop();
            Pizza finishedPizza = oven.removePizza();
            updateButtonStates();
            repaint();
            
            if(servePizzaListener != null && finishedPizza != null){
                servePizzaListener.onServePizza(finishedPizza);
            }
        });
        
        bottomPanel.add(toggleBakeButton);
        bottomPanel.add(serveButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JButton createButton(String text, Color bg) { // fırın panelindeki butonları standart stilde üreten yardımcı metot
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(240, 40));
        return btn;
    }
    
    private void initBakeTimer(){
        bakeTimer = new Timer(50,(e) -> { //0.05 saniye aralıklarla pişme süresi günccellenir
            if(oven.hasPizza() && oven.isBaking()){
                oven.update(0.05);
                repaint();
            }
        });
    }
    
    public boolean loadPizzaIntoOven(Pizza pizza){
        if(!oven.insertPizza(pizza)){
            return false;
        }
        bakeTimer.start();
        updateButtonStates();
        repaint();
        return true;
    }
    
    private void updateButtonStates(){ //fırının doluluk ve pişirme durumuna göre butonları günceller
        boolean hasPizza = oven.hasPizza();
        toggleBakeButton.setEnabled(hasPizza);
        serveButton.setEnabled(hasPizza);
        if(!hasPizza){
            toggleBakeButton.setText("Start Baking");
        } else if(oven.isBaking()){
            toggleBakeButton.setText("Stop Baking");
        } else {
            toggleBakeButton.setText("Resume Baking");
        }
    }
    
    @Override
    protected void paintComponent(Graphics g){ // arka planı, tuğla fırını, pişme barını ve içindeki pizzayı sırayla çizen metot
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // çizim kenarlarını pürüzsüzleştir
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        int w = getWidth();
        int h = getHeight();
        
        //drawBackground(g2, w, h); // 1. katman: duvar ve tezgah zemini
        
        int ovenX = 24;
        int ovenY = 30;
        int ovenW = w - 48;
        int ovenH = h - 165;
        
        drawBrickOvenBody(g2, ovenX, ovenY, ovenW, ovenH);// 2. katman: kahverengi tuğla fırın gövdesi
        drawBakingTimerBar(g2, ovenX, ovenY, ovenW);// 3. katman: üstteki 3 renkli pişme süresi göstergesi
        drawOvenOpeningAndPizza(g2, ovenX, ovenY, ovenW, ovenH);// 4. katman: kemerli fırın ağzı ve içindeki pizza

        g2.dispose();// grafik kaynağını serbest bırak
    }
    
    private void drawBackground(Graphics2D g2, int w, int h){ // üst kısmı krem duvar, alt kısmı ahşap tezgah olan arka plan
        int counterY = (int) (h * 0.62);
        g2.setColor(new Color(245, 236, 222));// üst duvar rengi
        g2.fillRect(0, 0, w, counterY);
        
        g2.setColor(new Color(138, 92, 56));// alt ahşap tezgsh rengiv
        g2.fillRect(0, counterY, w, h - counterY);
    }
    
    private void drawBrickOvenBody(Graphics2D g2, int x, int y, int w, int h){// gölgeli ve renk geçişli tuğla fırın dış kasası
        g2.setColor(new Color(40, 20, 10, 85));// fırının duvara düşen yumuşak gölgesi
        g2.fillRoundRect(x + 5, y + 7, w, h, 22, 22);

        GradientPaint brickGrad = new GradientPaint( // yukarıdan aşağıya doğru koyulaşan tuğla tonu geçişi
                x, y, new Color(148, 68, 42),
                x, y + h, new Color(108, 46, 28)
        );
        g2.setPaint(brickGrad);
        g2.fillRoundRect(x, y, w, h, 20, 20);

        g2.setColor(new Color(78, 32, 18));// fırın dış kenar çizgisi
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(x, y, w, h, 20, 20);
    }
    
    private void drawBakingTimerBar(Graphics2D g2, int ovenX, int ovenY, int ovenW) {// fırının üst kısmındaki 3 bölgeli pişme çubuğu
        Pizza currentPizza = oven.getCurrentPizza();
        double currentSec = currentPizza != null ? currentPizza.getBakeTimeSeconds() : 0.0;
        String statusText = getBakeStatusLabel(currentSec);// sürenin karşılık geldiği durum yazısi

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        String title = String.format("BAKING TIMER: %.1fs (%s)", currentSec, statusText);
        FontMetrics fm = g2.getFontMetrics();
        int textX = ovenX + (ovenW - fm.stringWidth(title)) / 2;
        g2.drawString(title, textX, ovenY + 28);// saniye bilgisini ve durum etiketini barın tam üstüne ortalayarak yaz

        int barX = ovenX + 22;
        int barY = ovenY + 38;
        int barW = ovenW - 44;
        int barH = 22;

        g2.setColor(new Color(30, 22, 18));// gösterge çubuğunun koyu dış çerçevesi
        g2.fillRoundRect(barX - 3, barY - 3, barW + 6, barH + 6, 8, 8);

        int underW = (int) (barW * (Oven.IDEAL_BAKE_START / Oven.MAX_DISPLAY_TIME));// sarı bölge (0 - 5.0 sn) genişliği
        int idealW = (int) (barW * ((Oven.BURN_START - Oven.IDEAL_BAKE_START) / Oven.MAX_DISPLAY_TIME));// yeşil bölge (5.0 - 9.0 sn) genişliği
        int burntW = barW - underW - idealW;// kırmızı bölge (9.0 - 12.0 sn) genişliği

        g2.setColor(new Color(241, 196, 15));// sarı: az pişmiş (Undercooked)
        g2.fillRect(barX, barY, underW, barH);

        g2.setColor(new Color(46, 155, 72));// yeşil: ideal pişmiş (Ideal)
        g2.fillRect(barX + underW, barY, idealW, barH);

        g2.setColor(new Color(205, 45, 45));// kırmızı: yanmış (Burnt)
        g2.fillRect(barX + underW + idealW, barY, burntW, barH);

        int needleX = barX + (int) (barW * oven.getBakeProgressRatio());// modelden gelen orana göre beyaz ibrenin X konumu

        g2.setColor(Color.WHITE);// anlık süreyi gösteren dikey beyaz ibre
        g2.setStroke(new BasicStroke(3.5f));
        g2.drawLine(needleX, barY - 5, needleX, barY + barH + 5);
    }

    private void drawOvenOpeningAndPizza(Graphics2D g2, int ovenX, int ovenY, int ovenW, int ovenH) {// kemerli fırın ağzı ve içindeki pizza
        int mouthW = ovenW - 56;
        int mouthH = (int) (ovenH * 0.56);
        int mouthX = ovenX + (ovenW - mouthW) / 2;
        int mouthY = ovenY + ovenH - mouthH - 18;

        Arc2D ovenArch = new Arc2D.Double(mouthX, mouthY, mouthW, mouthH * 1.45, 0, 180, Arc2D.CHORD);// yarım daire kemerli fırın açıklığı

        g2.setColor(new Color(28, 18, 14));// fırın içinin karanlık zemini
        g2.fill(ovenArch);

        if (oven.isBaking()) {// fırın aktif olarak pişiriyorsa iki kenarda ateş parıltısı göster
            g2.setColor(new Color(255, 140, 0, 185));
            g2.setColor(new Color(255, 140, 0, 185));
            g2.fillArc(mouthX + 12, mouthY + mouthH / 2 - 14, 52, 34, 0, 180);
            g2.fillArc(mouthX + mouthW - 64, mouthY + mouthH / 2 - 14, 52, 34, 0, 180);
        }

        Pizza p = oven.getCurrentPizza();
        if (p != null) { // fırında pizza varsa pizzapanelin çizim metotlarını yeniden kullanarak fırın içinde çiz
            Graphics2D pg = (Graphics2D) g2.create();
            pg.setClip(ovenArch);// pizzanın fırın kemerinin dışına taşmasını engelle

            int centerX = mouthX + mouthW / 2;
            int centerY = mouthY + (int) (mouthH * 0.62);

            pg.translate(centerX, centerY);// koordinat merkezini fırın tabanının ortasına taşı
            pg.scale(0.68, 0.34);; // pizzayı yatay fırın tabanında duruyormuş gibi perspektifle küçült

            PizzaPanel.drawPizzaDough(pg, 0, 0, p);// pişme süresine göre kızaran hamuru çiz
            if (p.hasSauce()) {
                PizzaPanel.drawTomatoSauce(pg, 0, 0, p);// domates sosunu çiz
            }
            
            if (p.hasChocolateSauce()) {
                PizzaPanel.drawChocolateSauce(pg, 0, 0, p);
            }
            
            if (p.hasCheese()) {
                PizzaPanel.drawCheeseLayer(pg, 0, 0, p);// eriyen peynir katmanını çiz
            }
            for (PlacedTopping topping : p.getToppings()) { // pizzaya eklenen malzemeleri pizza merkezine göre hizalayarak çiz
                PizzaPanel.drawSingleTopping(pg, topping.getIngredient(), topping.getX(), topping.getY(), topping.getRotationAngle(), 1.0f);
            }
            pg.dispose();
        }

        g2.setColor(new Color(62, 26, 14)); //fırın ağzının dış çerçeve çizgisi
        g2.setStroke(new BasicStroke(4f));
        g2.draw(ovenArch);
    }

    private String getBakeStatusLabel(double seconds) { //geçen saniyey göre bar üsütnde görünecek durum yazısını döndürür
        if (!oven.hasPizza() || seconds <= 0.1) {
            return "EMPTY";
        } else if (seconds < Oven.IDEAL_BAKE_START) {
            return "UNDERCOOKED";
        } else if (seconds < Oven.BURN_START) {
            return "IDEAL";
        } else {
            return "BURNT";
        }
    }

    public Oven getOven() { //dış sınıfların fırın modeline erişmesini sağlar
        return oven;
    }

    public void setServePizzaListener(ServePizzaListener listener) {
        this.servePizzaListener = listener;
    }
}














