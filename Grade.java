/**
 * Turns a percentage into a letter grade.
 * An enum keeps each grade and its cut-off together.
 */
public enum Grade {
    O(90), A(80), B(70), C(60), D(50), E(40), F(0);

    private final int minPercent;

    Grade(int minPercent) {
        this.minPercent = minPercent;
    }

    public int getMinPercent() {
        return minPercent;
    }

    /**
     * A student who fails any single subject gets F,
     * however high the overall percentage is.
     */
    public static Grade of(double percentage, boolean passedAllSubjects) {
        if (!passedAllSubjects) {
            return F;
        }
        for (Grade g : values()) { // values() is in declaration order: highest first
            if (percentage >= g.minPercent) {
                return g;
            }
        }
        return F;
    }
}
