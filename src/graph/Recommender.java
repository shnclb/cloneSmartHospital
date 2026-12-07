package graph;

import models.Department;
import java.util.ArrayList;
import java.util.List;

/**
 * Recommender.java
 * Route / resource recommendation heuristic for the hospital simulation.
 *
 * ACADEMIC SIMULATION ONLY - this is NOT a medical decision tool.
 * It ranks departments using a simple scoring rule for a data-structures project.
 *
 * ----------------------------------------------------------------------
 * HEURISTIC (documented rule)
 * ----------------------------------------------------------------------
 * Candidates: every department that is reachable from the patient's current
 * department (BFS) and is NOT full. The current department itself is a
 * candidate with 0 transfers.
 *
 *   score = (transfers   x distanceWeight)
 *         + (loadRatio   x loadWeight)
 *         + (specialtyMismatchPenalty if the specialty does not match)
 *
 *   transfers = fewest transfers from the current department (BFS)
 *   loadRatio = currentLoad / capacity   (0.0 empty ... 1.0 full)
 *
 * LOWEST score wins. Ties are broken by fewer transfers, then lower load.
 *
 * The weights depend on the simulated priority (1 = most urgent, 5 = least):
 *
 *   Priority   distanceWeight   loadWeight   Idea
 *   --------   --------------   ----------   ------------------------------------
 *   1 - 2      3.0              1.0          urgent: get there fast, ignore crowding
 *   3          2.0              2.0          balanced
 *   4 - 5      1.0              3.0          routine: accept a longer route to a
 *                                            less crowded department
 *
 * specialtyMismatchPenalty = 10.0 (large, so a specialty match is strongly
 * preferred). If no specialty is requested (null/empty), no penalty is applied.
 *
 * Worked example (priority 2, needs "Imaging", starting in ER):
 *   Radiology: 1 transfer, load 40%, match    -> 1*3 + 0.4*1 + 0  = 3.4
 *   Ward:      1 transfer, load 50%, no match -> 1*3 + 0.5*1 + 10 = 13.5
 *   Winner: Radiology.
 * ----------------------------------------------------------------------
 */

public class Recommender {

    public static final int PRIORITY_MOST_URGENT = 1;
    public static final int PRIORITY_LEAST_URGENT = 5;

    public static final double SPECIALTY_MISMATCH_PENALTY = 10.0;

    private final HospitalGraph graph;

    public Recommender(HospitalGraph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null.");
        }
        this.graph = graph;
    }

    // ------------------------------------------------------------------
    // Public API
    // ------------------------------------------------------------------

    /**
     * Recommend the best department.
     *
     * @param currentDept     where the patient is now (must exist in the graph)
     * @param neededSpecialty e.g. "Imaging"; null or empty means "no preference"
     * @param priority        1 (most urgent) to 5 (least urgent); out-of-range values are clamped
     * @return a Recommendation; check isFound() before using it
     */
    public Recommendation recommend(String currentDept, String neededSpecialty, int priority) {
        List<Recommendation> ranked = rankAll(currentDept, neededSpecialty, priority);
        if (ranked.isEmpty()) {
            if (!graph.hasDepartment(currentDept)) {
                return Recommendation.none("Unknown starting department: " + currentDept);
            }
            return Recommendation.none("No reachable department with free capacity.");
        }
        return ranked.get(0);
    }

    /**
     * All candidate departments, best first (lowest score first).
     * Useful for showing alternatives in the demo and report.
     */
    public List<Recommendation> rankAll(String currentDept, String neededSpecialty, int priority) {
        List<Recommendation> results = new ArrayList<>();
        if (!graph.hasDepartment(currentDept)) {
            return results;
        }

        double distanceWeight = distanceWeightFor(priority);
        double loadWeight = loadWeightFor(priority);
        boolean wantsSpecialty = neededSpecialty != null && !neededSpecialty.trim().isEmpty();

        for (Department d : graph.getAllDepartments()) {
            if (d.isFull()) {
                continue;                                   // skip full departments
            }
            List<String> path = graph.bfsShortestPath(currentDept, d.getName());
            if (path.isEmpty()) {
                continue;                                   // unreachable
            }

            int transfers = path.size() - 1;
            boolean matches = !wantsSpecialty || d.matchesSpecialty(neededSpecialty);

            double score = transfers * distanceWeight
                    + d.getLoadRatio() * loadWeight
                    + (matches ? 0.0 : SPECIALTY_MISMATCH_PENALTY);

            String reason = buildReason(d, transfers, wantsSpecialty, matches, neededSpecialty);
            results.add(new Recommendation(d.getName(), path, score, matches, reason));
        }

        insertionSort(results);
        return results;
    }

    // ------------------------------------------------------------------
    // Weights by priority
    // ------------------------------------------------------------------

    /** Higher weight = distance matters more. */
    public static double distanceWeightFor(int priority) {
        int p = clamp(priority);
        if (p <= 2) return 3.0;     // urgent
        if (p == 3) return 2.0;     // balanced
        return 1.0;                 // routine
    }

    /** Higher weight = crowding matters more. */
    public static double loadWeightFor(int priority) {
        int p = clamp(priority);
        if (p <= 2) return 1.0;     // urgent
        if (p == 3) return 2.0;     // balanced
        return 3.0;                 // routine
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static int clamp(int priority) {
        if (priority < PRIORITY_MOST_URGENT) return PRIORITY_MOST_URGENT;
        if (priority > PRIORITY_LEAST_URGENT) return PRIORITY_LEAST_URGENT;
        return priority;
    }

    private String buildReason(Department d, int transfers, boolean wantsSpecialty,
                               boolean matches, String neededSpecialty) {
        StringBuilder sb = new StringBuilder();
        if (!wantsSpecialty) {
            sb.append("No specialty requested");
        } else if (matches) {
            sb.append("Specialty match (").append(d.getSpecialty()).append(")");
        } else {
            sb.append("No specialty match (needs ").append(neededSpecialty.trim())
              .append(", has ").append(d.getSpecialty()).append(")");
        }
        sb.append(", ").append(transfers).append(transfers == 1 ? " transfer" : " transfers");
        sb.append(", load ").append(Math.round(d.getLoadRatio() * 100)).append("%");
        return sb.toString();
    }

    /** True if a should be ranked before b: lower score, then fewer transfers, then lower load. */
    private boolean isBetter(Recommendation a, Recommendation b) {
        if (a.getScore() != b.getScore()) {
            return a.getScore() < b.getScore();
        }
        if (a.getTransfers() != b.getTransfers()) {
            return a.getTransfers() < b.getTransfers();
        }
        return graph.getDepartment(a.getDepartment()).getLoadRatio()
                < graph.getDepartment(b.getDepartment()).getLoadRatio();
    }

    /** Insertion sort (best first). Stable and fine for a small number of departments. */
    private void insertionSort(List<Recommendation> list) {
        for (int i = 1; i < list.size(); i++) {
            Recommendation key = list.get(i);
            int j = i - 1;
            while (j >= 0 && isBetter(key, list.get(j))) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }
}
