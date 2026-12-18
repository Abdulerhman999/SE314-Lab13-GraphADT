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
 * An implementation of Graph using a list of mutable Vertex objects.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = a weighted directed graph G = (V, E) where
    //     V = { v.getLabel() | v in vertices }
    //     E = { (v.getLabel(), target, weight) | v in vertices,
    //           (target, weight) in v.getTargets().entrySet() }
    //
    // Representation invariant:
    //   - vertices != null
    //   - vertices contains no null elements
    //   - all Vertex objects in vertices have distinct labels
    //   - for every Vertex v in vertices, every target label in v.getTargets()
    //     corresponds to a Vertex in vertices, and every weight is > 0
    //
    // Safety from rep exposure:
    //   - vertices is private and final, and Vertex objects are never returned to callers.
    //   - vertices() returns an unmodifiable Set<String> of immutable String labels.
    //   - sources() and targets() return newly allocated HashMap<String, Integer> objects.

    /**
     * Create an empty ConcreteVerticesGraph.
     */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    /**
     * Check that the representation invariant holds.
     */
    private void checkRep() {
        assert vertices != null : "vertices list must not be null";
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null : "vertex entry must not be null";
            assert labels.add(v.getLabel()) : "duplicate vertex label: " + v.getLabel();
        }
        for (Vertex v : vertices) {
            for (Map.Entry<String, Integer> entry : v.getTargets().entrySet()) {
                assert labels.contains(entry.getKey()) : "target vertex must exist in graph: " + entry.getKey();
                assert entry.getValue() != null && entry.getValue() > 0 : "edge weight must be positive";
            }
        }
    }

    /**
     * Find a Vertex by its label, or return null if not found.
     */
    private Vertex findVertex(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("Vertex label cannot be null");
        }
        if (findVertex(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("Source and target vertices cannot be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("Edge weight cannot be negative: " + weight);
        }

        Vertex srcVertex = findVertex(source);
        if (weight == 0) {
            if (srcVertex == null) {
                return 0;
            }
            int prev = srcVertex.removeTarget(target);
            checkRep();
            return prev;
        }

        if (srcVertex == null) {
            srcVertex = new Vertex(source);
            vertices.add(srcVertex);
        }
        if (findVertex(target) == null) {
            vertices.add(new Vertex(target));
        }

        int prev = srcVertex.setTarget(target, weight);
        checkRep();
        return prev;
    }

    @Override
    public boolean remove(String vertex) {
        if (vertex == null) {
            return false;
        }
        Vertex targetVertex = findVertex(vertex);
        if (targetVertex == null) {
            return false;
        }

        Iterator<Vertex> iter = vertices.iterator();
        while (iter.hasNext()) {
            Vertex v = iter.next();
            if (v.getLabel().equals(vertex)) {
                iter.remove();
            } else {
                v.removeTarget(vertex);
            }
        }

        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> result = new HashSet<>();
        for (Vertex v : vertices) {
            result.add(v.getLabel());
        }
        return Collections.unmodifiableSet(result);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        if (target == null) {
            throw new IllegalArgumentException("Target vertex cannot be null");
        }
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            Integer w = v.getTargets().get(target);
            if (w != null) {
                result.put(v.getLabel(), w);
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        if (source == null) {
            throw new IllegalArgumentException("Source vertex cannot be null");
        }
        Vertex srcVertex = findVertex(source);
        if (srcVertex == null) {
            return new HashMap<>();
        }
        return new HashMap<>(srcVertex.getTargets());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ConcreteVerticesGraph\n");
        sb.append("Vertices: ").append(vertices()).append("\n");
        sb.append("Edges:\n");
        boolean hasEdges = false;
        for (Vertex v : vertices) {
            for (Map.Entry<String, Integer> entry : v.getTargets().entrySet()) {
                sb.append("  ")
                  .append(v.getLabel())
                  .append(" -> ")
                  .append(entry.getKey())
                  .append(" (")
                  .append(entry.getValue())
                  .append(")\n");
                hasEdges = true;
            }
        }
        if (!hasEdges) {
            sb.append("  (none)\n");
        }
        return sb.toString();
    }
}

/**
 * A mutable vertex in a weighted directed graph, storing its label and
 * outgoing weighted edges.
 * This class is internal to the rep of ConcreteVerticesGraph.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    // Abstraction function:
    //   AF(label, targets) = a graph vertex labeled `label` with outgoing
    //     directed edges to each key `t` in `targets` with positive weight `targets.get(t)`.
    //
    // Representation invariant:
    //   - label != null
    //   - targets != null
    //   - no null keys or null values in targets
    //   - every weight in targets.values() is > 0
    //
    // Safety from rep exposure:
    //   - label is private, final, and immutable (String).
    //   - targets is private and final; getTargets() returns an unmodifiable copy.

    /**
     * Construct a new Vertex with the given label and no outgoing edges.
     *
     * @param label non-null vertex label
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("Vertex label cannot be null");
        }
        this.label = label;
        checkRep();
    }

    /**
     * Check that the representation invariant holds.
     */
    private void checkRep() {
        assert label != null : "vertex label must not be null";
        assert targets != null : "targets map must not be null";
        for (Map.Entry<String, Integer> entry : targets.entrySet()) {
            assert entry.getKey() != null : "target label must not be null";
            assert entry.getValue() != null && entry.getValue() > 0 : "edge weight must be positive";
        }
    }

    /**
     * @return the label of this vertex
     */
    public String getLabel() {
        return label;
    }

    /**
     * Add or update an outgoing edge from this vertex to target.
     *
     * @param target target vertex label (non-null)
     * @param weight positive weight of the edge
     * @return previous weight, or 0 if no edge existed
     */
    public int setTarget(String target, int weight) {
        if (target == null || weight <= 0) {
            throw new IllegalArgumentException("Target must be non-null and weight must be positive");
        }
        Integer prev = targets.put(target, weight);
        checkRep();
        return prev == null ? 0 : prev;
    }

    /**
     * Remove an outgoing edge from this vertex to target, if present.
     *
     * @param target target vertex label
     * @return previous weight, or 0 if no edge existed
     */
    public int removeTarget(String target) {
        if (target == null) {
            return 0;
        }
        Integer prev = targets.remove(target);
        checkRep();
        return prev == null ? 0 : prev;
    }

    /**
     * @return an unmodifiable view of a copy of the outgoing edges map
     */
    public Map<String, Integer> getTargets() {
        return Collections.unmodifiableMap(new HashMap<>(targets));
    }

    @Override
    public String toString() {
        return label + " -> " + targets.toString();
    }
}
