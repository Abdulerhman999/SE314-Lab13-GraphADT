package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph using a set of vertex labels and a list of
 * immutable Edge objects.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = a weighted directed graph G = (V, E) where
    //     V = { v | v in vertices }
    //     E = { (e.getSource(), e.getTarget(), e.getWeight()) | e in edges }
    //
    // Representation invariant:
    //   - vertices != null and edges != null
    //   - vertices contains no null elements
    //   - edges contains no null elements
    //   - for every e in edges:
    //       e.getWeight() > 0,
    //       vertices.contains(e.getSource()), and
    //       vertices.contains(e.getTarget())
    //   - no two edges in edges have the same (source, target) pair
    //
    // Safety from rep exposure:
    //   - All fields (vertices, edges) are private and final.
    //   - String labels and Edge objects are immutable.
    //   - vertices() returns an unmodifiable view of a defensive copy of vertices.
    //   - sources() and targets() return newly allocated HashMap instances.

    /**
     * Create an empty ConcreteEdgesGraph.
     */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /**
     * Check that the representation invariant holds.
     */
    private void checkRep() {
        assert vertices != null : "vertices set must not be null";
        assert edges != null : "edges list must not be null";

        for (String v : vertices) {
            assert v != null : "vertex label must not be null";
        }

        Set<String> seenPairs = new HashSet<>();
        for (Edge e : edges) {
            assert e != null : "edge must not be null";
            assert e.getWeight() > 0 : "edge weight in graph must be positive";
            assert vertices.contains(e.getSource()) : "edge source must be in vertices";
            assert vertices.contains(e.getTarget()) : "edge target must be in vertices";
            String pairKey = e.getSource() + "\0" + e.getTarget();
            assert seenPairs.add(pairKey) : "duplicate edge between same source and target";
        }
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Vertex label cannot be null");
        }
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("Source and target vertices cannot be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("Edge weight cannot be negative: " + weight);
        }

        int previousWeight = 0;
        Iterator<Edge> iter = edges.iterator();
        while (iter.hasNext()) {
            Edge e = iter.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                previousWeight = e.getWeight();
                iter.remove();
                break;
            }
        }

        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }

        checkRep();
        return previousWeight;
    }

    @Override
    public boolean remove(String vertex) {
        if (vertex == null || !vertices.contains(vertex)) {
            return false;
        }
        vertices.remove(vertex);
        Iterator<Edge> iter = edges.iterator();
        while (iter.hasNext()) {
            Edge e = iter.next();
            if (e.getSource().equals(vertex) || e.getTarget().equals(vertex)) {
                iter.remove();
            }
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        if (target == null) {
            throw new IllegalArgumentException("Target vertex cannot be null");
        }
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        if (source == null) {
            throw new IllegalArgumentException("Source vertex cannot be null");
        }
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ConcreteEdgesGraph\n");
        sb.append("Vertices: ").append(vertices).append("\n");
        sb.append("Edges:\n");
        if (edges.isEmpty()) {
            sb.append("  (none)\n");
        } else {
            for (Edge e : edges) {
                sb.append("  ").append(e.toString()).append("\n");
            }
        }
        return sb.toString();
    }
}

/**
 * An immutable weighted directed edge between two String vertex labels.
 * This class is internal to the rep of ConcreteEdgesGraph.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = a directed edge from vertex `source` to
    //     vertex `target` with weight `weight`.
    //
    // Representation invariant:
    //   - source != null
    //   - target != null
    //   - weight >= 0
    //
    // Safety from rep exposure:
    //   - All fields are private and final.
    //   - source and target are immutable Strings; weight is a primitive int.
    //   - No mutator methods exist.

    /**
     * Construct a new Edge with the given source, target, and non-negative weight.
     *
     * @param source source vertex label (must not be null)
     * @param target target vertex label (must not be null)
     * @param weight non-negative edge weight
     * @throws IllegalArgumentException if source or target is null, or weight is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException(
                    "Invalid edge parameters: source and target must be non-null and weight must be non-negative");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    /**
     * Check that the representation invariant holds.
     */
    private void checkRep() {
        assert source != null : "source must not be null";
        assert target != null : "target must not be null";
        assert weight >= 0 : "weight must be non-negative";
    }

    /**
     * @return the source vertex label
     */
    public String getSource() {
        return source;
    }

    /**
     * @return the target vertex label
     */
    public String getTarget() {
        return target;
    }

    /**
     * @return the weight of this edge
     */
    public int getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
