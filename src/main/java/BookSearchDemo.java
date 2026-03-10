import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.store.Directory;

import java.util.Scanner;

/**
 * BookSearchDemo - entry point for the live demo.
 * <p>
 * HOW TO RUN:
 * mvn compile exec:java -Dexec.mainClass="BookSearchDemo"
 * <p>
 * TO SWAP ANALYZER for live demo, change the one line below.
 * Options:
 * new StandardAnalyzer()      - full pipeline: tokenize, lowercase, stop words, stem (default)
 * new WhitespaceAnalyzer()    - splits on spaces only, no lowercasing
 * new SimpleAnalyzer()        - splits on non-letters, lowercases, no stemming
 * <p>
 * CLI COMMANDS:
 * search  <query>   - standard full-text search
 * fuzzy   <query>   - typo-tolerant (edit distance 2)
 * phrase  <query>   - exact phrase match
 * boolean <query>   - AND / OR / NOT  e.g. "java AND clean"
 * scores            - list all indexed books
 * help              - show commands
 * exit              - quit
 */
public class BookSearchDemo {

    // ── SWAP ANALYZER HERE ────────────────────────────────────────────────────
    static Analyzer analyzer = new StandardAnalyzer();
    // ─────────────────────────────────────────────────────────────────────────

    public static void main(String[] args) throws Exception {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║   The Art of Search - Lucene Live Demo       ║");
        System.out.println("║   BookSearchDemo.java                        ║");
        System.out.println("╚══════════════════════════════════════════════╝");
        System.out.println();

        // Build the index - Indexer owns this
        Indexer indexer = new Indexer(analyzer);
        Directory index = indexer.buildIndex();

        // Open for searching - Searcher owns this
        // Same analyzer instance - critical: index time == query time
        Searcher searcher = new Searcher(index, analyzer);

        printHelp();
        runCLI(searcher);
    }

    static void runCLI(Searcher searcher) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("\n🔍 > ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;

            String[] parts = input.split(" ", 2);
            String command = parts[0].toLowerCase();
            String query = parts.length > 1 ? parts[1] : "";

            try {
                switch (command) {
                    case "search" -> searcher.search(query);
                    case "fuzzy" -> searcher.fuzzy(query);
                    case "phrase" -> searcher.phrase(query);
                    case "boolean" -> searcher.bool(query);
                    case "scores" -> searcher.listAll();
                    case "help" -> printHelp();
                    case "exit" -> {
                        System.out.println("Bye!");
                        return;
                    }
                    default -> System.out.println("Unknown command. Type 'help'.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    static void printHelp() {
        System.out.println("Commands:");
        System.out.println("  search  <query>   - full-text search        e.g.  search java");
        System.out.println("  fuzzy   <query>   - typo-tolerant search    e.g.  fuzzy development");
        System.out.println("  phrase  <query>   - exact phrase            e.g.  phrase clean code");
        System.out.println("  boolean <query>   - AND/OR/NOT query        e.g.  boolean java AND clean");
        System.out.println("  scores            - list all indexed books");
        System.out.println("  help              - show this list");
        System.out.println("  exit              - quit");
        System.out.println();
        System.out.println("💡 Demo sequence:");
        System.out.println("   1. search java           → 3 results, ranked by score");
        System.out.println("   2. search JAVA           → same results  (analyzer lowercased it)");
        System.out.println("   3. search development     → 0 results  (typo)");
        System.out.println("   4. fuzzy developmnt      → finds Pragmatic Programmer!");
        System.out.println("   5. phrase clean code     → exact phrase match");
        System.out.println("   6. boolean java AND clean → must contain both");
    }
}