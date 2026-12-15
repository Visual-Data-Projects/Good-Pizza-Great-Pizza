package model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

public class Order {
    
    private Customer customer;
    private String pizzaName;
    private Set<Ingredient> requiredIngredients;
    private Pizza.BakeStatus targetBakeStatus;
    
    public Order(Customer customer, Set<Ingredient> requiredIngredients, Pizza.BakeStatus targetBakeStatus) {
        this(customer, "Custom Pizza", requiredIngredients, targetBakeStatus);
    }
    
    public Order(Customer customer, String pizzaName, Set<Ingredient> requiredIngredients, Pizza.BakeStatus targetBakeStatus) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        this.customer = customer;
        
        this.pizzaName = (pizzaName == null || pizzaName.isBlank())
                ? "Custom Pizza" : pizzaName;
        
        this.requiredIngredients = EnumSet.noneOf(Ingredient.class);
        if (requiredIngredients != null) {
            this.requiredIngredients.addAll(requiredIngredients);
        }
        this.targetBakeStatus = (targetBakeStatus != null) ? targetBakeStatus : Pizza.BakeStatus.IDEAL;
    }
    
    public static Order createRandomOrder(Random random, int customerIndex) {
        if (random == null) {
            throw new IllegalArgumentException("Random cannot be null");
            
        }
        boolean isSanta = random.nextInt(100) < 35;

        if (isSanta) {
            Customer santa = new Customer("★ Santa Claus (VIP) ★", 32, true);
            Set<Ingredient> santaSpecial = EnumSet.of(
                    Ingredient.CHOCOLATE_SAUCE,
                    Ingredient.CORN,
                    Ingredient.CANDY_CANE
            );
            return new Order(santa, "Santa's Sweet Candy Pizza", santaSpecial, Pizza.BakeStatus.IDEAL);
        }
        
        Customer customer = new Customer("Customer #" + customerIndex, 40,false);
        Set<Ingredient> wanted = EnumSet.of(Ingredient.TOMATO_SAUCE,Ingredient.CHEESE);
             
        
        int recipeType = random.nextInt(5);
        String name;
        
        switch (recipeType) {
            case 0:
                name = "Pepperoni Classic";
                wanted.add(Ingredient.PEPPERONI);
                break;
            case 1:
                name = "Mushroom & Olive";
                wanted.add(Ingredient.MUSHROOM);
                wanted.add(Ingredient.OLIVE);
                break;
            case 2:
                name = "Veggie Garden";
                wanted.add(Ingredient.MUSHROOM);
                wanted.add(Ingredient.GREEN_PEPPER);
                wanted.add(Ingredient.CORN);
                break;
            case 3:
                name = "Supreme Feast";
                wanted.add(Ingredient.PEPPERONI);
                wanted.add(Ingredient.MUSHROOM);
                wanted.add(Ingredient.OLIVE);
                wanted.add(Ingredient.GREEN_PEPPER);
                break;
            default:
                name = "Holiday Special";
                wanted.add(Ingredient.PEPPERONI);
                wanted.add(Ingredient.CORN);
                wanted.add(Ingredient.OLIVE);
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
        
        Set<Ingredient> pizzaIngredients = pizza.getIngredients();
        return requiredIngredients.equals(pizzaIngredients);
    }    
    
    public Customer getCustomer() {
        return customer;
    }
    
    public String getPizzaName() {
        return pizzaName;
    }
    
    public Set<Ingredient> getRequiredIngredients() {
        return Collections.unmodifiableSet(requiredIngredients);
    }
    
    public Pizza.BakeStatus getTargetBakeStatus() {
        return targetBakeStatus;
    }
    
    public String getOrderSummary() {
       
        StringBuilder sb = new StringBuilder();
        sb.append("Pizza: ").append(pizzaName).append("\n");
        sb.append("Bake Level: ")
                .append(targetBakeStatus.getLabel())
                .append("\n\n");
        sb.append("Required Ingredients:\n");
        
        for (Ingredient ingredient : requiredIngredients) {
            sb.append("- ")
           .append(ingredient.getDisplayName())
                    .append("\n");
        }
        
        return sb.toString();
    }
}
