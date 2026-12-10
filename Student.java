import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One student: roll number, name and marks per subject.
 * Fields are private; everything outside goes through methods,
 * so a Student can never hold an invalid mark.
 */
public final class Student {
    private final int rollNo;
    private String name;
    private final Map<String, Integer> marks = new LinkedHashMap<String, Integer>();

    public Student(int rollNo, String name) {
        if (rollNo <= 0) {
            throw new IllegalArgumentException("Roll number must be positive");
        }
        this.rollNo = rollNo;
        setName(name);
        for (String subject : Subjects.ALL) {
            marks.put(subject, 0);
        }
    }

    public int getRollNo() {
        return rollNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (name.contains(",")) {
            throw new IllegalArgumentException("Name cannot contain a comma");
        }
        this.name = name.trim();
    }

    public void setMark(String subject, int mark) {
        if (!marks.containsKey(subject)) {
            throw new IllegalArgumentException("Unknown subject: " + subject);
        }
        if (!Subjects.isValidMark(mark)) {
            throw new IllegalArgumentException(
                    "Marks must be between 0 and " + Subjects.MAX_MARKS);
        }
        marks.put(subject, mark);
    }

    public int getMark(String subject) {
        Integer mark = marks.get(subject);
        if (mark == null) {
            throw new IllegalArgumentException("Unknown subject: " + subject);
        }
        return mark;
    }

    /** Read-only view, so callers cannot change marks behind our back. */
    public Map<String, Integer> getMarks() {
        return Collections.unmodifiableMap(marks);
    }

    public int getTotal() {
        int total = 0;
        for (int mark : marks.values()) {
            total += mark;
        }
        return total;
    }

    public double getPercentage() {
        return getTotal() * 100.0 / (Subjects.ALL.size() * Subjects.MAX_MARKS);
    }

    public List<String> getFailedSubjects() {
        List<String> failed = new ArrayList<String>();
        for (Map.Entry<String, Integer> e : marks.entrySet()) {
            if (e.getValue() < Subjects.PASS_MARK) {
                failed.add(e.getKey());
            }
        }
        return failed;
    }

    public boolean hasPassed() {
        return getFailedSubjects().isEmpty();
    }

    public Grade getGrade() {
        return Grade.of(getPercentage(), hasPassed());
    }
}
