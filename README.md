# BookSearchDemo

Simple Apache Lucene CLI demo for indexing a small set of books and running common query types (standard, fuzzy, phrase, and boolean).

## Requirements
- Java 25
- Maven 3.9+

## Run
```bash
mvn compile exec:java -Dexec.mainClass="BookSearchDemo"
```

## CLI Commands
```text
search  <query>   - full-text search
fuzzy   <query>   - typo-tolerant search
phrase  <query>   - exact phrase match
boolean <query>   - AND / OR / NOT
scores            - list all indexed books
help              - show commands
exit              - quit
```

## Project Structure
- `src/main/java/BookSearchDemo.java` entry point
- `src/main/java/Indexer.java` index builder
- `src/main/java/Searcher.java` query execution
