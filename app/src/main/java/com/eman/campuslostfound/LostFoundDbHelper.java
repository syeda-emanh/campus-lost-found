package com.eman.campuslostfound;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class LostFoundDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CampusLostFound.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_ITEMS = "items";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_TYPE = "type"; // "LOST" or "FOUND"
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_CONTACT_EMAIL = "contact_email";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_STATUS = "status"; // "Open" or "Claimed"

    public LostFoundDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_ITEMS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TITLE + " TEXT, "
                + COLUMN_CATEGORY + " TEXT, "
                + COLUMN_TYPE + " TEXT, "
                + COLUMN_LOCATION + " TEXT, "
                + COLUMN_DATE + " TEXT, "
                + COLUMN_CONTACT_EMAIL + " TEXT, "
                + COLUMN_DESCRIPTION + " TEXT, "
                + COLUMN_STATUS + " TEXT)";
        db.execSQL(CREATE_TABLE);

        seedInitialData(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        insertSeedItem(db, "MacBook Air M2 (Midnight Blue)", "Electronics", "LOST", "Main Library Floor 2", "2025-02-24", "alex.morgan@campus.edu", "Left near the study cubicles on the 2nd floor.", "Open");
        insertSeedItem(db, "Blue Leather Wallet / ID Card", "Cards & IDs", "LOST", "Student Union Cafeteria", "2025-02-23", "jordan.lee@campus.edu", "Contains Student ID and driver license.", "Open");
        insertSeedItem(db, "Apple AirPods Pro Case", "Electronics", "FOUND", "Science Complex Lab 3", "2025-02-22", "tech.office@campus.edu", "Handed into the Science Lab office.", "Open");
        insertSeedItem(db, "Car Keys with Texas Keychain", "Keys & Badges", "FOUND", "North Campus Parking B", "2025-02-21", "security@campus.edu", "Found near spot 42 in parking B.", "Claimed");
        insertSeedItem(db, "North Face Black Backpack", "Bags & Backpacks", "LOST", "Engineering Building Room 101", "2025-02-20", "sam.taylor@campus.edu", "Black backpack containing notebooks and charger.", "Open");
        insertSeedItem(db, "Calculus & Linear Algebra Textbook", "Books & Stationary", "FOUND", "Campus Quad Benches", "2025-02-19", "library@campus.edu", "Hardcover textbook found on bench.", "Open");
    }

    private void insertSeedItem(SQLiteDatabase db, String title, String category, String type, String location, String date, String email, String desc, String status) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TITLE, title);
        cv.put(COLUMN_CATEGORY, category);
        cv.put(COLUMN_TYPE, type);
        cv.put(COLUMN_LOCATION, location);
        cv.put(COLUMN_DATE, date);
        cv.put(COLUMN_CONTACT_EMAIL, email);
        cv.put(COLUMN_DESCRIPTION, desc);
        cv.put(COLUMN_STATUS, status);
        db.insert(TABLE_ITEMS, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        onCreate(db);
    }

    public long insertItem(ItemModel item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TITLE, item.getTitle());
        cv.put(COLUMN_CATEGORY, item.getCategory());
        cv.put(COLUMN_TYPE, item.getType());
        cv.put(COLUMN_LOCATION, item.getLocation());
        cv.put(COLUMN_DATE, item.getDate());
        cv.put(COLUMN_CONTACT_EMAIL, item.getContactEmail());
        cv.put(COLUMN_DESCRIPTION, item.getDescription());
        cv.put(COLUMN_STATUS, item.getStatus());

        return db.insert(TABLE_ITEMS, null, cv);
    }

    public List<ItemModel> getAllItems() {
        return getItemsByQuery("SELECT * FROM " + TABLE_ITEMS + " ORDER BY " + COLUMN_ID + " DESC", null);
    }

    public List<ItemModel> getItemsByType(String type) {
        if ("ALL".equalsIgnoreCase(type)) {
            return getAllItems();
        }
        return getItemsByQuery("SELECT * FROM " + TABLE_ITEMS + " WHERE " + COLUMN_TYPE + " = ? ORDER BY " + COLUMN_ID + " DESC", new String[]{type});
    }

    public List<ItemModel> searchItems(String keyword) {
        String query = "%" + keyword + "%";
        return getItemsByQuery("SELECT * FROM " + TABLE_ITEMS + " WHERE " + COLUMN_TITLE + " LIKE ? OR " + COLUMN_LOCATION + " LIKE ? OR " + COLUMN_CATEGORY + " LIKE ? ORDER BY " + COLUMN_ID + " DESC", new String[]{query, query, query});
    }

    private List<ItemModel> getItemsByQuery(String sql, String[] args) {
        List<ItemModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, args);

        if (cursor.moveToFirst()) {
            do {
                ItemModel item = new ItemModel(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTACT_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS))
                );
                list.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int updateItem(ItemModel item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_TITLE, item.getTitle());
        cv.put(COLUMN_CATEGORY, item.getCategory());
        cv.put(COLUMN_TYPE, item.getType());
        cv.put(COLUMN_LOCATION, item.getLocation());
        cv.put(COLUMN_DATE, item.getDate());
        cv.put(COLUMN_CONTACT_EMAIL, item.getContactEmail());
        cv.put(COLUMN_DESCRIPTION, item.getDescription());
        cv.put(COLUMN_STATUS, item.getStatus());

        return db.update(TABLE_ITEMS, cv, COLUMN_ID + " = ?", new String[]{String.valueOf(item.getId())});
    }

    public int updateItemStatus(int id, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_STATUS, status);
        return db.update(TABLE_ITEMS, cv, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int deleteItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_ITEMS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int getReportedCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ITEMS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public int getRecoveredCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ITEMS + " WHERE " + COLUMN_STATUS + " = ?", new String[]{"Claimed"});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
}