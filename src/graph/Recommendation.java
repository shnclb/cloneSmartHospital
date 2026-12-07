package graph;
import java.util.ArrayList;
import java.util.List;

/**
 * Recommendation.java
 * Result object returned by Recommender.
 * Holds the suggested department, the route to it, the score, and a readable reason.
 *
 * ACADEMIC SIMULATION ONLY - not a medical decision tool.
 */

public class Recommendation {

    private final boolean found;
    private final String department;        // recommended department (null if none)
    private final List<String> path;         // route from the current department
    private final int transfers;             // number of transfers along the path
    private final double score;              // lower = better
    private final boolean specialtyMatched;  // true if specialty matches the need
    private final String reason;             // human-readable explanation

    public Recommendation(String department, List<String> path, double score,
                          boolean specialtyMatched, String reason) {
        this.found = true;
        this.department = department;
        this.path = new ArrayList<>(path);
        this.transfers = Math.max(0, path.size() - 1);
        this.score = score;
        this.specialtyMatched = specialtyMatched;
        this.reason = reason;
    }

    private Recommendation(String reason) {
        this.found = false;
        this.department = null;
        this.path = new ArrayList<>();
        this.transfers = -1;
        this.score = Double.MAX_VALUE;
        this.specialtyMatched = false;
        this.reason = reason;
    }

    /** Build a "nothing recommended" result with an explanation. */
    public static Recommendation none(String reason) {
        return new Recommendation(reason);
    }

    public boolean isFound() {
        return found;
    }

    public String getDepartment() {
        return department;
    }

    public List<String> getPath() {
        return new ArrayList<>(path);
    }

    public int getTransfers() {
        return transfers;
    }

    public double getScore() {
        return score;
    }

    public boolean isSpecialtyMatched() {
        return specialtyMatched;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public String toString() {
        if (!found) {
            return "No recommendation: " + reason
                    + "\n(Academic simulation only - not a medical decision tool.)";
        }
        return "Recommended department: " + department
                + "\nRoute: " + String.join(" -> ", path)
                + "\nTransfers: " + transfers
                + "\nScore: " + String.format("%.2f", score) + " (lower is better)"
                + "\nReason: " + reason
                + "\n(Academic simulation only - not a medical decision tool.)";
    }
}
