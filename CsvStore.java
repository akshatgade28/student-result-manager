import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads the class as a plain CSV file:
 *   roll_no,name,Maths,Physics,...
 * Bad lines are skipped and reported instead of crashing the whole load.
 */
public class CsvStore {
    private final List<String> warnings = new ArrayList<String>();

    /** Problems found during the last load (empty if the file was clean). */
    public List<String> getWarnings() {
        return warnings;
    }

    public void save(ResultManager manager, String path) throws IOException {
        File file = new File(path);
        File folder = file.getParentFile();
        if (folder != null && !folder.exists() && !folder.mkdirs()) {
            throw new IOException("Could not create folder " + folder);
        }
        // try-with-resources closes the file even if writing fails
        try (PrintWriter out = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            StringBuilder header = new StringBuilder("roll_no,name");
            for (String subject : Subjects.ALL) {
                header.append(',').append(subject);
            }
            out.println(header);
            for (Student s : manager.getAll()) {
                StringBuilder line = new StringBuilder();
                line.append(s.getRollNo()).append(',').append(s.getName());
                for (String subject : Subjects.ALL) {
                    line.append(',').append(s.getMark(subject));
                }
                out.println(line);
            }
        }
    }

    /**
     * Adds the students in the file to the manager.
     * @return how many students were loaded
     */
    public int load(ResultManager manager, String path) throws IOException {
        warnings.clear();
        int loaded = 0;
        int expectedColumns = 2 + Subjects.ALL.size();
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8))) {
            String line;
            int lineNo = 0;
            while ((line = in.readLine()) != null) {
                lineNo++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || line.startsWith("roll_no")) {
                    continue; // blank line, comment or header
                }
                String[] parts = line.split(",", -1);
                if (parts.length != expectedColumns) {
                    warnings.add("Line " + lineNo + ": expected " + expectedColumns
                            + " columns, found " + parts.length);
                    continue;
                }
                try {
                    Student s = new Student(Integer.parseInt(parts[0].trim()), parts[1]);
                    for (int i = 0; i < Subjects.ALL.size(); i++) {
                        s.setMark(Subjects.ALL.get(i), Integer.parseInt(parts[i + 2].trim()));
                    }
                    if (manager.addStudent(s)) {
                        loaded++;
                    } else {
                        warnings.add("Line " + lineNo + ": roll number " + s.getRollNo()
                                + " already exists, skipped");
                    }
                } catch (NumberFormatException e) {
                    warnings.add("Line " + lineNo + ": not a whole number (" + e.getMessage() + ")");
                } catch (IllegalArgumentException e) {
                    warnings.add("Line " + lineNo + ": " + e.getMessage());
                }
            }
        }
        return loaded;
    }
}
