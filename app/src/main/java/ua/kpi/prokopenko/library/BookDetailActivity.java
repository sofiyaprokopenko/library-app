package ua.kpi.prokopenko.library;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.Calendar;
import java.util.Map;

public class BookDetailActivity extends Activity {
    public static final String EXTRA_MODE = "mode";
    public static final String EXTRA_ID = "book_id";
    public static final String MODE_VIEW = "view";
    public static final String MODE_EDIT = "edit";
    public static final String MODE_CREATE = "create";
    private static final String TAG = "BookDetail";

    private BookDao dao;
    private String mode;
    private long bookId;

    private EditText editTitle;
    private EditText editAuthor;
    private EditText editYear;
    private EditText editPages;
    private Spinner spinnerGenre;
    private CheckBox checkRead;
    private Button buttonSave;
    private Button buttonEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);
        if (getActionBar() != null) {
            getActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dao = new BookDao(this);
        editTitle = (EditText) findViewById(R.id.editTitle);
        editAuthor = (EditText) findViewById(R.id.editAuthor);
        editYear = (EditText) findViewById(R.id.editYear);
        editPages = (EditText) findViewById(R.id.editPages);
        spinnerGenre = (Spinner) findViewById(R.id.spinnerGenre);
        checkRead = (CheckBox) findViewById(R.id.checkRead);
        buttonSave = (Button) findViewById(R.id.buttonSave);
        buttonEdit = (Button) findViewById(R.id.buttonEdit);

        bookId = getIntent().getLongExtra(EXTRA_ID, 0);
        mode = getIntent().getStringExtra(EXTRA_MODE);
        if (savedInstanceState != null) {
            mode = savedInstanceState.getString(EXTRA_MODE);
        }
        if (mode == null) mode = MODE_CREATE;

        buttonSave.setOnClickListener(v -> save());
        buttonEdit.setOnClickListener(v -> applyMode(MODE_EDIT));

        if (!MODE_CREATE.equals(mode) && !loadBook()) {
            return;
        }
        applyMode(mode);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(EXTRA_MODE, mode);
    }

    @Override
    protected void onDestroy() {
        dao.close();
        super.onDestroy();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean loadBook() {
        try {
            Book book = dao.findById(bookId);
            if (book == null) {
                showError(new IllegalStateException("No book with id " + bookId));
                finish();
                return false;
            }
            editTitle.setText(book.getTitle());
            editAuthor.setText(book.getAuthor());
            editYear.setText(String.valueOf(book.getYear()));
            editPages.setText(String.valueOf(book.getPages()));
            checkRead.setChecked(book.isRead());

            @SuppressWarnings("unchecked")
            ArrayAdapter<CharSequence> genres = (ArrayAdapter<CharSequence>) spinnerGenre.getAdapter();
            spinnerGenre.setSelection(Math.max(0, genres.getPosition(book.getGenre())));
            return true;
        } catch (RuntimeException e) {
            showError(e);
            finish();
            return false;
        }
    }

    private void applyMode(String newMode) {
        mode = newMode;
        boolean editable = !MODE_VIEW.equals(mode);

        View[] inputs = {editTitle, editAuthor, editYear, editPages, spinnerGenre, checkRead};
        for (View input : inputs) {
            input.setEnabled(editable);
        }
        buttonSave.setVisibility(editable ? View.VISIBLE : View.GONE);
        buttonEdit.setVisibility(editable ? View.GONE : View.VISIBLE);

        if (MODE_CREATE.equals(mode)) {
            setTitle(R.string.title_create);
        } else if (MODE_EDIT.equals(mode)) {
            setTitle(R.string.title_edit);
        } else {
            setTitle(R.string.title_view);
        }
    }

    private void save() {
        String title = editTitle.getText().toString();
        String author = editAuthor.getText().toString();
        String year = editYear.getText().toString();
        String pages = editPages.getText().toString();

        Map<BookValidator.Field, String> errors = BookValidator.validate(
                title, author, year, pages, Calendar.getInstance().get(Calendar.YEAR));

        editTitle.setError(errors.get(BookValidator.Field.TITLE));
        editAuthor.setError(errors.get(BookValidator.Field.AUTHOR));
        editYear.setError(errors.get(BookValidator.Field.YEAR));
        editPages.setError(errors.get(BookValidator.Field.PAGES));
        if (!errors.isEmpty()) {
            Toast.makeText(this, R.string.error_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        Book book = new Book(bookId, title.trim(), author.trim(),
                spinnerGenre.getSelectedItem().toString(),
                BookValidator.parseNumber(year), BookValidator.parseNumber(pages),
                checkRead.isChecked());
        try {
            if (MODE_CREATE.equals(mode)) {
                dao.insert(book);
            } else if (!dao.update(book)) {
                Toast.makeText(this, R.string.error_request, Toast.LENGTH_LONG).show();
                return;
            }
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
            finish();
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void showError(Exception e) {
        Log.e(TAG, "Database error", e);
        Toast.makeText(this, R.string.error_request, Toast.LENGTH_LONG).show();
    }
}
