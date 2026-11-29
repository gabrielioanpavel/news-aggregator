import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

public class Tema1 {
    public static ArrayList<Article> articles, filteredArticles;
    public static ConcurrentLinkedQueue<Article> articlesQ, filteredArticlesQ;
    public static AtomicInteger idx;
    public static ArrayList<String> articlesPaths;
    public static HashSet<String> languages, categories, linkingWords;
    public static ConcurrentHashMap<String, ConcurrentLinkedQueue<String>> categoriesBucket, languagesBucket;
    public static ConcurrentHashMap<String, AtomicInteger> wordsOfInterestBucket;
    public static ArrayList<String> categoriesKeys, languagesKeys;
    public static ConcurrentHashMap<String, Integer> CntId, CntTitle;
    public static int A;
    public static Pattern regexPattern = Pattern.compile("[^a-z]");


    public static void main(String[] args) throws NumberFormatException, IOException, InterruptedException {
        articlesQ = new ConcurrentLinkedQueue<>();
        filteredArticlesQ = new ConcurrentLinkedQueue<>();
        idx = new AtomicInteger(0);
        articlesPaths = new ArrayList<>();
        languages = new HashSet<>();
        categories = new HashSet<>();
        linkingWords = new HashSet<>();
        categoriesBucket = new ConcurrentHashMap<>();
        languagesBucket = new ConcurrentHashMap<>();
        wordsOfInterestBucket = new ConcurrentHashMap<>();
        CntId = new ConcurrentHashMap<>();
        CntTitle = new ConcurrentHashMap<>();
        regexPattern = Pattern.compile("[^a-z]");

        int N = Integer.parseInt(args[0]);
        Path articlesFile = Paths.get(args[1]), auxiliariesFile = Paths.get(args[2]);
        Path articlesParent = articlesFile.getParent(), auxiliariesParent = auxiliariesFile.getParent();
        BufferedReader br = new BufferedReader(new FileReader(articlesFile.toFile()));
        int c = Integer.parseInt(br.readLine());

        A = 0;

        // Parsare

        for (int i = 0; i < c; ++i) {
            String relativePath = br.readLine();
            Path fullPath = null;

            if (articlesParent == null) {
                fullPath = Paths.get(relativePath);
            } else {
                fullPath = articlesParent.resolve(relativePath);
            }

            articlesPaths.add(fullPath.toString());
        }

        br.close();

        br = new BufferedReader(new FileReader(auxiliariesFile.toFile()));
        c = Integer.parseInt(br.readLine());

        String languagesRelativePath = br.readLine(), categoriesRelativePath = br.readLine(),
            linkingWordsRelativePath = br.readLine();

        br.close();

        Path languagesPath, categoriesPath, linkingWordsPath;

        if (auxiliariesParent == null) {
            languagesPath = Paths.get(languagesRelativePath);
            categoriesPath = Paths.get(categoriesRelativePath);
            linkingWordsPath = Paths.get(linkingWordsRelativePath);
        } else {
            languagesPath = auxiliariesParent.resolve(languagesRelativePath);
            categoriesPath = auxiliariesParent.resolve(categoriesRelativePath);
            linkingWordsPath = auxiliariesParent.resolve(linkingWordsRelativePath);
        }

        br = new BufferedReader(new FileReader(languagesPath.toFile()));
        c = Integer.parseInt(br.readLine());

        for (int i = 0; i < c; ++i) {
            languages.add(br.readLine().trim());
        }

        br.close();
        br = new BufferedReader(new FileReader(categoriesPath.toFile()));
        c = Integer.parseInt(br.readLine());

        for (int i = 0; i < c; ++i) {
            categories.add(br.readLine().trim());
        }

        br.close();
        br = new BufferedReader(new FileReader(linkingWordsPath.toFile()));
        c = Integer.parseInt(br.readLine());

        for (int i = 0; i < c; ++i) {
            linkingWords.add(br.readLine().trim());
        }

        br.close();

        CyclicBarrier barrier = new CyclicBarrier(N);
        ExecutorService es = Executors.newFixedThreadPool(N);

        for (int i = 0; i < N; ++i) {
            es.submit(new MyThread(i, barrier, N));
        }

        // Restul de fisiere
        es.submit(new Subtasks.allArticles());
        es.submit(new Subtasks.keywordsCount());
        es.submit(new Subtasks.Reports());

        // Oprire threaduri

        es.shutdown();
        es.awaitTermination(Integer.MAX_VALUE, TimeUnit.SECONDS);
    }
}
