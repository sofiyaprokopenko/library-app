package ua.kpi.prokopenko.library;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BookDao {
    private final BookDbHelper helper;

    public BookDao(Context context) {
        helper = new BookDbHelper(context);
    }

    public long insert(Book book) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insertOrThrow(BookDbHelper.TABLE, null, toValues(book));
    }

    public List<Book> findAll() {
        List<Book> books = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(BookDbHelper.TABLE, null, null, null, null, null, null)) {
            while (c.moveToNext()) {
                books.add(fromCursor(c));
            }
        }
        Collator collator = Collator.getInstance(new Locale("uk", "UA"));
        books.sort((a, b) -> collator.compare(a.getTitle(), b.getTitle()));
        return books;
    }

    public List<Book> search(String query) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<Book> result = new ArrayList<>();
        for (Book b : findAll()) {
            if (b.getTitle().toLowerCase(Locale.ROOT).contains(q)
                    || b.getAuthor().toLowerCase(Locale.ROOT).contains(q)) {
                result.add(b);
            }
        }
        return result;
    }

    public Book findById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(BookDbHelper.TABLE, null, BookDbHelper.COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    public boolean update(Book book) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int rows = db.update(BookDbHelper.TABLE, toValues(book), BookDbHelper.COL_ID + " = ?",
                new String[]{String.valueOf(book.getId())});
        return rows == 1;
    }

    public boolean delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int rows = db.delete(BookDbHelper.TABLE, BookDbHelper.COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        return rows == 1;
    }

    public void close() {
        helper.close();
    }

    private static ContentValues toValues(Book book) {
        ContentValues v = new ContentValues();
        v.put(BookDbHelper.COL_TITLE, book.getTitle());
        v.put(BookDbHelper.COL_AUTHOR, book.getAuthor());
        v.put(BookDbHelper.COL_GENRE, book.getGenre());
        v.put(BookDbHelper.COL_YEAR, book.getYear());
        v.put(BookDbHelper.COL_PAGES, book.getPages());
        v.put(BookDbHelper.COL_IS_READ, book.isRead() ? 1 : 0);
        return v;
    }

    private static Book fromCursor(Cursor c) {
        return new Book(
                c.getLong(c.getColumnIndexOrThrow(BookDbHelper.COL_ID)),
                c.getString(c.getColumnIndexOrThrow(BookDbHelper.COL_TITLE)),
                c.getString(c.getColumnIndexOrThrow(BookDbHelper.COL_AUTHOR)),
                c.getString(c.getColumnIndexOrThrow(BookDbHelper.COL_GENRE)),
                c.getInt(c.getColumnIndexOrThrow(BookDbHelper.COL_YEAR)),
                c.getInt(c.getColumnIndexOrThrow(BookDbHelper.COL_PAGES)),
                c.getInt(c.getColumnIndexOrThrow(BookDbHelper.COL_IS_READ)) == 1);
    }
}
