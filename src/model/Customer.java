package model;

public class Customer {

    private String name;
    private int maxPatience;
    private int currentPatience;

    public Customer(String name, int maxPatience) {
        this.name = (name == null || name.isBlank()) ? "Customer" : name;
        this.maxPatience =Math.max(1, maxPatience);
        this.currentPatience = maxPatience;
    }
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     
    public void decreasePatience(int amount) {
        if (amount <= 0) {
            return;
        }
        currentPatience =Math.max(0, currentPatience - amount);
    }
    
    public void resetPatience() {
        this.currentPatience = this.maxPatience;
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
2.hafta:
geçersiz maxPatience değerini önlemek için Math.max ile yeniden yazdım
geçersiz name değerini önlemek için deisBlank ekledim
resetPatience() ekledim -> belki lazım olur
*/
