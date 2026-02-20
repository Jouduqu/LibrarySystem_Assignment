import java.io.*;
import java.util.*;

public class MultiThreadedLibraryTracker {
   
    private static List<Book> catalog = Collections.synchronizedList(new ArrayList<>());
    private static int count = 0;

    public static void main(String[] args) {
        if (args.length < 2) return;

        // Thread 1: FileReader
        Thread fileThread = new Thread(() -> {
            try (BufferedReader br = new BufferedReader(new FileReader(args[0]))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] p = line.split(":");
                    if (p.length == 4) {
                        catalog.add(new Book(p[0].trim(), p[1].trim(), p[2].trim(), Integer.parseInt(p[3].trim())));
                        count++;
                    }
                }
            } catch (IOException e) { System.out.println("File error"); }
        });

        // Thread 2: OperationAnalyzer
        Thread opThread = new Thread(() -> {
            String query = args[1];
            for (Book b : catalog) {
                if (b.title.toLowerCase().contains(query.toLowerCase())) {
                    System.out.println("Thread-Found: " + b);
                }
            }
        });

        try {
            fileThread.start();
            fileThread.join(); 

            opThread.start();
            opThread.join(); 
        } catch (InterruptedException e) { e.printStackTrace(); }

        System.out.println("Process Finished. Records: " + count);
        System.out.println("Thank you for using the Library Book Tracker.");
    }
}
