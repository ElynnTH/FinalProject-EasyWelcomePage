package com.example.foodshare.donor;

public class Donation {
    public int id;
    public String foodName;
    public String category;
    public int quantity;
    public String expiryDate;
    public double price;
    public String priceType;

    public Donation(int id, String foodName, String category, int quantity,
                    String expiryDate, double price,String priceType) {
        this.id = id;
        this.foodName = foodName;
        this.category = category;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.price = price;
        this.priceType=priceType;

    }
}
