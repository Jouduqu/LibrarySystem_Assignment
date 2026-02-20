import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

class BookCatalogException extends Exception {
    public BookCatalogException(String message) { super(message); }
}
class InvalidISBNException extends BookCatalogException {
    public InvalidISBNException(String message) { super(message); }
}
class MalformedBookEntryException extends BookCatalogException {
    public MalformedBookEntryException(String message) { super(message); }
}

class Book {
    String title, author, isbn;
    int copies;

    public Book(String title, String author, String isbn, int copies) {
        this.title = title; this.author = author; this.isbn = isbn; this.copies = copies;
    }

    @Override
    public String toString() {
        return String.format("%-30s %-20s %-15s %5d", title, author, isbn, copies);
    }
}

public class LibraryBookTracker {
    private static List<Book> catalog = new ArrayList<>();
    private static int validRecords = 0, searchResults = 0, addedBooks = 0, errorCount = 0;

    public static void main(String[] args) {
        try {
            if (args.length < 2) throw new Exception("Usage: java LibraryBookTracker <file> <operation>");

            File file = new File(args[0]);
            if (!file.exists()) file.createNewFile();

            loadCatalog(file);
            processOperation(args[1], file);

        } catch (Exception e) {
            logError("Main", e.getMessage());
            System.err.println("Error: " + e.getMessage());
        } finally {
            System.out.println("\n--- Final Statistics ---");
            System.out.println("Valid records: " + validRecords);
            System.out.println("Search results: " + searchResults);
            System.out.println("Books added: " + addedBooks);
            System.out.println("Errors: " + errorCount);
            System.out.println("Thank you for using the Library Book Tracker.");
        }
    }

    private static void loadCatalog(File file) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    catalog.add(validate(line));
                    validRecords++;
                } catch (BookCatalogException e) {
                    logError(line, e.getMessage());
                    errorCount++;
                }
            }
        }
    }

    private static Book validate(String line) throws BookCatalogException {
        String[] parts = line.split(":");
        if (parts.length < 4) throw new MalformedBookEntryException("Missing fields");
        String isbn = parts[2].trim();
        if (!isbn.matches("\\d{13}")) throw new InvalidISBNException("ISBN must be 13 digits");
        return new Book(parts[0].trim(), parts[1].trim(), isbn, Integer.parseInt(parts[3].trim()));
    }

    private static void processOperation(String op, File file) throws Exception {
        if (op.contains(":")) {
            Book b = validate(op);
            catalog.add(b);
            catalog.sort(Comparator.comparing(book -> book.title));
            save(file);
            addedBooks = 1;
        } else {
            for (Book b : catalog) {
                if (b.title.toLowerCase().contains(op.toLowerCase()) || b.isbn.equals(op)) {
                    System.out.println(b);
                    searchResults++;
                }
            }
        }
    }

    private static void save(File f) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(f))) {
            for (Book b : catalog) pw.println(b.title + ":" + b.author + ":" + b.isbn + ":" + b.copies);
        }
    }

    private static void logError(String input, String msg) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("errors.log", true))) {
            pw.println("[" + LocalDateTime.now() + "] ERROR: " + input + " -> " + msg);
        } catch (IOException ignored) {}
    }
}