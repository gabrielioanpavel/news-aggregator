import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;

public class Subtasks {
    static class allArticles implements Runnable {
        @Override
        public void run() {
            try {
                Article[] articles = Tema1.filteredArticles.toArray(new Article[0]);

                Arrays.sort(articles, (article1, article2) -> {
                    int x = article2.getPublished().compareTo(article1.getPublished());

                    return (x != 0) ? x : article1.getUuid().compareTo(article2.getUuid());
                });

                BufferedWriter bw = new BufferedWriter(new FileWriter("all_articles.txt"));

                for (Article article : articles) {
                    bw.write(article.getUuid() + " " + article.getPublished() + "\n");
                }

                bw.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    static class keywordsCount implements Runnable {
        @Override
        public void run() {
            try {
                @SuppressWarnings("unchecked")
                Entry<String, AtomicInteger>[] wordsOfInterest = Tema1.wordsOfInterestBucket.entrySet().toArray(new Entry[0]);

                Arrays.sort(wordsOfInterest, (entry1, entry2) -> {
                    int x = entry2.getValue().get() - entry1.getValue().get();

                    return (x != 0) ? x : entry1.getKey().compareTo(entry2.getKey());
                });

                BufferedWriter bw = new BufferedWriter(new FileWriter("keywords_count.txt"));

                for (Entry<String, AtomicInteger> entry : wordsOfInterest) {
                    bw.write(entry.getKey() + " " + entry.getValue().get() + "\n");
                }

                bw.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    static class Reports implements Runnable {
        @Override
        public void run() {
            try {
                BufferedWriter bw = new BufferedWriter(new FileWriter("reports.txt"));

                bw.write("duplicates_found - " + (Tema1.A - Tema1.filteredArticles.size()) + "\n");
                bw.write("unique_articles - " + Tema1.filteredArticles.size() + "\n");

                // best_author
                HashMap<String, Integer> cntAuthors = new HashMap<>();

                for (Article article : Tema1.filteredArticles) {
                    String author = article.getAuthor();

                    cntAuthors.put(author, cntAuthors.getOrDefault(author, 0) + 1);
                }

                Entry<String, Integer> bestAuthor = null;

                for (Entry<String, Integer> e : cntAuthors.entrySet()) {
                    if (bestAuthor == null || (e.getValue() > bestAuthor.getValue() ||
                    (e.getValue().equals(bestAuthor.getValue()) && e.getKey().compareTo(bestAuthor.getKey()) < 0))) {
                        bestAuthor = e;
                    } 
                }

                bw.write("best_author - " + bestAuthor.getKey() + " " + bestAuthor.getValue() + "\n");

                // top_language
                String bestLanguage = "";
                int bestCnt = -1;

                for (String language : Tema1.languagesBucket.keySet()) {
                    int cnt = Tema1.languagesBucket.get(language).size();

                    if (cnt > bestCnt || (cnt == bestCnt && language.compareTo(bestLanguage) < 0)) {
                        bestCnt = cnt;
                        bestLanguage = language;
                    }
                }

                bw.write("top_language - " + bestLanguage + " " + bestCnt + "\n");

                // top_category
                String bestCategory = "";
                bestCnt = -1;

                for (String category : Tema1.categoriesBucket.keySet()) {
                    int cnt = Tema1.categoriesBucket.get(category).size();

                    if (cnt > bestCnt || (cnt == bestCnt && category.compareTo(bestCategory) < 0)) {
                        bestCnt = cnt;
                        bestCategory = category;
                    }
                }

                bw.write("top_category - " + bestCategory.replace(",", "").replace(" ", "_") + " " + bestCnt + "\n");

                // most_recent_article
                Article mrArticle = Tema1.filteredArticles.get(0);

                for (Article article : Tema1.filteredArticles) {
                    int x = article.getPublished().compareTo(mrArticle.getPublished());

                    if ((x > 0) || (x == 0 && article.getUuid().compareTo(mrArticle.getUuid()) < 0)) {
                        mrArticle = article;
                    }
                }

                bw.write("most_recent_article - " + mrArticle.getPublished() + " " + mrArticle.getUrl() + "\n");

                // top_keyword_en
                Entry<String, AtomicInteger> bestKeyword = null;

                for (Entry<String, AtomicInteger> e : Tema1.wordsOfInterestBucket.entrySet()) {
                    if (bestKeyword == null) {
                        bestKeyword = e;
                    } else {
                        int x = e.getValue().get() - bestKeyword.getValue().get();

                        if (x > 0 || (x == 0 && e.getKey().compareTo(bestKeyword.getKey()) < 0)) {
                            bestKeyword = e;
                        }
                    }
                }

                bw.write("top_keyword_en - " + bestKeyword.getKey() + " " + bestKeyword.getValue().get() + "\n");

                bw.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}