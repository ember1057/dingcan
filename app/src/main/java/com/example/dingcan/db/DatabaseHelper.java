package com.example.dingcan.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.dingcan.utils.Constants;
import com.example.dingcan.utils.MockDataProvider;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static DatabaseHelper instance;
    private static Context appContext;

    private static final String CREATE_TABLE_MERCHANTS =
            "CREATE TABLE merchants (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL, " +
            "logo_res_id TEXT, " +
            "rating REAL DEFAULT 4.5, " +
            "monthly_sales INTEGER DEFAULT 0, " +
            "min_price REAL DEFAULT 0, " +
            "delivery_fee REAL DEFAULT 0, " +
            "delivery_time TEXT DEFAULT '30分钟', " +
            "distance TEXT DEFAULT '0km', " +
            "announcement TEXT, " +
            "is_open INTEGER DEFAULT 1, " +
            "category_tag TEXT, " +
            "banner_res_id TEXT)";

    private static final String CREATE_TABLE_CATEGORIES =
            "CREATE TABLE categories (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL, " +
            "merchant_id INTEGER NOT NULL, " +
            "sort_order INTEGER DEFAULT 0, " +
            "FOREIGN KEY (merchant_id) REFERENCES merchants(id))";

    private static final String CREATE_TABLE_DISHES =
            "CREATE TABLE dishes (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL, " +
            "price REAL NOT NULL, " +
            "original_price REAL, " +
            "image_res_id TEXT, " +
            "description TEXT, " +
            "merchant_id INTEGER NOT NULL, " +
            "category_id INTEGER, " +
            "monthly_sales INTEGER DEFAULT 0, " +
            "rating REAL DEFAULT 4.5, " +
            "is_recommended INTEGER DEFAULT 0, " +
            "calories INTEGER, " +
            "protein REAL, " +
            "fat REAL, " +
            "carbs REAL, " +
            "FOREIGN KEY (merchant_id) REFERENCES merchants(id), " +
            "FOREIGN KEY (category_id) REFERENCES categories(id))";

    private static final String CREATE_TABLE_ORDERS =
            "CREATE TABLE orders (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "order_number TEXT NOT NULL UNIQUE, " +
            "merchant_id INTEGER NOT NULL, " +
            "merchant_name TEXT NOT NULL, " +
            "total_price REAL NOT NULL, " +
            "delivery_fee REAL DEFAULT 0, " +
            "status TEXT DEFAULT 'pending', " +
            "created_at TEXT NOT NULL, " +
            "address TEXT, " +
            "note TEXT)";

    private static final String CREATE_TABLE_ORDER_ITEMS =
            "CREATE TABLE order_items (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "order_id INTEGER NOT NULL, " +
            "dish_id INTEGER NOT NULL, " +
            "dish_name TEXT NOT NULL, " +
            "price REAL NOT NULL, " +
            "quantity INTEGER NOT NULL DEFAULT 1, " +
            "FOREIGN KEY (order_id) REFERENCES orders(id))";

    private static final String CREATE_TABLE_CART =
            "CREATE TABLE cart (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "user_id TEXT DEFAULT '" + Constants.DEFAULT_USER_ID + "', " +
            "dish_id INTEGER NOT NULL, " +
            "dish_name TEXT NOT NULL, " +
            "price REAL NOT NULL, " +
            "quantity INTEGER NOT NULL DEFAULT 1, " +
            "merchant_id INTEGER NOT NULL, " +
            "merchant_name TEXT NOT NULL, " +
            "image_res_id TEXT)";

    private static final String CREATE_TABLE_USER_PROFILE =
            "CREATE TABLE user_profile (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "user_id TEXT DEFAULT '" + Constants.DEFAULT_USER_ID + "' UNIQUE, " +
            "nickname TEXT, " +
            "phone TEXT, " +
            "avatar_res_id TEXT, " +
            "default_address TEXT)";

    private DatabaseHelper(Context context) {
        super(context, Constants.DB_NAME, null, Constants.DB_VERSION);
    }

    /**
     * 初始化单例（使用Application Context避免内存泄漏）
     */
    public static synchronized void init(Context context) {
        if (instance == null) {
            appContext = context.getApplicationContext();
            instance = new DatabaseHelper(appContext);
        }
    }

    /**
     * 获取单例（需先调用init）
     */
    public static synchronized DatabaseHelper getInstance() {
        if (instance == null) {
            throw new IllegalStateException("DatabaseHelper not initialized. Call init() first.");
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_MERCHANTS);
        db.execSQL(CREATE_TABLE_CATEGORIES);
        db.execSQL(CREATE_TABLE_DISHES);
        db.execSQL(CREATE_TABLE_ORDERS);
        db.execSQL(CREATE_TABLE_ORDER_ITEMS);
        db.execSQL(CREATE_TABLE_CART);
        db.execSQL(CREATE_TABLE_USER_PROFILE);

        MockDataProvider.insertMockData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 简化处理：删除重建（后续可优化为迁移逻辑）
        db.execSQL("DROP TABLE IF EXISTS order_items");
        db.execSQL("DROP TABLE IF EXISTS orders");
        db.execSQL("DROP TABLE IF EXISTS cart");
        db.execSQL("DROP TABLE IF EXISTS dishes");
        db.execSQL("DROP TABLE IF EXISTS categories");
        db.execSQL("DROP TABLE IF EXISTS user_profile");
        db.execSQL("DROP TABLE IF EXISTS merchants");
        onCreate(db);
    }
}
