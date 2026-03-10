import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.store.Directory;

import java.io.IOException;

/**
 * Searcher - handles all search operations against the index.
 * <p>
 * Responsibility: receive a query, hit the index, return results.
 * Takes the same Analyzer used at index time.
 */
public class Searcher {

    private final Analyzer analyzer;
    private final IndexSearcher indexSearcher;

    public Searcher(Directory index, Analyzer analyzer) throws IOException {
        this.analyzer = analyzer;
        IndexReader reader = DirectoryReader.open(index);
        this.indexSearcher = new IndexSearcher(reader);
    }

    public void search(String queryStr) throws Exception {
        System.out.println("\n── Standard Search: \"" + queryStr + "\" ──");
        System.out.println("   Field searched: description");
        System.out.println("   Analyzer: " + analyzer.getClass().getSimpleName());
        System.out.println();

        Query query = new QueryParser("description", analyzer).parse(queryStr);
        printResults(query);
    }

    public void fuzzy(String queryStr) throws IOException {
        System.out.println("\n── Fuzzy Search: \"" + queryStr + "\" (edit distance: 2) ──");
        System.out.println("   Tolerates typos - uses Levenshtein distance");
        System.out.println();

        Query fuzzy = new FuzzyQuery(new Term("description", queryStr), 2);
        printResults(fuzzy);
    }

    public void phrase(String queryStr) throws IOException {
        System.out.println("\n── Phrase Search: \"" + queryStr + "\" ──");
        System.out.println("   Words must appear together in this exact order");
        System.out.println();

        PhraseQuery.Builder builder = new PhraseQuery.Builder();
        String[] words = queryStr.toLowerCase().split(" ");
        for (int i = 0; i < words.length; i++) {
            builder.add(new Term("description", words[i]), i);
        }
        printResults(builder.build());
    }

    public void bool(String queryStr) throws Exception {
        System.out.println("\n── Boolean Search: \"" + queryStr + "\" ──");
        System.out.println("   Supports AND / OR / NOT operators");
        System.out.println();

        QueryParser parser = new QueryParser("description", analyzer);
        parser.setDefaultOperator(QueryParser.Operator.OR);
        Query query = parser.parse(queryStr);
        printResults(query);
    }

    public void listAll() throws IOException {
        System.out.println("\n── All Indexed Documents ──");
        System.out.println("   (MatchAllDocsQuery - no scoring, just retrieval)");
        System.out.println();

        TopDocs results = indexSearcher.search(new MatchAllDocsQuery(), 10);
        System.out.println("Total docs in index: " + results.totalHits.value + "\n");
        for (ScoreDoc sd : results.scoreDocs) {
            Document doc = indexSearcher.doc(sd.doc);
            System.out.println("  ID: " + doc.get("id")
                    + " | Title: " + doc.get("title")
                    + " | Author: " + doc.get("author"));
        }
    }

    private void printResults(Query query) throws IOException {
        TopDocs results = indexSearcher.search(query, 10);
        System.out.println("Found " + results.totalHits.value + " result(s):\n");

        if (results.totalHits.value == 0) {
            System.out.println("  No results. Try: fuzzy <same query> to see typo-tolerance.");
            return;
        }

        for (ScoreDoc sd : results.scoreDocs) {
            Document doc = indexSearcher.doc(sd.doc);
            System.out.printf("  [score: %.4f]  \"%s\"%n", sd.score, doc.get("title"));
            System.out.printf("                 by %s%n", doc.get("author"));
            System.out.printf("                 %s%n%n", doc.get("description"));
        }
    }
}