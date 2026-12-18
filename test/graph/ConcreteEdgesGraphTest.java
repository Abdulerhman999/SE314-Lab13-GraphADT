package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    /*
     * Testing ConcreteEdgesGraph.toString() and Edge:
     *   - empty graph toString()
     *   - non-empty graph toString() contains vertices and "source -> target (weight)"
     *   - Edge getters: getSource(), getTarget(), getWeight(), toString()
     *   - Edge constructor invalid inputs: null source, null target, negative weight
     */

    @Test
    public void testToStringEmpty() {
        Graph<String> g = emptyInstance();
        String str = g.toString();
        assertTrue(str.contains("Vertices"));
        assertTrue(str.contains("(none)"));
    }

    @Test
    public void testToStringWithVerticesAndEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.add("C");
        String str = g.toString();
        assertTrue(str.contains("A"));
        assertTrue(str.contains("B"));
        assertTrue(str.contains("C"));
        assertTrue(str.contains("A -> B (5)"));
    }

    @Test
    public void testEdgeGettersAndToString() {
        Edge e = new Edge("X", "Y", 12);
        assertEquals("X", e.getSource());
        assertEquals("Y", e.getTarget());
        assertEquals(12, e.getWeight());
        assertEquals("X -> Y (12)", e.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSourceThrows() {
        new Edge(null, "B", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTargetThrows() {
        new Edge("A", null, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeightThrows() {
        new Edge("A", "B", -1);
    }
}
