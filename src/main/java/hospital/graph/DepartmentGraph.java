package hospital.graph;

import hospital.structures.FifoQueue;
import hospital.structures.UndoStack;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Undirected adjacency-list graph. Neighbors are visited in edge insertion order. */
public final class DepartmentGraph<T> {
    private final Map<T, Set<T>> neighbors = new LinkedHashMap<>();

    public void addDepartment(T department) {
        Objects.requireNonNull(department, "department");
        neighbors.putIfAbsent(department, new LinkedHashSet<>());
    }

    public void connect(T first, T second) {
        requireDepartment(first);
        requireDepartment(second);
        if (first.equals(second)) {
            throw new IllegalArgumentException("A transfer needs two different departments");
        }
        neighbors.get(first).add(second);
        neighbors.get(second).add(first);
    }

    public List<T> breadthFirst(T start) {
        return new ArrayList<>(breadthFirstParents(start).keySet());
    }

    /** Returns the minimum-hop path, or an empty list if there is no path. */
    public List<T> shortestRoute(T start, T destination) {
        requireDepartment(destination);
        Map<T, T> parents = breadthFirstParents(start);
        if (!parents.containsKey(destination)) {
            return List.of();
        }
        UndoStack<T> reversePath = new UndoStack<>();
        for (T step = destination; step != null; step = parents.get(step)) {
            reversePath.push(step);
        }
        List<T> route = new ArrayList<>(reversePath.size());
        while (!reversePath.isEmpty()) {
            route.add(reversePath.pop());
        }
        return route;
    }

    private Map<T, T> breadthFirstParents(T start) {
        requireDepartment(start);
        Map<T, T> parents = new LinkedHashMap<>();
        FifoQueue<T> pending = new FifoQueue<>();
        parents.put(start, null);
        pending.offer(start);
        while (!pending.isEmpty()) {
            T current = pending.poll();
            for (T next : neighbors.get(current)) {
                if (!parents.containsKey(next)) {
                    parents.put(next, current);
                    pending.offer(next);
                }
            }
        }
        return parents;
    }

    public List<T> depthFirst(T start) {
        requireDepartment(start);
        Set<T> visited = new LinkedHashSet<>();
        UndoStack<Iterator<T>> pending = new UndoStack<>();
        visited.add(start);
        pending.push(neighbors.get(start).iterator());
        while (!pending.isEmpty()) {
            Iterator<T> edges = pending.peek();
            if (!edges.hasNext()) {
                pending.pop();
            } else {
                T next = edges.next();
                if (visited.add(next)) {
                    pending.push(neighbors.get(next).iterator());
                }
            }
        }
        return new ArrayList<>(visited);
    }

    private void requireDepartment(T department) {
        if (!neighbors.containsKey(department)) {
            throw new IllegalArgumentException("Unknown department: " + department);
        }
    }
}
