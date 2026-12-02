package model;

public class Oven {
    
    public static final double IDEAL_BAKE_START = 5.0;
    public static final double BURN_START = 9.0;
    public static final double MAX_DISPLAY_TIME = 12.0;
    
    private Pizza currentPizza;
    private boolean baking;
    
    public Oven(){
        this.currentPizza = null;
        this.baking = false;
    }
    
    public boolean insertPizza(Pizza pizza){
        if(pizza == null || currentPizza != null){
            return false;
        }
        this.currentPizza = pizza;
        this.baking = true;
        return true;
    }
    
    public void update(double deltaSeconds){
        if(baking && currentPizza != null){
            currentPizza.addBakeTime(deltaSeconds, IDEAL_BAKE_START, BURN_START);
        }
    }
    
    public Pizza removePizza() {
        Pizza removed = this.currentPizza;
        this.currentPizza = null;
        this.baking = false;
        return removed;
    }
    
    public void setBaking(boolean baking) {
        if (this.currentPizza != null) {
            this.baking = baking;
        }
    }
    
    public Pizza getCurrentPizza(){
        return currentPizza;
    }
    
    public boolean isBaking(){
        return baking;
    }
    
    public boolean hasPizza(){
        return currentPizza != null;
    }
    
    public double getBakeProgressRatio(){
        if(currentPizza == null){
            return 0.0;
        }
        return Math.min(1.0, currentPizza.getBakeTimeSeconds() / MAX_DISPLAY_TIME);
    }
}
