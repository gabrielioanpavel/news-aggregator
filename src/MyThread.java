import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

import javax.print.DocFlavor.INPUT_STREAM;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

public class MyThread implements Runnable {
    private int id;
    private CyclicBarrier barrier;
    private int N;
    private ObjectMapper om;

    public MyThread(int id, CyclicBarrier barrier, int N) {
        this.id = id;
        this.barrier = barrier;
        this.N = N;
        om = new ObjectMapper();
    }

    @Override
    public void run() {
        try {
            int idx = Tema1.idx.getAndIncrement();
            ArrayList<Article> parsed = new ArrayList<>();

            while (idx < Tema1.articlesPaths.size()) {
                File file = new File(Tema1.articlesPaths.get(idx));

                try {
                    List<Article> articles = om.readValue(file, new TypeReference<List<Article>>() {});

                    parsed.addAll(articles);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                idx = Tema1.idx.getAndIncrement();
            }

            Tema1.articlesQ.addAll(parsed);

            // Asteapta ca toate threadurile sa termine de parsat
            barrier.await();

            if (this.id == 0) {
                Tema1.articles = new ArrayList<>(Tema1.articlesQ);
                Tema1.articlesQ.clear();
            }

            barrier.await();
            
            // Eliminare de duplicate

            // Contorizare

            int sz = Tema1.articles.size() / N;
            int start = id * sz, end;
            HashMap<String, Integer> cntID = new HashMap<>(), CntTitle = new HashMap<>();

            if (id == N - 1) {
                end = Tema1.articles.size();
            } else {
                end = (id + 1) * sz;
            }

            for (int i = start; i < end; ++i) {
                Article article = Tema1.articles.get(i);
                String uuid = article.getUuid(), title = article.getTitle();
                
                cntID.put(uuid, cntID.getOrDefault(uuid, 0) + 1);
                CntTitle.put(title, CntTitle.getOrDefault(title, 0) + 1);
            }

            for (Entry<String, Integer> entry : cntID.entrySet()) {
                Tema1.CntId.merge(entry.getKey(), entry.getValue(), (x1, x2) -> {return x1 + x2;});
            }

            for (Entry<String, Integer> entry: CntTitle.entrySet()) {
                Tema1.CntTitle.merge(entry.getKey(), entry.getValue(), (x1, x2) -> {return x1 + x2;});
            }

            barrier.await();

            // Filtrare
            ArrayList<Article> articles = new ArrayList<>();

            for (int i = start; i < end; ++i) {
                Article article = Tema1.articles.get(i);

                if (Tema1.CntId.get(article.getUuid()) == 1 && Tema1.CntTitle.get(article.getTitle()) == 1) {
                    articles.add(article);
                }
            }

            Tema1.filteredArticlesQ.addAll(articles);

            barrier.await();

            if (this.id == 0) {
                Tema1.filteredArticles = new ArrayList<>(Tema1.filteredArticlesQ);
                Tema1.filteredArticlesQ.clear();
                Tema1.A = Tema1.articles.size();
                Tema1.articles = null;
            }

            barrier.await();

            // Agregare

            sz = Tema1.filteredArticles.size() / N;
            start = id * sz;

            if (id == N - 1) {
                end = Tema1.filteredArticles.size();
            } else {
                end = (id + 1) * sz;
            }

            // Buffere locale
            HashMap<String, ArrayList<String>> categories = new HashMap<>(), languages = new HashMap<>();
            HashMap<String, AtomicInteger> wordsOfInterest = new HashMap<>();

            for (int i = start; i < end; ++i) {
                Article article = Tema1.filteredArticles.get(i);
                String uuid = article.getUuid(), language = article.getLanguage();
                Set<String> categoriesSet = new HashSet<>(article.getCategories());

                // Categorii
                for (String category : categoriesSet) {
                    if (Tema1.categories.contains(category)) {
                        categories.putIfAbsent(category, new ArrayList<>());

                        categories.get(category).add(uuid);
                    }
                }

                // Limbi
                if (Tema1.languages.contains(language)) {
                    languages.putIfAbsent(language, new ArrayList<>());

                    languages.get(language).add(uuid);
                }

                // Cuvinte de interes
                if ("english".equals(language)) {
                    String text = article.getText();
                    String[] words = text.toLowerCase().split("\\s+");
                    HashSet<String> wordsUnique = new HashSet<>();

                    for (String word : words) {
                        String wordClean = Tema1.regexPattern.matcher(word).replaceAll("");

                        if (!wordClean.isEmpty() && !Tema1.linkingWords.contains(wordClean)) {
                            wordsUnique.add(wordClean);
                        }
                    }

                    for (String word : wordsUnique) {
                        wordsOfInterest.putIfAbsent(word, new AtomicInteger(0));

                        wordsOfInterest.get(word).incrementAndGet();
                    }
                }
            }

            // Unificarea bufferelor locale in cele globale
            for (Entry<String, ArrayList<String>> entry : categories.entrySet()) {
                Tema1.categoriesBucket.putIfAbsent(entry.getKey(), new ConcurrentLinkedQueue<>());

                Tema1.categoriesBucket.get(entry.getKey()).addAll(entry.getValue());
            }

            for (Entry<String, ArrayList<String>> entry : languages.entrySet()) {
                Tema1.languagesBucket.putIfAbsent(entry.getKey(), new ConcurrentLinkedQueue<>());

                Tema1.languagesBucket.get(entry.getKey()).addAll(entry.getValue());
            }

            for (Entry<String, AtomicInteger> entry : wordsOfInterest.entrySet()) {
                Tema1.wordsOfInterestBucket.putIfAbsent(entry.getKey(), new AtomicInteger(0));

                Tema1.wordsOfInterestBucket.get(entry.getKey()).addAndGet(entry.getValue().get());
            }

            // semnal final agregare
            barrier.await();

            // Output

            if (this.id == 0) {
                Tema1.categoriesKeys = new ArrayList<>(Tema1.categoriesBucket.keySet());
                Tema1.languagesKeys = new ArrayList<>(Tema1.languagesBucket.keySet());
                Tema1.idx.set(0);
            }

            // semnal ca Thread0 a pregatit categoriesKeys/languagesKeys
            barrier.await();

            // categorii
            idx = Tema1.idx.getAndIncrement();

            while (idx < Tema1.categoriesKeys.size()) {
                String category = Tema1.categoriesKeys.get(idx);
                ArrayList<String> uuids = new ArrayList<>(Tema1.categoriesBucket.get(category));
                String file = category.replace(",", "").replace(" ", "_") + ".txt";

                uuids.sort((uuid1, uuid2) -> {
                    return uuid1.compareTo(uuid2);
                });

                BufferedWriter bw = new BufferedWriter(new FileWriter(file));

                for (String uuid : uuids) {
                    bw.write(uuid + "\n");
                }

                bw.close();

                idx = Tema1.idx.getAndIncrement();
            }

            barrier.await();

            if (this.id == 0) {
                Tema1.idx.set(0);
            }

            barrier.await();

            // limbi
            idx = Tema1.idx.getAndIncrement();

            while (idx < Tema1.languagesKeys.size()) {
                String language = Tema1.languagesKeys.get(idx);
                ArrayList<String> uuids = new ArrayList<>(Tema1.languagesBucket.get(language));
                String file = language + ".txt";

                uuids.sort((uuid1, uuid2) -> {
                    return uuid1.compareTo(uuid2);
                });

                BufferedWriter bw = new BufferedWriter(new FileWriter(file));

                for (String uuid : uuids) {
                    bw.write(uuid + "\n");
                }

                bw.close();

                idx = Tema1.idx.getAndIncrement();
            }

            barrier.await();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
