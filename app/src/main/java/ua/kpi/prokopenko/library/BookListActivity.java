package ua.kpi.prokopenko.library;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class BookListActivity extends Activity implements BookAdapter.Listener {
    private static final String TAG = "BookList";

    private BookDao dao;
    private BookAdapter adapter;
    private EditText editSearch;
    private TextView textStats;
    private TextView textEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_list);

        dao = new BookDao(this);
        adapter = new BookAdapter(this, this);
        editSearch = (EditText) findViewById(R.id.editSearch);
        textStats = (TextView) findViewById(R.id.textStats);
        textEmpty = (TextView) findViewById(R.id.textEmpty);

        ListView list = (ListView) findViewById(R.id.listBooks);
        list.setAdapter(adapter);
        list.setEmptyView(textEmpty);

        findViewById(R.id.buttonAdd).setOnClickListener(
                v -> openDetails(BookDetailActivity.MODE_CREATE, 0));

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { loadBooks(); }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooks();
    }

    @Override
    protected void onDestroy() {
        dao.close();
        super.onDestroy();
    }

    private void loadBooks() {
        try {
            String query = editSearch.getText().toString();
            List<Book> books = dao.search(query);
            adapter.setBooks(books);

            int read = 0;
            for (Book b : books) {
                if (b.isRead()) read++;
            }
            textStats.setText(getString(R.string.stats, books.size(), read));
            textEmpty.setText(query.trim().isEmpty() ? R.string.empty_list : R.string.nothing_found);
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void openDetails(String mode, long bookId) {
        Intent intent = new Intent(this, BookDetailActivity.class);
        intent.putExtra(BookDetailActivity.EXTRA_MODE, mode);
        intent.putExtra(BookDetailActivity.EXTRA_ID, bookId);
        startActivity(intent);
    }

    @Override
    public void onOpen(Book book) {
        openDetails(BookDetailActivity.MODE_VIEW, book.getId());
    }

    @Override
    public void onEdit(Book book) {
        openDetails(BookDetailActivity.MODE_EDIT, book.getId());
    }

    @Override
    public void onDelete(Book book) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, book.getTitle()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteBook(book))
                .show();
    }

    private void deleteBook(Book book) {
        try {
            if (dao.delete(book.getId())) {
                Toast.makeText(this, R.string.deleted, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.error_request, Toast.LENGTH_LONG).show();
            }
            loadBooks();
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void showError(Exception e) {
        Log.e(TAG, "Database error", e);
        Toast.makeText(this, R.string.error_request, Toast.LENGTH_LONG).show();
    }
}
