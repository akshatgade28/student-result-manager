import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The fixed list of subjects every student is marked in.
 * Keeping it in one place means the CSV columns, the menu prompts
 * and the statistics all stay in sync if a subject is added.
 */
public final class Subjects {
    public static final int MAX_MARKS = 100;
    public static final int PASS_MARK = 40; // needed in EVERY subject to pass

    public static final List<String> ALL = Collections.unmodifiableList(Arrays.asList(
            "Maths", "Physics", "Programming", "Data Structures", "English"));

    private Subjects() { } // no instances, just constants

    public static boolean isValidMark(int mark) {
        return mark >= 0 && mark <= MAX_MARKS;
    }
}
