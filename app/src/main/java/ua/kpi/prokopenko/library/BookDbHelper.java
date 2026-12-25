package ua.kpi.prokopenko.library;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BookDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "library.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE = "books";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_AUTHOR = "author";
    public static final String COL_GENRE = "genre";
    public static final String COL_YEAR = "year";
    public static final String COL_PAGES = "pages";
    public static final String COL_IS_READ = "is_read";

    private static final String SQL_CREATE =
            "CREATE TABLE books ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "title TEXT NOT NULL CHECK (length(trim(title)) > 0), "
            + "author TEXT NOT NULL CHECK (length(trim(author)) > 0), "
            + "genre TEXT NOT NULL, "
            + "year INTEGER NOT NULL CHECK (year >= 1450), "
            + "pages INTEGER NOT NULL CHECK (pages BETWEEN 1 AND 10000), "
            + "is_read INTEGER NOT NULL DEFAULT 0 CHECK (is_read IN (0, 1)))";

    public BookDbHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE);
        String insert = "INSERT INTO books (title, author, genre, year, pages, is_read) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        db.execSQL(insert, new Object[]{"Кобзар", "Тарас Шевченко", "Поезія", 1840, 114, 1});
        db.execSQL(insert, new Object[]{"Тигролови", "Іван Багряний", "Роман", 1944, 288, 0});
        db.execSQL(insert, new Object[]{"Кайдашева сім'я", "Іван Нечуй-Левицький", "Повість", 1879, 192, 1});
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS books");
        onCreate(db);
    }
}
