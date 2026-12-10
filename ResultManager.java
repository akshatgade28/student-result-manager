import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Holds all the students and answers questions about the class.
 * No printing and no file handling here: Main does the talking
 * and CsvStore does the saving.
 */
public class ResultManager {
    // TreeMap keeps students ordered by roll number and makes roll lookups fast
    private final Map<Integer, Student> students = new TreeMap<Integer, Student>();

    public boolean addStudent(Student student) {
        if (students.containsKey(student.getRollNo())) {
            return false; // roll numbers must be unique
        }
        students.put(student.getRollNo(), student);
        return true;
    }

    public boolean removeStudent(int rollNo) {
        return students.remove(rollNo) != null;
    }

    /** @return the student, or null if there is no such roll number */
    public Student findByRoll(int rollNo) {
        return students.get(rollNo);
    }

    /** Case-insensitive "contains" search on the name. */
    public List<Student> searchByName(String text) {
        String needle = text.trim().toLowerCase(Locale.ROOT);
        List<Student> found = new ArrayList<Student>();
        for (Student s : students.values()) {
            if (s.getName().toLowerCase(Locale.ROOT).contains(needle)) {
                found.add(s);
            }
        }
        return found;
    }

    public boolean updateMark(int rollNo, String subject, int mark) {
        Student s = students.get(rollNo);
        if (s == null) {
            return false;
        }
        s.setMark(subject, mark);
        return true;
    }

    public Collection<Student> getAll() {
        return Collections.unmodifiableCollection(students.values());
    }

    public int size() {
        return students.size();
    }

    public boolean isEmpty() {
        return students.isEmpty();
    }

    public void clear() {
        students.clear();
    }

    /** Highest percentage first; ties broken by roll number. */
    public List<Student> getRankList() {
        List<Student> list = new ArrayList<Student>(students.values());
        Collections.sort(list, new Comparator<Student>() {
            @Override
            public int compare(Student a, Student b) {
                if (a.getTotal() != b.getTotal()) {
                    return b.getTotal() - a.getTotal();
                }
                return a.getRollNo() - b.getRollNo();
            }
        });
        return list;
    }

    /**
     * Ranks matching getRankList(). Students with the same total share a
     * rank and the next rank is skipped (1, 2, 2, 4).
     */
    public List<Integer> getRanks(List<Student> rankList) {
        List<Integer> ranks = new ArrayList<Integer>();
        for (int i = 0; i < rankList.size(); i++) {
            if (i > 0 && rankList.get(i).getTotal() == rankList.get(i - 1).getTotal()) {
                ranks.add(ranks.get(i - 1));
            } else {
                ranks.add(i + 1);
            }
        }
        return ranks;
    }

    /** @return the student with the highest percentage, or null if the class is empty */
    public Student getTopper() {
        List<Student> list = getRankList();
        return list.isEmpty() ? null : list.get(0);
    }

    public double getClassAverage() {
        if (students.isEmpty()) {
            return 0;
        }
        double sum = 0;
        for (Student s : students.values()) {
            sum += s.getPercentage();
        }
        return sum / students.size();
    }

    public Map<String, Double> getSubjectAverages() {
        Map<String, Double> averages = new LinkedHashMap<String, Double>();
        for (String subject : Subjects.ALL) {
            double sum = 0;
            for (Student s : students.values()) {
                sum += s.getMark(subject);
            }
            averages.put(subject, students.isEmpty() ? 0 : sum / students.size());
        }
        return averages;
    }

    public int getPassCount() {
        int passed = 0;
        for (Student s : students.values()) {
            if (s.hasPassed()) {
                passed++;
            }
        }
        return passed;
    }
}
