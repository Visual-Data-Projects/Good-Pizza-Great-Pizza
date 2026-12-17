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
    private boolean changedMind = false;
    private String changeMindMessage = "";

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
                    Ingredient.MARSHMALLOW, //vip siparişe marshmallow ekledim -yeter
                    Ingredient.CANDY_CANE
            );
            return new Order(santa, "Santa's Sweet Candy Pizza", santaSpecial, pickRandomBakeStatus(random));
        }

        Customer customer = new Customer("Customer #" + customerIndex, 40, false);
        Set<Ingredient> wanted = EnumSet.noneOf(Ingredient.class); //sos ve peynir seçili gelmesin diye boş malzeme kümesi haline getirdim -yeter
        //yeni siparşler ekliyorum -yeter     

        int recipeType = random.nextInt(9);
        String name;

        switch (recipeType) {
            case 0:
                name = "Pepperoni Classic";
                wanted.add(Ingredient.TOMATO_SAUCE);
                wanted.add(Ingredient.CHEESE);
                wanted.add(Ingredient.PEPPERONI);
                break;
            case 1:
                name = "Mushroom & Olive";
                wanted.add(Ingredient.TOMATO_SAUCE);
                wanted.add(Ingredient.CHEESE);
                wanted.add(Ingredient.MUSHROOM);
                wanted.add(Ingredient.OLIVE);
                break;
            case 2:
                name = "Veggie Garden";
                wanted.add(Ingredient.TOMATO_SAUCE);
                wanted.add(Ingredient.CHEESE);
                wanted.add(Ingredient.MUSHROOM);
                wanted.add(Ingredient.GREEN_PEPPER);
                wanted.add(Ingredient.CORN);
                break;
            case 3:
                name = "Supreme Feast";
                wanted.add(Ingredient.TOMATO_SAUCE);
                wanted.add(Ingredient.CHEESE);
                wanted.add(Ingredient.PEPPERONI);
                wanted.add(Ingredient.MUSHROOM);
                wanted.add(Ingredient.OLIVE);
                wanted.add(Ingredient.GREEN_PEPPER);
                break;
            case 4:
                name = "No-Sauce Cheesy Pepperoni";
                wanted.add(Ingredient.CHEESE);
                wanted.add(Ingredient.PEPPERONI);
                wanted.add(Ingredient.CORN);
                break;
            case 5:
                name = "Cheeseless Marinara Veggie";
                wanted.add(Ingredient.TOMATO_SAUCE);
                wanted.add(Ingredient.MUSHROOM);
                wanted.add(Ingredient.OLIVE);
                wanted.add(Ingredient.GREEN_PEPPER);
                break;
            case 6:
                name = "Cheesy Mushroom & Olive";
                wanted.add(Ingredient.CHEESE);
                wanted.add(Ingredient.MUSHROOM);
                wanted.add(Ingredient.OLIVE);
                break;
            case 7:
                name = "Nutella Pizza";
                wanted.add(Ingredient.CHOCOLATE_SAUCE);
                break;
            default:
                name = "Holiday Special";
                wanted.add(Ingredient.TOMATO_SAUCE);
                wanted.add(Ingredient.CHEESE);
                wanted.add(Ingredient.PEPPERONI);
                wanted.add(Ingredient.CORN);
                wanted.add(Ingredient.OLIVE);
                break;
        }

        return new Order(customer, name, wanted, pickRandomBakeStatus(random));
    }

    private static Pizza.BakeStatus pickRandomBakeStatus(Random random) { //hepsi ideal istemesin diye random status -yeter
        int roll = random.nextInt(100);
        if (roll < 25) {
            return Pizza.BakeStatus.UNDERCOOKED;
        } else if (roll < 75) {
            return Pizza.BakeStatus.IDEAL;
        } else {
            return Pizza.BakeStatus.BURNT;
        }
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
        
        if(changedMind){
            sb.append("\nNOTE: ").append(changeMindMessage).append("\n");
        }

        return sb.toString();
    }

    public boolean hasChangedMind() {
        return changedMind;
    }

    public String getChangeMindMessage() {
        return changeMindMessage;
    }

    public boolean replaceIngredient(Ingredient oldIng, Ingredient newIng) {
        if (requiredIngredients.contains(oldIng)) {
            requiredIngredients.remove(oldIng);
            requiredIngredients.add(newIng);
            this.changedMind = true;
            this.changeMindMessage = "Wait! No " + oldIng.getDisplayName() + ", \ngive me " + newIng.getDisplayName() + " instead!";
            return true;
        }
        return false;
    }

}
