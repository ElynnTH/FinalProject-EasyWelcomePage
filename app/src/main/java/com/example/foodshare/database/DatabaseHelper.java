package com.example.foodshare.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;

public class DatabaseHelper extends SQLiteOpenHelper {
    Context context;
    public static final String DATABASE_NAME = "FoodShare.db";

    public DatabaseHelper(Context context){
        super(context, DATABASE_NAME,null,9);
        this.context = context;
    }

    BottomNavigationView bottomMenu;
    MaterialToolbar topMenu;

    int personID;
    DatabaseHelper db;

    public int getDonationOwner(int donationID){

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT PersonID FROM Donation WHERE DonationID=?",
                new String[]{String.valueOf(donationID)}
        );

        int ownerID = -1;

        if(cursor.moveToFirst()){
            ownerID = cursor.getInt(0);
        }

        cursor.close();
        return ownerID;
    }
//    update the reason
public boolean updateRequestDecision(int requestID, String status, String decisionNote){
    SQLiteDatabase db = this.getWritableDatabase();

    ContentValues values = new ContentValues();
    values.put("RequestStatus", status);
    values.put("DecisionNote", decisionNote);

    int result = db.update(
            "Request",
            values,
            "RequestID=?",
            new String[]{String.valueOf(requestID)}
    );

    return result > 0;
}
//
public Cursor getLatestRequestByDonationId(int donationID){
    SQLiteDatabase db = this.getReadableDatabase();

    return db.rawQuery(
            "SELECT R.RequestID, R.RequestType, R.RequestStatus, R.RequestDate, " +
                    "R.Note, R.DecisionNote, " +
                    "P.FirstName, P.LastName, " +
                    "D.FoodName " +
                    "FROM Request R " +
                    "JOIN Person P ON R.RecipientPersonID = P.PersonID " +
                    "JOIN Donation D ON R.DonationID = D.DonationID " +
                    "WHERE R.DonationID=? " +
                    "ORDER BY R.RequestID DESC LIMIT 1",
            new String[]{String.valueOf(donationID)}
    );
}

     public int getRequestRecipientId(int requestID){
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT RecipientPersonID FROM Request WHERE RequestID=?",
                new String[]{String.valueOf(requestID)}
        );

        int id = -1;

        if(cursor.moveToFirst()){
            id = cursor.getInt(0);
        }

        cursor.close();
        return id;
    }




//    get personName for notice
public String getPersonName(int personID){
    SQLiteDatabase db = this.getReadableDatabase();

    Cursor cursor = db.rawQuery(
            "SELECT FirstName, LastName FROM Person WHERE PersonID=?",
            new String[]{String.valueOf(personID)}
    );

    String name = "";

    if(cursor.moveToFirst()){
        String firstName = cursor.getString(0);
        String lastName = cursor.getString(1);

        if(lastName == null || lastName.trim().isEmpty()){
            name = firstName;
        } else {
            name = firstName + " " + lastName;
        }
    }

    cursor.close();
    return name;
}
//get info for notice detail page to approve or decline for donor
public Cursor getPendingRequestByDonationId(int donationID){
    SQLiteDatabase db = this.getReadableDatabase();

    return db.rawQuery(
            "SELECT R.RequestID, R.RequestType, R.RequestStatus, R.RequestDate, R.Note, " +
                    "P.FirstName, P.LastName, D.FoodName " +
                    "FROM Request R " +
                    "JOIN Person P ON R.RecipientPersonID = P.PersonID " +
                    "JOIN Donation D ON R.DonationID = D.DonationID " +
                    "WHERE R.DonationID=? AND R.RequestStatus='Pending' " +
                    "ORDER BY R.RequestID DESC LIMIT 1",
            new String[]{String.valueOf(donationID)}
    );
}
//add two method for approve and decline
public boolean updateRequestStatus(int requestID, String status){
    SQLiteDatabase db = this.getWritableDatabase();

    ContentValues values = new ContentValues();
    values.put("RequestStatus", status);

    int result = db.update(
            "Request",
            values,
            "RequestID=?",
            new String[]{String.valueOf(requestID)}
    );

    return result > 0;
}
// get donationID for notice
public String getDonationFoodName(int donationID){
    SQLiteDatabase db = this.getReadableDatabase();

    Cursor cursor = db.rawQuery(
            "SELECT FoodName FROM Donation WHERE DonationID=?",
            new String[]{String.valueOf(donationID)}
    );

    String foodName = "";

    if(cursor.moveToFirst()){
        foodName = cursor.getString(0);
    }

    cursor.close();
    return foodName;
}

