package com.example.foodshare.main;

public class NoticeItem {
    public int noticeID;
    public int personID;
    public int donationID;
    public String message;
    public int isRead;
    public String createTime;

    public NoticeItem(int noticeID, int personID, int donationID, String message, int isRead, String createTime) {
        this.noticeID = noticeID;
        this.personID = personID;
        this.donationID = donationID;
        this.message = message;
        this.isRead = isRead;
        this.createTime = createTime;
    }
}