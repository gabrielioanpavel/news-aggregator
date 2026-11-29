import java.util.ArrayList;

public class Article {
    private String uuid;
    private String title;
    private String author;
    private String url;
    private String text;
    private String published;
    private String language;
    private ArrayList<String> categories;

    public Article() {}

    public Article(String uuid, String title, String author, String url, String text, String published,
        String language, ArrayList<String> categories) {
            this.uuid = uuid;
            this.title = title;
            this.author = author;
            this.url = url;
            this.text = text;
            this.published = published;
            this.language = language;
            this.categories = categories;
        }

    public String getUuid() { return this.uuid; }
    public String getTitle() { return this.title; }
    public String getAuthor() { return this.author; }
    public String getUrl() { return this.url; }
    public String getText() { return this.text; }
    public String getPublished() { return this.published; }
    public String getLanguage() { return this.language; }
    public ArrayList<String> getCategories() { return this.categories; }

    @Override
    public String toString() {
        return uuid + "\n" + title + "\n" + author + "\n" + url + "\n" + text + "\n" + published + "\n" + language + "\n" + categories + "\n\n";
    }
}