//    check if unread notice
    public boolean hasUnreadNotice(int personID){

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM Notice WHERE PersonID=? AND IsRead=0",
                new String[]{String.valueOf(personID)}
        );

        boolean has = cursor.getCount() > 0;

        cursor.close();
        return has;
    }


    public boolean createNotice(int personID, int donationID, String message){

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("PersonID", personID);
        values.put("DonationID", donationID);
        values.put("Message", message);
        values.put("IsRead", 0);

        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        values.put("CreateTime", time);

        long result = db.insert("Notice", null, values);

        return result != -1;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // PERSON
        db.execSQL("CREATE TABLE Person (" +
                "PersonID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "FirstName TEXT," +
                "LastName TEXT," +
                "DOB TEXT," +
                "Phone TEXT," +
                "Address TEXT,"+
                "Avatar TEXT)");

        db.execSQL(
                "CREATE TABLE Notice (" +
                        "NoticeID INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "PersonID INTEGER," +
                        "DonationID INTEGER," +
                        "Message TEXT," +
                        "IsRead INTEGER DEFAULT 0," +
                        "CreateTime TEXT)"
        );

        // ACCOUNT
        db.execSQL("CREATE TABLE Account (" +
                "AccountID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "PersonID INTEGER," +
                "Email TEXT UNIQUE," +
                "Password TEXT," +
                "FOREIGN KEY(PersonID) REFERENCES Person(PersonID))");

        // CATEGORY TABLE (NEW - PRO DESIGN)
        db.execSQL("CREATE TABLE Category (" +
                "CategoryID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "CategoryName TEXT UNIQUE)");



        // DONATION
        db.execSQL("CREATE TABLE Donation (" +
                "DonationID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "PersonID INTEGER," +
                "FoodName TEXT," +
                "CategoryID INTEGER," +
                "Quantity INTEGER," +
                "ExpiryDate TEXT," +
                "AvailableTime TEXT," +
                "PriceType TEXT," +
                "Price REAL," +
                "Status TEXT DEFAULT 'Available'," +
                "FOREIGN KEY(PersonID) REFERENCES Person(PersonID)," +
                "FOREIGN KEY(CategoryID) REFERENCES Category(CategoryID))");


        db.execSQL("CREATE TABLE Request (" +
                "RequestID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "DonationID INTEGER," +
                "RecipientPersonID INTEGER," +
                "RequestType TEXT," +
                "RequestStatus TEXT," +
                "RequestDate TEXT," +
                "Note TEXT," +
                "DecisionNote TEXT,"+
                "FOREIGN KEY(DonationID) REFERENCES Donation(DonationID)," +
                "FOREIGN KEY(RecipientPersonID) REFERENCES Person(PersonID))");

        insertDefaultCategories(db);
        insertSampleFromJSON(db);
    }
    //Sample data
    public void insertSampleFromJSON(SQLiteDatabase db){
        try {
            InputStream is = context.getAssets().open("sample_data.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            String json = new String(buffer, "UTF-8");

            JSONArray users = new JSONArray(json);

            for (int i = 0; i < users.length(); i++) {
                JSONObject user = users.getJSONObject(i);
                //Person
                ContentValues p = new ContentValues();
                p.put("FirstName", user.getString("firstName"));
                p.put("LastName", user.getString("lastName"));
                long personID = db.insert("Person", null, p);
                //Account
                ContentValues acc = new ContentValues();
                acc.put("PersonID", personID);
                acc.put("Email", user.getString("email"));
                acc.put("Password", user.getString("password"));
                db.insert("Account", null, acc);
                //Donations
                JSONArray donations = user.getJSONArray("donations");

                for (int j = 0; j < donations.length(); j++) {
                    JSONObject dObj = donations.getJSONObject(j);

                    ContentValues d = new ContentValues();
                    d.put("PersonID", personID);
                    d.put("FoodName", dObj.getString("food"));
                    d.put("CategoryID", dObj.getInt("category"));
                    d.put("Quantity", dObj.getInt("quantity"));
                    d.put("ExpiryDate", "30/03/2026");
                    d.put("AvailableTime", "10:00");
                    d.put("PriceType", "Free");
                    d.put("Price", 0);

                    db.insert("Donation", null, d);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void insertDefaultCategories(SQLiteDatabase db){
        db.execSQL("INSERT INTO Category (CategoryName) VALUES ('Food')");
        db.execSQL("INSERT INTO Category (CategoryName) VALUES ('Drink')");
        db.execSQL("INSERT INTO Category (CategoryName) VALUES ('Bakery')");
        db.execSQL("INSERT INTO Category (CategoryName) VALUES ('Free')");
        db.execSQL("INSERT INTO Category (CategoryName) VALUES ('Low-Price')");
        db.execSQL("INSERT INTO Category (CategoryName) VALUES ('Non-Food')");
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Notice");
        db.execSQL("DROP TABLE IF EXISTS Request");
        db.execSQL("DROP TABLE IF EXISTS Donation");
        db.execSQL("DROP TABLE IF EXISTS Category");
        db.execSQL("DROP TABLE IF EXISTS Account");
        db.execSQL("DROP TABLE IF EXISTS Person");
        onCreate(db);
    }


    //  AUTH
    public boolean registerUser(String firstName, String lastName, String email, String password){
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues personValues = new ContentValues();
        personValues.put("FirstName", firstName);
        personValues.put("LastName", lastName);

        long personID = db.insert("Person", null, personValues);
        if (personID == -1) return false;

        ContentValues accountValues = new ContentValues();
        accountValues.put("PersonID", personID);
        accountValues.put("Email", email);
        accountValues.put("Password", password);

        long result = db.insert("Account", null, accountValues);
        return result != -1;
    }

    public boolean checkEmail(String email){
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM Account WHERE Email=?",
                new String[]{email}
        );

        boolean exists = cursor.getCount() > 0;
        cursor.close();

        return exists;
    }

    public boolean checkUser(String email, String password){
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM Account WHERE Email=? AND Password=?",
                new String[]{email, password}
        );

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public int loginUser(String email, String password){
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT PersonID FROM Account WHERE Email=? AND Password=?",
                new String[]{email, password}
        );

        int personID = -1;
        if(cursor.moveToFirst()){
            personID = cursor.getInt(0);
        }
        cursor.close();
        return personID;
    }


    // PROFILE
    public Cursor getUserProfile(int personID){
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM Person WHERE PersonID=?",
                new String[]{String.valueOf(personID)}
        );
    }

    public boolean updateProfile(int personID, String firstName, String lastName,
                                 String dob, String phone, String address,String avatar){

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("FirstName", firstName);
        values.put("LastName", lastName);
        values.put("DOB", dob);
        values.put("Phone", phone);
        values.put("Address", address);
        values.put("Avatar", avatar);

        int result = db.update("Person", values,
                "PersonID=?", new String[]{String.valueOf(personID)});

        return result > 0;
    }
//get user's notice
public Cursor getUserNotices(int personID){
    SQLiteDatabase db = this.getReadableDatabase();

    return db.rawQuery(
            "SELECT * FROM Notice WHERE PersonID=? ORDER BY NoticeID DESC",
            new String[]{String.valueOf(personID)}
    );
}
//mark the notice as read
public void markNoticeAsRead(int personID){
    SQLiteDatabase db = this.getWritableDatabase();

    ContentValues values = new ContentValues();
    values.put("IsRead", 1);

    db.update(
            "Notice",
            values,
            "PersonID=? AND IsRead=0",
            new String[]{String.valueOf(personID)}
    );
}

    //DONATION


    // Add Donation
    public boolean addDonation(
            int personID,
            String foodName,
            int categoryID,
            int quantity,
            String expiry,
            String time,
            String priceType,
            double price
    ){
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("PersonID", personID);
        values.put("FoodName", foodName);
        values.put("CategoryID", categoryID);
        values.put("Quantity", quantity);
        values.put("ExpiryDate", expiry);
        values.put("AvailableTime", time);
        values.put("PriceType", priceType);
        values.put("Price", price);
        values.put("Status", "Available");

        long result = db.insert("Donation", null, values);

        return result != -1;
    }

    // Marketplace (ALL ITEMS)
    public Cursor getAllDonations(){
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT D.*, P.FirstName, P.LastName, C.CategoryName " +
                        "FROM Donation D " +
                        "JOIN Person P ON D.PersonID = P.PersonID " +
                        "LEFT JOIN Category C ON D.CategoryID = C.CategoryID",
                null
        );
    }
//get donations item status
    public String getDonationStatus(int donationID){
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT Status FROM Donation WHERE DonationID=?",
                new String[]{String.valueOf(donationID)}
        );

        String status = "";

        if(cursor.moveToFirst()){
            status = cursor.getString(0);
        }

        cursor.close();
        return status;
    }

