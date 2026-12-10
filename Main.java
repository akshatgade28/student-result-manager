import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;

/**
 * Console menu for the Student Result Manager.
 *
 *   java Main          interactive menu
 *   java Main --demo   load data/sample_students.csv, print rank list + statistics
 */
public class Main {
    private static final String SAMPLE_FILE = "data/sample_students.csv";
    private static final String SAVE_FILE = "data/students.csv";

    private final ResultManager manager = new ResultManager();
    private final CsvStore store = new CsvStore();
    private final BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

    /** Thrown when input ends (Ctrl+D, or the end of a piped file). */
    private static class EndOfInput extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    public static void main(String[] args) {
        Main app = new Main();
        if (args.length > 0 && args[0].equals("--demo")) {
            app.runDemo();
        } else if (args.length > 0) {
            System.out.println("Usage: java Main [--demo]");
        } else {
            app.runMenu();
        }
    }

    // ---------- demo mode ----------

    private void runDemo() {
        System.out.println("Demo mode: loading " + SAMPLE_FILE + " (sample data)");
        if (!loadFrom(SAMPLE_FILE)) {
            return;
        }
        System.out.println();
        printRankList();
        System.out.println();
        printStatistics();
    }

    // ---------- interactive menu ----------

    private void runMenu() {
        System.out.println("=== Student Result Manager ===");
        if (new File(SAVE_FILE).exists()) {
            loadFrom(SAVE_FILE);
        } else {
            System.out.println("No saved data yet. Use option 8 to load the sample file.");
        }
        try {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt("Choose an option: ", 0, 8);
                System.out.println();
                switch (choice) {
                    case 1: addStudent(); break;
                    case 2: updateMarks(); break;
                    case 3: removeStudent(); break;
                    case 4: searchStudent(); break;
                    case 5: printRankList(); break;
                    case 6: printStatistics(); break;
                    case 7: save(); break;
                    case 8: load(); break;
                    default: running = false;
                }
            }
        } catch (EndOfInput e) {
            System.out.println();
            System.out.println("(input ended)");
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. Add student          5. Rank list");
        System.out.println("2. Update marks         6. Class statistics");
        System.out.println("3. Remove student       7. Save to CSV");
        System.out.println("4. Search student       8. Load from CSV");
        System.out.println("0. Exit");
    }

    private void addStudent() {
        int roll = readInt("Roll number: ", 1, 999999);
        if (manager.findByRoll(roll) != null) {
            System.out.println("Roll number " + roll + " already exists.");
            return;
        }
        Student s = new Student(roll, readName("Name: "));
        for (String subject : Subjects.ALL) {
            s.setMark(subject, readInt(
                    "Marks in " + subject + " (0-" + Subjects.MAX_MARKS + "): ",
                    0, Subjects.MAX_MARKS));
        }
        manager.addStudent(s);
        System.out.println("Added.");
        printReport(s);
    }

    private void updateMarks() {
        Student s = askForStudent();
        if (s == null) {
            return;
        }
        System.out.println("Updating marks for " + s.getName() + ":");
        for (int i = 0; i < Subjects.ALL.size(); i++) {
            String subject = Subjects.ALL.get(i);
            System.out.println("  " + (i + 1) + ". " + subject + " (now " + s.getMark(subject) + ")");
        }
        int pick = readInt("Subject number: ", 1, Subjects.ALL.size());
        String subject = Subjects.ALL.get(pick - 1);
        int mark = readInt("New marks in " + subject + ": ", 0, Subjects.MAX_MARKS);
        manager.updateMark(s.getRollNo(), subject, mark);
        System.out.println("Updated.");
        printReport(s);
    }

    private void removeStudent() {
        Student s = askForStudent();
        if (s == null) {
            return;
        }
        String answer = readLine("Remove " + s.getName() + "? (y/n): ");
        if (answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes")) {
            manager.removeStudent(s.getRollNo());
            System.out.println("Removed.");
        } else {
            System.out.println("Kept.");
        }
    }

    private void searchStudent() {
        String text = readLine("Roll number or part of a name: ");
        if (text.isEmpty()) {
            System.out.println("Nothing to search for.");
            return;
        }
        try {
            Student s = manager.findByRoll(Integer.parseInt(text));
            if (s == null) {
                System.out.println("No student with roll number " + text + ".");
            } else {
                printReport(s);
            }
        } catch (NumberFormatException notANumber) {
            List<Student> found = manager.searchByName(text);
            if (found.isEmpty()) {
                System.out.println("No student matching \"" + text + "\".");
            }
            for (Student s : found) {
                printReport(s);
            }
        }
    }

