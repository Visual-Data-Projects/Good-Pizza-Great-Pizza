package model;
import java.awt.Color;

public enum Ingredient {  
    TOMATO_SAUCE("Tomato Sauce", new Color(198, 40, 40), true),
    CHOCOLATE_SAUCE("Chocolate Sauce", new Color(78, 42, 24), true),
    CHEESE("Mozzarella Cheese", new Color(255, 238, 150), true),
    PEPPERONI("Pepperoni", new Color(165, 28, 28), false),
    MUSHROOM("Mushroom", new Color(215, 204, 192), false),
    OLIVE("Black Olive", new Color(38, 38, 42), false),
    GREEN_PEPPER("Green Pepper", new Color(56, 142, 60), false),
    CORN("Sweet Corn", new Color(255, 213, 79), false),
    CANDY_CANE("Candy Cane", new Color(220, 45, 65), false),
    MARSHMALLOW("Marshmallow", new Color(242, 182, 198), false);
    
    private final String displayName;
    private final Color baseColor;
    private final boolean baseLayer;
    
    Ingredient(String displayName, Color baseColor, boolean baseLayer){
        this.displayName = displayName;
        this.baseColor = baseColor;
        this.baseLayer = baseLayer;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Color getBaseColor() {
        return baseColor;
    }

    public boolean isBaseLayer() {
        return baseLayer;
    }
    
    
}

/*
ingredientlerin özellikleri belli ve yeniden eklenemez olduğu için enum tanımladım
ilerleyen zamanda yeni şeyler eklemek istersek new object oluşturmak yerine burdan direkt ekleriz idk
oyun içerisinde veya ilerleyen zamanlarda burdaki özellikler kullanılırken yazım hatası veya casting hatası
yaşamayalım diye enum yaptım bir de 
*/