//    update donation item status
    public boolean updateDonationStatus(int donationID, String status){
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("Status", status);

        int result = db.update(
                "Donation",
                values,
                "DonationID=?",
                new String[]{String.valueOf(donationID)}
        );

        return result > 0;
    }

    //Only available items
    public Cursor getAvailableDonations(){
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM Donation WHERE Status='Available'",
                null
        );
    }

    // My Donations
    public Cursor getUserDonations(int personID){
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM Donation WHERE PersonID=?",
                new String[]{String.valueOf(personID)}
        );
    }

    // Delete
    public boolean deleteDonation(int donationID){
        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "Donation",
                "DonationID=?",
                new String[]{String.valueOf(donationID)}
        );

        return result > 0;
    }

    // Update
    public boolean updateDonation(
            int id,
            String foodName,
            int categoryID,
            int quantity,
            String expiry,
            String time,
            double price
    ){
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("FoodName", foodName);
        values.put("CategoryID", categoryID);
        values.put("Quantity", quantity);
        values.put("ExpiryDate", expiry);
        values.put("AvailableTime", time);
        values.put("Price", price);

        int result = db.update(
                "Donation",
                values,
                "DonationID=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    // Get by ID
    public Cursor getDonationById(int donationID){
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM Donation WHERE DonationID=?",
                new String[]{String.valueOf(donationID)}
        );
    }

    //Filter category
    public Cursor getDonationsByCategoryName(String categoryName){
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT D.* FROM Donation D " +
                        "JOIN Category C ON D.CategoryID = C.CategoryID " +
                        "WHERE C.CategoryName=?",
                new String[]{categoryName}
        );
    }

    //Get CategoryID
    public int getCategoryId(String categoryName){
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT CategoryID FROM Category WHERE CategoryName=?",
                new String[]{categoryName}
        );

        if(cursor.moveToFirst()){
            int id = cursor.getInt(0);
            cursor.close();
            return id;
        }

        cursor.close();

        // dont have category → insert new ones
        ContentValues values = new ContentValues();
        values.put("CategoryName", categoryName);

        long id = db.insert("Category", null, values);

        return (int) id;
    }
    //Get category name
    public String getCategoryName(int categoryID){
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT CategoryName FROM Category WHERE CategoryID=?",
                new String[]{String.valueOf(categoryID)}
        );

        if(cursor.moveToFirst()){
            String name = cursor.getString(0);
            cursor.close();
            return name;
        }

        cursor.close();
        return "";
    }
    // Get ALL categories (for Spinner)
    public Cursor getAllCategories(){
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM Category",
                null
        );
    }



