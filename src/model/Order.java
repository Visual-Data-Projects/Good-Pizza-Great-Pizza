package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Order {

    private static final int DEFAULT_CUSTOMER_PATIENCE = 40;

    private Customer customer;
    private Map<Ingredient, Integer> requiredIngredients;
    private Pizza.BakeStatus targetBakeStatus;

    public Order(Customer customer, Map<Ingredient, Integer> requiredIngredients, Pizza.BakeStatus targetBakeStatus) {
        this.customer = customer;
        this.requiredIngredients = new EnumMap<>(Ingredient.class);
        if (requiredIngredients != null) {
            for (Map.Entry<Ingredient, Integer> entry : requiredIngredients.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && entry.getValue() > 0) {
                    this.requiredIngredients.put(entry.getKey(), entry.getValue());
                }
            }
        }
        this.targetBakeStatus = targetBakeStatus != null ? targetBakeStatus : Pizza.BakeStatus.IDEAL;
    }

    public static Order createRandomOrder(Random random, int customerIndex) {
        Customer customer = new Customer("Müşteri #" + customerIndex, 40);
        Map<Ingredient, Integer> wanted = new EnumMap<>(Ingredient.class);

        if (random.nextInt(100) < 80) {
            wanted.put(Ingredient.TOMATO_SAUCE, 1);
        }
        if (random.nextInt(100) < 80) {
            wanted.put(Ingredient.CHEESE, 1);
        }

        List<Ingredient> toppings = new ArrayList<>();
        for (Ingredient ing : Ingredient.values()) {
            if (!ing.isBaseLayer()) {
                toppings.add(ing);
            }
        }

        int toppingCount = 1 + random.nextInt(2);
        for (int i = 0; i < toppingCount && !toppings.isEmpty(); i++) {
            int index = random.nextInt(toppings.size());
            Ingredient selected = toppings.remove(index);
            int amount = 1 + random.nextInt(2);
            wanted.put(selected, amount);
        }

        return new Order(customer, wanted, Pizza.BakeStatus.IDEAL);
    }

    public boolean isOrderCorrect(Pizza pizza) {
        if (pizza == null) {
            return false;
        }
        if (pizza.getBakeStatus() != targetBakeStatus) {
            return false;
        }

        Map<Ingredient, Integer> pizzaIngredients = pizza.getAllIngredientsCount();

        for (Map.Entry<Ingredient, Integer> entry : requiredIngredients.entrySet()) {
            int expected = entry.getValue();
            int actual = pizzaIngredients.getOrDefault(entry.getKey(), 0);
            if (expected != actual) {
                return false;
            }
        }

        for (Ingredient actualIng : pizzaIngredients.keySet()) {
            if (!requiredIngredients.containsKey(actualIng)) {
                return false;
            }
        }

        return true;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Map<Ingredient, Integer> getRequiredIngredients() {
        return requiredIngredients;
    }

    public Pizza.BakeStatus getTargetBakeStatus() {
        return targetBakeStatus;
    }

    public String getOrderSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("*Target Bake: ")
                .append(targetBakeStatus != null ? targetBakeStatus.getLabel() : "-")
                .append("\n");
        sb.append("*Ingredients:\n");

        for (Map.Entry<Ingredient, Integer> entry : requiredIngredients.entrySet()) {
            sb.append(". ")
                    .append(entry.getKey().getDisplayName())
                    .append(" x")
                    .append(entry.getValue())
                    .append("\n");
        }

        return sb.toString();
    }
}
/*
1.hafta:
Müşteri, istenen malzeme/adet eşleşmeleri (Map<Ingredient, Integer>) ve hedef pişme derecesini (Pizza.BakeStatus) tutan sınıfı yazdım
Rastgele sipariş üretme (createRandomOrder) ve hazırlanan pizzayı kontrol etme (isOrderCorrect) metotlarını ekledim
2.hafta:
okunaklı bir özet metodu ekledim -> getOrderSummary
*/
