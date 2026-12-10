package model;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

public class Order {
    private Customer customer;
    private String pizzaName;
    private Map<Ingredient, Integer> requiredIngredients;
    private Pizza.BakeStatus targetBakeStatus;

    public Order(Customer customer, Map<Ingredient, Integer> requiredIngredients, Pizza.BakeStatus targetBakeStatus) {
        this(customer, "Custom Pizza", requiredIngredients, targetBakeStatus);
    }

    public Order(Customer customer, String pizzaName, Map<Ingredient, Integer> requiredIngredients, Pizza.BakeStatus targetBakeStatus) {
        this.customer = customer;
        this.pizzaName = pizzaName;
        this.requiredIngredients = new EnumMap<>(Ingredient.class);
        if (requiredIngredients != null) {
            this.requiredIngredients.putAll(requiredIngredients);
        }
        this.targetBakeStatus = targetBakeStatus;
    }

    public static Order createRandomOrder(Random random, int customerIndex) {
        Customer customer = new Customer("Customer #" + customerIndex, 60);
        Map<Ingredient, Integer> wanted = new EnumMap<>(Ingredient.class);

        wanted.put(Ingredient.TOMATO_SAUCE, 1);
        wanted.put(Ingredient.CHEESE, 1);

        int recipeType = random.nextInt(5);
        String name;

        switch (recipeType) {
            case 0:
                name = "Pepperoni Classic";
                wanted.put(Ingredient.PEPPERONI, 5 + random.nextInt(3));
                break;
            case 1:
                name = "Mushroom & Olive";
                wanted.put(Ingredient.MUSHROOM, 4 + random.nextInt(2));
                wanted.put(Ingredient.OLIVE, 4 + random.nextInt(2));
                break;
            case 2:
                name = "Veggie Garden";
                wanted.put(Ingredient.MUSHROOM, 3);
                wanted.put(Ingredient.GREEN_PEPPER, 3);
                wanted.put(Ingredient.CORN, 4);
                break;
            case 3:
                name = "Supreme Feast";
                wanted.put(Ingredient.PEPPERONI, 4);
                wanted.put(Ingredient.MUSHROOM, 3);
                wanted.put(Ingredient.OLIVE, 3);
                wanted.put(Ingredient.GREEN_PEPPER, 3);
                break;
            default:
                name = "Holiday Special";
                wanted.put(Ingredient.PEPPERONI, 4);
                wanted.put(Ingredient.CORN, 4);
                wanted.put(Ingredient.OLIVE, 3);
                break;
        }

        return new Order(customer, name, wanted, Pizza.BakeStatus.IDEAL);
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

    public String getPizzaName() {
        return pizzaName;
    }

    public Map<Ingredient, Integer> getRequiredIngredients() {
        return requiredIngredients;
    }

    public Pizza.BakeStatus getTargetBakeStatus() {
        return targetBakeStatus;
    }

    public String getOrderSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Pizza: ").append(pizzaName).append("\n");
        sb.append("Bake Level: ")
          .append(targetBakeStatus != null ? targetBakeStatus.getLabel() : "-")
          .append("\n\n");
        sb.append("Required Ingredients:\n");

        for (Map.Entry<Ingredient, Integer> entry : requiredIngredients.entrySet()) {
            sb.append("• ")
              .append(entry.getKey().getDisplayName())
              .append(" x")
              .append(entry.getValue())
              .append("\n");
        }

        return sb.toString();
    }
}