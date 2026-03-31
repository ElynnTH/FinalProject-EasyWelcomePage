package com.example.foodshare.recipient;

public class BrowseDonation {
    public int donationID;
    public int donorPersonID;
    public String foodName;
    public String categoryName;
    public int quantity;
    public String expiryDate;
    public String availableTime;
    public String priceType;
    public double price;
    public String status;
    public String donorName;

    public BrowseDonation(int donationID, int donorPersonID, String foodName,
                          String categoryName, int quantity, String expiryDate,
                          String availableTime, String priceType, double price,String status,
                          String donorName) {
        this.donationID = donationID;
        this.donorPersonID = donorPersonID;
        this.foodName = foodName;
        this.categoryName = categoryName;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.availableTime = availableTime;
        this.priceType = priceType;
        this.price = price;
        this.status = status;
        this.donorName = donorName;
    }
}