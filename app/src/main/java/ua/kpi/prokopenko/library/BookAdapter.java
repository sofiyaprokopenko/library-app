package ua.kpi.prokopenko.library;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class BookAdapter extends BaseAdapter {

    public interface Listener {
        void onOpen(Book book);
        void onEdit(Book book);
        void onDelete(Book book);
    }

    private final LayoutInflater inflater;
    private final Listener listener;
    private final List<Book> books = new ArrayList<>();

    public BookAdapter(Context context, Listener listener) {
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    public void setBooks(List<Book> newBooks) {
        books.clear();
        books.addAll(newBooks);
        notifyDataSetChanged();
    }

    @Override public int getCount() { return books.size(); }
    @Override public Book getItem(int position) { return books.get(position); }
    @Override public long getItemId(int position) { return books.get(position).getId(); }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView != null ? convertView
                : inflater.inflate(R.layout.item_book, parent, false);
        Book book = getItem(position);

        ((TextView) row.findViewById(R.id.textTitle)).setText(book.getTitle());
        ((TextView) row.findViewById(R.id.textInfo))
                .setText(book.getAuthor() + " · " + book.getGenre() + " · " + book.getYear());
        ((TextView) row.findViewById(R.id.textStatus))
                .setText(book.isRead() ? "✓ Прочитана" : "Не прочитана");

        row.findViewById(R.id.itemContent).setOnClickListener(v -> listener.onOpen(book));
        row.findViewById(R.id.buttonEdit).setOnClickListener(v -> listener.onEdit(book));
        row.findViewById(R.id.buttonDelete).setOnClickListener(v -> listener.onDelete(book));
        return row;
    }
}