// RECIPIENT - BROWSING


    public Cursor searchAvailableDonations(String keyword){
        SQLiteDatabase db = this.getReadableDatabase();

        if(keyword == null || keyword.trim().isEmpty()){
            return db.rawQuery(
                    "SELECT D.DonationID, D.PersonID, D.FoodName, D.CategoryID, D.Quantity, " +
                            "D.ExpiryDate, D.AvailableTime, D.PriceType, D.Price, D.Status, " +
                            "P.FirstName, P.LastName, C.CategoryName " +
                            "FROM Donation D " +
                            "JOIN Person P ON D.PersonID = P.PersonID " +
                            "LEFT JOIN Category C ON D.CategoryID = C.CategoryID " +
                            "WHERE D.Status='Available' " +
                            "ORDER BY D.DonationID DESC",
                    null
            );
        }

        String search = "%" + keyword.trim() + "%";

        return db.rawQuery(
                "SELECT D.DonationID, D.PersonID, D.FoodName, D.CategoryID, D.Quantity, " +
                        "D.ExpiryDate, D.AvailableTime, D.PriceType, D.Price, D.Status, " +
                        "P.FirstName, P.LastName, C.CategoryName " +
                        "FROM Donation D " +
                        "JOIN Person P ON D.PersonID = P.PersonID " +
                        "LEFT JOIN Category C ON D.CategoryID = C.CategoryID " +
                        "WHERE D.Status='Available' " +
                        "AND (D.FoodName LIKE ? OR C.CategoryName LIKE ?) " +
                        "ORDER BY D.DonationID DESC",
                new String[]{search, search}
        );
    }

    public Cursor getDonationDetailsForRecipient(int donationID){
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT D.DonationID, D.PersonID, D.FoodName, D.CategoryID, D.Quantity, " +
                        "D.ExpiryDate, D.AvailableTime, D.PriceType, D.Price, D.Status, " +
                        "P.FirstName, P.LastName, P.Phone, P.Address, C.CategoryName " +
                        "FROM Donation D " +
                        "JOIN Person P ON D.PersonID = P.PersonID " +
                        "LEFT JOIN Category C ON D.CategoryID = C.CategoryID " +
                        "WHERE D.DonationID=?",
                new String[]{String.valueOf(donationID)}
        );
    }


