import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.*;
import org.apache.lucene.search.*;
import org.apache.lucene.store.*;

import java.io.IOException;

/**
 * Indexer - builds the in-memory Lucene index from our book data.
 * <p>
 * Responsibility: take books, create Documents, write the index.
 * Returns the Directory so Searcher can open it.
 */
public class Indexer {

    private final Analyzer analyzer;
    private Directory index;

    public Indexer(Analyzer analyzer) {
        this.analyzer = analyzer;
    }

    public Directory buildIndex() throws IOException {
        System.out.println("▶  Building index...");

        index = new ByteBuffersDirectory();  // in RAM
        IndexWriterConfig config = new IndexWriterConfig(analyzer);
        IndexWriter writer = new IndexWriter(index, config);

        // Five books - each is one Document with fields
        addBook(writer, "1", "Clean Code",
                "Robert C. Martin",
                "A handbook of agile software craftsmanship for Java developers");

        addBook(writer, "2", "The Pragmatic Programmer",
                "David Thomas",
                "Your journey to mastery in software development and coding");

        addBook(writer, "3", "Effective Java",
                "Joshua Bloch",
                "Best practices for the Java programming language");

        addBook(writer, "4", "Java Concurrency in Practice",
                "Brian Goetz",
                "Writing thread-safe and concurrent Java applications");

        addBook(writer, "5", "Introduction to Algorithms",
                "Thomas Cormen",
                "A comprehensive guide to algorithms and data structures");

        writer.close();

        System.out.println("   Index built - 5 books indexed.");
        System.out.println("   Analyzer: " + analyzer.getClass().getSimpleName());
        System.out.println();

        return index;
    }

    private void addBook(IndexWriter writer, String id, String title,
                         String author, String description) throws IOException {
        Document doc = new Document();
        doc.add(new StringField("id", id, Field.Store.YES));
        doc.add(new TextField("title", title, Field.Store.YES));
        doc.add(new TextField("author", author, Field.Store.YES));
        doc.add(new TextField("description", description, Field.Store.YES));
        writer.addDocument(doc);
    }
}