    private void save() {
        try {
            store.save(manager, SAVE_FILE);
            System.out.println("Saved " + manager.size() + " student(s) to " + SAVE_FILE);
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    private void load() {
        String path = readLine("File to load [" + SAMPLE_FILE + "]: ");
        loadFrom(path.isEmpty() ? SAMPLE_FILE : path);
    }

    private boolean loadFrom(String path) {
        try {
            int loaded = store.load(manager, path);
            System.out.println("Loaded " + loaded + " student(s) from " + path);
            for (String warning : store.getWarnings()) {
                System.out.println("  warning: " + warning);
            }
            return true;
        } catch (IOException e) {
            System.out.println("Could not read " + path + ": " + e.getMessage());
            return false;
        }
    }

    // ---------- printing ----------

    private void printReport(Student s) {
        System.out.println("--- Roll " + s.getRollNo() + ": " + s.getName() + " ---");
        for (Map.Entry<String, Integer> e : s.getMarks().entrySet()) {
            String flag = e.getValue() < Subjects.PASS_MARK ? "  (below pass mark)" : "";
            System.out.printf("  %-16s %3d%s%n", e.getKey(), e.getValue(), flag);
        }
        System.out.printf("  Total %d/%d   %.2f%%   Grade %s   %s%n",
                s.getTotal(), Subjects.ALL.size() * Subjects.MAX_MARKS,
                s.getPercentage(), s.getGrade(), s.hasPassed() ? "PASS" : "FAIL");
    }

    private void printRankList() {
        if (manager.isEmpty()) {
            System.out.println("No students yet.");
            return;
        }
        List<Student> list = manager.getRankList();
        List<Integer> ranks = manager.getRanks(list);
        System.out.println("RANK LIST");
        System.out.printf("%-5s %-5s %-18s %6s %8s  %-5s %s%n",
                "Rank", "Roll", "Name", "Total", "Percent", "Grade", "Result");
        for (int i = 0; i < list.size(); i++) {
            Student s = list.get(i);
            System.out.printf("%-5d %-5d %-18s %6d %7.2f%%  %-5s %s%n",
                    ranks.get(i), s.getRollNo(), s.getName(), s.getTotal(),
                    s.getPercentage(), s.getGrade(), s.hasPassed() ? "PASS" : "FAIL");
        }
    }

    private void printStatistics() {
        if (manager.isEmpty()) {
            System.out.println("No students yet.");
            return;
        }
        Student topper = manager.getTopper();
        int passed = manager.getPassCount();
        System.out.println("CLASS STATISTICS");
        System.out.println("Students      : " + manager.size());
        System.out.printf("Topper        : %s (roll %d) with %.2f%%%n",
                topper.getName(), topper.getRollNo(), topper.getPercentage());
        System.out.printf("Class average : %.2f%%%n", manager.getClassAverage());
        System.out.printf("Passed        : %d of %d (pass mark %d in every subject)%n",
                passed, manager.size(), Subjects.PASS_MARK);
        System.out.println("Subject averages:");
        for (Map.Entry<String, Double> e : manager.getSubjectAverages().entrySet()) {
            System.out.printf("  %-16s %6.2f%n", e.getKey(), e.getValue());
        }
        for (Student s : manager.getAll()) {
            if (!s.hasPassed()) {
                System.out.println("Failed: " + s.getName() + " in " + s.getFailedSubjects());
            }
        }
    }

    // ---------- input helpers (keep asking until the input is valid) ----------

    private String readLine(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        try {
            String line = in.readLine();
            if (line == null) {
                throw new EndOfInput();
            }
            return line.trim();
        } catch (IOException e) {
            throw new EndOfInput();
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readLine(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  \"" + text + "\" is not a whole number.");
            }
        }
    }

    private String readName(String prompt) {
        while (true) {
            String name = readLine(prompt);
            if (name.isEmpty()) {
                System.out.println("  Name cannot be empty.");
            } else if (name.contains(",")) {
                System.out.println("  Name cannot contain a comma (it would break the CSV).");
            } else {
                return name;
            }
        }
    }

    private Student askForStudent() {
        if (manager.isEmpty()) {
            System.out.println("No students yet.");
            return null;
        }
        int roll = readInt("Roll number: ", 1, 999999);
        Student s = manager.findByRoll(roll);
        if (s == null) {
            System.out.println("No student with roll number " + roll + ".");
        }
        return s;
    }
}
