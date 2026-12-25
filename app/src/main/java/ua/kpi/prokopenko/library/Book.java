package ua.kpi.prokopenko.library;

public class Book {
    private long id;
    private final String title;
    private final String author;
    private final String genre;
    private final int year;
    private final int pages;
    private final boolean read;

    public Book(long id, String title, String author, String genre,
                int year, int pages, boolean read) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.year = year;
        this.pages = pages;
        this.read = read;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public int getYear() { return year; }
    public int getPages() { return pages; }
    public boolean isRead() { return read; }
}
