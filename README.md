# Parallel News Aggregator

A multithreaded Java application that processes a large collection of news articles
stored as JSON files. It parses the articles, removes duplicates, groups them by
category and language, counts English keywords, and writes the results to report files.

Built for the *Parallel and Distributed Algorithms* course at POLITEHNICA Bucharest (2025).

## How it works

Processing is split into stages, separated by a `CyclicBarrier`, and executed by a
fixed pool of worker threads (`ExecutorService`):

1. **Parsing**: JSON articles are parsed with Jackson. Work is load-balanced dynamically:
   threads take the next unprocessed file from a shared `AtomicInteger` index, so faster
   threads never sit idle waiting for slower ones.
2. **Deduplication**: articles with a repeated UUID or title are discarded. Threads
   count occurrences on their own slice of the data, then filter it.
3. **Aggregation**: articles are grouped by category and language, and keywords are
   counted, using thread-local buckets merged into `ConcurrentHashMap`s.
4. **Output**: per-category and per-language files are written in parallel, alongside
   global reports (all articles, keyword counts).

## Performance

Measured on ~13,800 articles (AMD Ryzen 7 7730U, OpenJDK 25):

| Threads | Time (s) | Speedup |
|--------:|---------:|--------:|
| 1 | 9.68 | 1.00 |
| 2 | 6.94 | 1.40 |
| 3 | 6.18 | 1.56 |
| 4 | 5.81 | 1.66 |
| 5 | 5.69 | 1.70 |

Speedup flattens after 3–4 threads, mainly because of file I/O and the synchronisation
cost of the barriers and shared structures. The full analysis (in Romanian) is in
[`LaTeX/README.pdf`](LaTeX/README.pdf).

## Build and run

Requires Java 17+ (developed on OpenJDK 25). Jackson is bundled in `src/lib/`.

```bash
cd src
make build
make run ARGS="<num_threads> <articles_list.txt> <inputs_list.txt>"
```

- `articles_list.txt`: the number of articles on the first line, then one JSON file path per line
- `inputs_list.txt`: the number of auxiliary files, then paths to the languages, categories
  and English linking-words lists
