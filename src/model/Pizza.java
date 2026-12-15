package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class Pizza {

    public enum BakeStatus { //bake statuse yeni status ekleyemeyelim diye enum
        RAW("Raw"),
        UNDERCOOKED("Undercooked"),
        IDEAL("Ideal"),
        BURNT("Burnt");

        private final String label;

        BakeStatus(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public static class PlacedTopping {

        private final Ingredient ingredient;
        private final int x;
        private final int y;
        private final double rotationAngle;

        public PlacedTopping(Ingredient ingredient, int x, int y, double rotationAngle) {
            this.ingredient = ingredient;
            this.x = x;
            this.y = y;
            this.rotationAngle = rotationAngle;
        }

        public Ingredient getIngredient() {
            return ingredient;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public double getRotationAngle() {
            return rotationAngle;
        }
    }

    private boolean hasSauce;
    private boolean hasChocolateSauce;
    private boolean hasCheese;
    private final List<PlacedTopping> toppings;
    private double bakeTimeSeconds;
    private BakeStatus bakeStatus;
    private final Random random;

    public Pizza() { // pizza ilk oluşturulduğundaki default hali olduğu için parametre girmeden ilk hali constructorda belirledim 
        this.hasSauce = false;
        this.hasChocolateSauce=false;
        this.hasCheese = false;
        this.toppings = new ArrayList<>();
        this.bakeTimeSeconds = 0.0;
        this.bakeStatus = BakeStatus.RAW;
        this.random = new Random();
    }

    public void addIngredient(Ingredient ingredient, int x, int y) {
        if (ingredient == Ingredient.TOMATO_SAUCE) {
            hasSauce = true;
            } else if (ingredient == Ingredient.CHOCOLATE_SAUCE) {
            hasChocolateSauce = true;
        } else if (ingredient == Ingredient.CHEESE) {
            hasCheese = true;
        } else {
            double randomAngle = random.nextDouble() * Math.PI * 2; // eklenen malzemelerin hepsinin aynı şekilde durmaması için her eklemede radyan cinsinden random bir açıyla yerleştirmek için
            toppings.add(new PlacedTopping(ingredient, x, y, randomAngle));
        }
    }

    public boolean removeLastIngredient() {
        if (!toppings.isEmpty()) {
            toppings.remove(toppings.size() - 1);
            return true;
        }
        if (hasChocolateSauce) {
            hasChocolateSauce = false;
            return true;
        }
        if (hasCheese) {
            hasCheese = false;
            return true;
        }
        if (hasSauce) {
            hasSauce = false;
            return true;
        }
        return false;
    }

    public void clear() {
        hasSauce = false;
        hasCheese = false;
        toppings.clear();
        bakeTimeSeconds = 0.0;
        bakeStatus = BakeStatus.RAW;
    }

    public void addBakeTime(double deltaSeconds, double idealStart, double burnStart) {
        this.bakeTimeSeconds += deltaSeconds;
        if (bakeTimeSeconds <= 0.1) {
            bakeStatus = BakeStatus.RAW;
        } else if (bakeTimeSeconds < idealStart) {
            bakeStatus = BakeStatus.UNDERCOOKED;
        } else if (bakeTimeSeconds <= burnStart) {
            bakeStatus = BakeStatus.IDEAL;
        } else {
            bakeStatus = BakeStatus.BURNT;
        }
    }

    public boolean hasSauce() {
        return hasSauce;
    }

    public boolean hasCheese() {
        return hasCheese;
    }

    public List<PlacedTopping> getToppings() {
        return Collections.unmodifiableList(toppings); //başka classlarda get ettiğimizde orada kontrolsüzce listede değişiklik yapamayalım diye 
        // değiştirilemez yaptım başka classlar sadece listede gezebilir ama üzerinde değişiklik yapamaz (read-only)
    }

    public int getIngredientCount(Ingredient ingredient) {
        if (ingredient == Ingredient.TOMATO_SAUCE) {
            return hasSauce ? 1 : 0; // doğruysa 1 yanlışsa 0
        }
        if (ingredient == Ingredient.CHOCOLATE_SAUCE) {
            return hasChocolateSauce ? 1 : 0;
        }
        if (ingredient == Ingredient.CHEESE) {
            return hasCheese ? 1 : 0;
        }
        int count = 0;
        for (PlacedTopping topping : toppings) {
            if (topping.getIngredient() == ingredient) {
                count++;
            }
        }
        return count;
    }

    public Map<Ingredient, Integer> getAllIngredientsCount() { //malzemeleri key-value olarak tutan tablo(?) <malzeme, adet>
        Map<Ingredient, Integer> counts = new EnumMap<>(Ingredient.class); //hashmap yerine enummap kullandım çünkü ingredient enum type
        for (Ingredient ing : Ingredient.values()) {
            int count = getIngredientCount(ing);
            if (count > 0) {
                counts.put(ing, count);
            }
        }
        return counts; //tabloyu return eder
    }
    
    
   //********ORDER'DA YAPILAN DEĞİŞİKLİK İÇİN EKLENEN METHOD:********
    public Set<Ingredient> getIngredients() {
        Set<Ingredient> ingredients = EnumSet.noneOf(Ingredient.class);

        if (hasSauce) {
            ingredients.add(Ingredient.TOMATO_SAUCE);
        }
        if (hasChocolateSauce) {
            ingredients.add(Ingredient.CHOCOLATE_SAUCE);
        }

        if (hasCheese) {
            ingredients.add(Ingredient.CHEESE);
        }

        for (PlacedTopping topping : toppings) {
            ingredients.add(topping.getIngredient());
        }

        return Collections.unmodifiableSet(ingredients);
    }

    public boolean hasChocolateSauce() {
        return hasChocolateSauce;
    }
    
    public double getBakeTimeSeconds() {
        return bakeTimeSeconds;
    }

    public BakeStatus getBakeStatus() {
        return bakeStatus;
    }

}
