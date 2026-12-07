package graph;

import models.Department;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * HospitalGraph.java
 * Departments are nodes; allowed patient transfers are edges (adjacency list).
 *
 * Includes:
 *   - BFS: shortest path (fewest transfers) and traversal order
 *   - DFS: traversal order and all possible routes
 *
 * Department names are matched case-insensitively ("ER" == "er"),
 * but results are always returned using the original display name.
 *
 * ACADEMIC SIMULATION ONLY - not a medical decision tool.
 */

public class HospitalGraph {

    // key (lowercase name) -> Department
    private final Map<String, Department> departments = new LinkedHashMap<>();

    // key (lowercase name) -> list of keys this department can transfer TO
    private final Map<String, List<String>> adjacency = new LinkedHashMap<>();

    // ------------------------------------------------------------------
    // Building the graph
    // ------------------------------------------------------------------

    /** Add a department (node). Returns false if null or the name already exists. */
    public boolean addDepartment(Department d) {
        if (d == null) {
            return false;
        }
        String k = key(d.getName());
        if (departments.containsKey(k)) {
            return false;
        }
        departments.put(k, d);
        adjacency.put(k, new ArrayList<>());
        return true;
    }

    /**
     * Add a ONE-WAY transfer from -> to (directed edge).
     * Returns false if either department is missing, they are the same, or the edge exists.
     */
    public boolean addTransfer(String from, String to) {
        String f = key(from);
        String t = key(to);
        if (!departments.containsKey(f) || !departments.containsKey(t) || f.equals(t)) {
            return false;
        }
        List<String> list = adjacency.get(f);
        if (list.contains(t)) {
            return false;
        }
        list.add(t);
        return true;
    }

    /** Add a TWO-WAY transfer (edges in both directions). */
    public boolean addTwoWayTransfer(String a, String b) {
        boolean first = addTransfer(a, b);
        boolean second = addTransfer(b, a);
        return first || second;
    }

    // ------------------------------------------------------------------
    // Lookups
    // ------------------------------------------------------------------

    public boolean hasDepartment(String name) {
        return departments.containsKey(key(name));
    }

    public Department getDepartment(String name) {
        return departments.get(key(name));
    }

    public Collection<Department> getAllDepartments() {
        return Collections.unmodifiableCollection(departments.values());
    }

    public int size() {
        return departments.size();
    }

    /** Departments that 'name' can transfer directly to (display names). */
    public List<String> getNeighbors(String name) {
        List<String> result = new ArrayList<>();
        List<String> list = adjacency.get(key(name));
        if (list == null) {
            return result;
        }
        for (String k : list) {
            result.add(departments.get(k).getName());
        }
        return result;
    }

    /** Number of transfers needed from start to goal, or -1 if unreachable. */
    public int getTransferDistance(String start, String goal) {
        List<String> path = bfsShortestPath(start, goal);
        return path.isEmpty() ? -1 : path.size() - 1;
    }

    // ------------------------------------------------------------------
    // BFS  (uses the custom SimpleQueue)    Time: O(V + E)
    // ------------------------------------------------------------------

    /**
     * Shortest route (fewest transfers) from start to goal.
     * Returns an empty list if either name is invalid or no route exists.
     * If start equals goal, returns a list holding just that department.
     */
    public List<String> bfsShortestPath(String start, String goal) {
        String s = key(start);
        String g = key(goal);
        if (!departments.containsKey(s) || !departments.containsKey(g)) {
            return new ArrayList<>();
        }

        Map<String, String> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();
        SimpleQueue<String> queue = new SimpleQueue<>();

        visited.add(s);
        queue.enqueue(s);

        while (!queue.isEmpty()) {
            String current = queue.dequeue();
            if (current.equals(g)) {
                return buildPath(parent, s, g);
            }
            for (String next : adjacency.get(current)) {
                if (visited.add(next)) {      // add() returns false if already visited
                    parent.put(next, current);
                    queue.enqueue(next);
                }
            }
        }
        return new ArrayList<>();             // goal not reachable
    }

    /** Order in which BFS visits every department reachable from start. */
    public List<String> bfsTraversal(String start) {
        List<String> order = new ArrayList<>();
        String s = key(start);
        if (!departments.containsKey(s)) {
            return order;
        }

        Set<String> visited = new HashSet<>();
        SimpleQueue<String> queue = new SimpleQueue<>();
        visited.add(s);
        queue.enqueue(s);

        while (!queue.isEmpty()) {
            String current = queue.dequeue();
            order.add(departments.get(current).getName());
            for (String next : adjacency.get(current)) {
                if (visited.add(next)) {
                    queue.enqueue(next);
                }
            }
        }
        return order;
    }

