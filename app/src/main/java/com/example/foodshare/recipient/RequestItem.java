package com.example.foodshare.recipient;

public class RequestItem {
    public int requestID;
    public int donationID;
    public String foodName;
    public String categoryName;
    public int quantity;
    public String expiryDate;
    public String availableTime;
    public String priceType;
    public double price;
    public String donorName;
    public String requestType;
    public String requestStatus;
    public String requestDate;
    public String note;

    public RequestItem(int requestID, int donationID, String foodName, String categoryName,
                       int quantity, String expiryDate, String availableTime,
                       String priceType, double price, String donorName,
                       String requestType, String requestStatus,
                       String requestDate, String note) {
        this.requestID = requestID;
        this.donationID = donationID;
        this.foodName = foodName;
        this.categoryName = categoryName;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.availableTime = availableTime;
        this.priceType = priceType;
        this.price = price;
        this.donorName = donorName;
        this.requestType = requestType;
        this.requestStatus = requestStatus;
        this.requestDate = requestDate;
        this.note = note;
    }
}