// RECIPIENT - REQUEST


    public boolean hasPendingRequest(int donationID, int recipientPersonID){
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM Request WHERE DonationID=? AND RecipientPersonID=? AND RequestStatus='Pending'",
                new String[]{String.valueOf(donationID), String.valueOf(recipientPersonID)}
        );

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean submitRequest(int donationID, int recipientPersonID,
                                 String requestType, String requestDate, String note){
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("DonationID", donationID);
        values.put("RecipientPersonID", recipientPersonID);
        values.put("RequestType", requestType);
        values.put("RequestStatus", "Pending");
        values.put("RequestDate", requestDate);
        values.put("Note", note);

        long result = db.insert("Request", null, values);
        return result != -1;
    }

    public Cursor getRecipientRequests(int recipientPersonID){
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT R.RequestID, R.DonationID, R.RecipientPersonID, R.RequestType, " +
                        "R.RequestStatus, R.RequestDate, R.Note, " +
                        "D.FoodName, D.Quantity, D.ExpiryDate, D.PriceType, D.Price, D.AvailableTime, " +
                        "P.FirstName, P.LastName, C.CategoryName " +
                        "FROM Request R " +
                        "JOIN Donation D ON R.DonationID = D.DonationID " +
                        "JOIN Person P ON D.PersonID = P.PersonID " +
                        "LEFT JOIN Category C ON D.CategoryID = C.CategoryID " +
                        "WHERE R.RecipientPersonID=? " +
                        "ORDER BY R.RequestID DESC",
                new String[]{String.valueOf(recipientPersonID)}
        );
    }

    //Available items, excluding current owner's items
    public Cursor getAvailableDonationsExcept(int excludePersonId){
        SQLiteDatabase db = this.getReadableDatabase();

        //If it doesnt have personID, old list
        if(excludePersonId < 0){
            return db.rawQuery(
                    "SELECT D.DonationID, D.PersonID, D.FoodName, D.CategoryID, D.Quantity, "
                    + "D.ExpiryDate, D.AvailableTime, D.PriceType, D.Price, D.Status, "
                    + "P.FirstName, P.LastName, C.CategoryName "
                    + "FROM Donation D "
                    + "JOIN Person P ON D.PersonID = P.PersonID "
                    + "LEFT JOIN Category C ON D.CategoryID = C.CategoryID "
                    + "WHERE D.Status='Available' "
                    + "ORDER BY D.DonationID DESC",
                    null
            );
        }
        //personId -> remove

        return db.rawQuery(
                "SELECT D.DonationID, D.PersonID, D.FoodName, D.CategoryID, D.Quantity, " +
                        "D.ExpiryDate, D.AvailableTime, D.PriceType, D.Price, D.Status, " +
                        "P.FirstName, P.LastName, C.CategoryName " +
                        "FROM Donation D " +
                        "JOIN Person P ON D.PersonID = P.PersonID " +
                        "LEFT JOIN Category C ON D.CategoryID = C.CategoryID " +
                        "WHERE D.Status='Available' AND D.PersonID <> ? " +
                        "ORDER BY D.DonationID DESC",
                new String[]{ String.valueOf(excludePersonId) }
        );

    }
    //=======================
    // Search available items (by keyword on FoodName / Category), excluding owner
    //=========================

    public Cursor searchAvailableDonations(String keyword, int excludePersonId){
        SQLiteDatabase db = this.getReadableDatabase();

        // Build exclude conditions
        String excludeClause = (excludePersonId >= 0) ? " AND D.PersonID <> ? " : "";
        String[] argsNoKeyword = (excludePersonId >= 0)
                ? new String[]{ String.valueOf(excludePersonId) }
                : null;

        if (keyword == null || keyword.trim().isEmpty()){
            // no keyword -> filter with status, exclude owner
            return db.rawQuery(
                    "SELECT D.DonationID, D.PersonID, D.FoodName, D.CategoryID, D.Quantity, " +
                            "D.ExpiryDate, D.AvailableTime, D.PriceType, D.Price, D.Status, " +
                            "P.FirstName, P.LastName, C.CategoryName " +
                            "FROM Donation D " +
                            "JOIN Person P ON D.PersonID = P.PersonID " +
                            "LEFT JOIN Category C ON D.CategoryID = C.CategoryID " +
                            "WHERE D.Status='Available' " + excludeClause +
                            "ORDER BY D.DonationID DESC",
                    argsNoKeyword
            );
        }

        //with keyword
        String search = "%" + keyword.trim() + "%";
        if (excludePersonId >= 0){
            return db.rawQuery(
                    "SELECT D.DonationID, D.PersonID, D.FoodName, D.CategoryID, D.Quantity, " +
                            "D.ExpiryDate, D.AvailableTime, D.PriceType, D.Price, D.Status, " +
                            "P.FirstName, P.LastName, C.CategoryName " +
                            "FROM Donation D " +
                            "JOIN Person P ON D.PersonID = P.PersonID " +
                            "LEFT JOIN Category C ON D.CategoryID = C.CategoryID " +
                            "WHERE D.Status='Available' " +
                            "AND (D.FoodName LIKE ? OR C.CategoryName LIKE ?) " +
                            "AND D.PersonID <> ? " +
                            "ORDER BY D.DonationID DESC",
                    new String[]{ search, search, String.valueOf(excludePersonId) }
            );
        } else {
            return db.rawQuery(
                    "SELECT D.DonationID, D.PersonID, D.FoodName, D.CategoryID, D.Quantity, " +
                            "D.ExpiryDate, D.AvailableTime, D.PriceType, D.Price, D.Status, " +
                            "P.FirstName, P.LastName, C.CategoryName " +
                            "FROM Donation D " +
                            "JOIN Person P ON D.PersonID = P.PersonID " +
                            "LEFT JOIN Category C ON D.CategoryID = C.CategoryID " +
                            "WHERE D.Status='Available' " +
                            "AND (D.FoodName LIKE ? OR C.CategoryName LIKE ?) " +
                            "ORDER BY D.DonationID DESC",
                    new String[]{ search, search }
            );
        }
    }


}