    // ------------------------------------------------------------------
    // DFS  (recursive)    Time: O(V + E)
    // ------------------------------------------------------------------

    /** Order in which DFS visits every department reachable from start. */
    public List<String> dfsTraversal(String start) {
        List<String> order = new ArrayList<>();
        String s = key(start);
        if (!departments.containsKey(s)) {
            return order;
        }
        dfsVisit(s, new HashSet<>(), order);
        return order;
    }

    private void dfsVisit(String current, Set<String> visited, List<String> order) {
        visited.add(current);
        order.add(departments.get(current).getName());
        for (String next : adjacency.get(current)) {
            if (!visited.contains(next)) {
                dfsVisit(next, visited, order);
            }
        }
    }

    /**
     * Every simple route (no repeated department) from start to goal.
     * Uses DFS with backtracking. Fine for small hospital graphs;
     * the number of routes can grow quickly on large graphs.
     * Returns an empty list if either name is invalid or no route exists.
     */
    public List<List<String>> dfsAllPaths(String start, String goal) {
        List<List<String>> results = new ArrayList<>();
        String s = key(start);
        String g = key(goal);
        if (!departments.containsKey(s) || !departments.containsKey(g)) {
            return results;
        }
        List<String> currentPath = new ArrayList<>();
        Set<String> onPath = new HashSet<>();
        dfsPaths(s, g, onPath, currentPath, results);
        return results;
    }

    private void dfsPaths(String current, String goal, Set<String> onPath,
                          List<String> currentPath, List<List<String>> results) {
        onPath.add(current);
        currentPath.add(departments.get(current).getName());

        if (current.equals(goal)) {
            results.add(new ArrayList<>(currentPath));   // save a copy
        } else {
            for (String next : adjacency.get(current)) {
                if (!onPath.contains(next)) {
                    dfsPaths(next, goal, onPath, currentPath, results);
                }
            }
        }

        // backtrack
        onPath.remove(current);
        currentPath.remove(currentPath.size() - 1);
    }

    // ------------------------------------------------------------------
    // Display
    // ------------------------------------------------------------------

    /** Print every department and where it can transfer to. */
    public void displayGraph() {
        System.out.println("=== Hospital Department Map ===");
        for (Map.Entry<String, Department> entry : departments.entrySet()) {
            List<String> neighbors = getNeighbors(entry.getValue().getName());
            System.out.println(entry.getValue());
            System.out.println("    transfers to: "
                    + (neighbors.isEmpty() ? "(none)" : String.join(", ", neighbors)));
        }
    }

    // ------------------------------------------------------------------
    // Sample data
    // ------------------------------------------------------------------

    /** Build a hardcoded sample hospital for demos and testing. */
    public void loadDefaultHospital() {
        addDepartment(new Department("ER",        "Emergency",     10));
        addDepartment(new Department("Radiology", "Imaging",        5));
        addDepartment(new Department("Lab",       "Laboratory",     6));
        addDepartment(new Department("Surgery",   "Surgery",        4));
        addDepartment(new Department("ICU",       "Critical Care",  4));
        addDepartment(new Department("Ward",      "General",       20));
        addDepartment(new Department("Pharmacy",  "Pharmacy",       8));
        addDepartment(new Department("Discharge", "Discharge",    100));

        // two-way transfers
        addTwoWayTransfer("ER", "Radiology");
        addTwoWayTransfer("ER", "Lab");
        addTwoWayTransfer("Radiology", "Lab");
        addTwoWayTransfer("Surgery", "ICU");
        addTwoWayTransfer("ICU", "Ward");

        // one-way transfers
        addTransfer("ER", "Surgery");
        addTransfer("ER", "ICU");
        addTransfer("ER", "Ward");
        addTransfer("Radiology", "Surgery");
        addTransfer("Lab", "Ward");
        addTransfer("Surgery", "Ward");
        addTransfer("Ward", "Pharmacy");
        addTransfer("Ward", "Discharge");
        addTransfer("Pharmacy", "Discharge");
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Normalize a name so lookups ignore case and extra spaces. */
    private String key(String name) {
        return name == null ? null : name.trim().toLowerCase();
    }

    /** Walk the parent map backwards from goal to start, then reverse. */
    private List<String> buildPath(Map<String, String> parent, String start, String goal) {
        List<String> path = new ArrayList<>();
        String current = goal;
        while (current != null) {
            path.add(departments.get(current).getName());
            current = current.equals(start) ? null : parent.get(current);
        }
        Collections.reverse(path);
        return path;
    }
}
