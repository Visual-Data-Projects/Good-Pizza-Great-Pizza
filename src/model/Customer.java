package model;

public class Customer {

    private String name;
    private int maxPatience;
    private int currentPatience;

    public Customer(String name, int maxPatience) {
        this.name = name;
        this.maxPatience = maxPatience;
        this.currentPatience = maxPatience;
    }

    public void decreasePatience(int amount) {
        if (amount <= 0) {
            return;
        }
        currentPatience -= amount;
        if (currentPatience < 0) {
            currentPatience = 0;
        }
    }

    public boolean isPatienceExpired() {
        return currentPatience <= 0;
    }
    
    public int getPatiencePercentage() {
        if (maxPatience <= 0) {
            return 0;
        }
        return (currentPatience * 100) / maxPatience;
    }

    public String getName() {
        return name;
    }

    public int getMaxPatience() {
        return maxPatience;
    }

    public int getCurrentPatience() {
        return currentPatience;
    }

}
/*
1.hafta:
Müşterinin adını, başlangıç/maksimum sabrını ve anlık sabrını tuttum
Sabrı azaltma, bitip bitmediğini kontrol etme ve yüzde hesaplama metotlarını ekledim
*/
