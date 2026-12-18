package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    /*
     * Testing ConcreteVerticesGraph.toString() and Vertex:
     *   - empty graph toString()
     *   - non-empty graph toString() contains vertices and "source -> target (weight)"
     *   - Vertex getters, setTarget, removeTarget, toString, invalid inputs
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
    public void testVertexOperations() {
        Vertex v = new Vertex("A");
        assertEquals("A", v.getLabel());
        assertEquals(0, v.setTarget("B", 4));
        assertEquals(4, v.setTarget("B", 9));
        assertEquals(Integer.valueOf(9), v.getTargets().get("B"));
        assertEquals(9, v.removeTarget("B"));
        assertTrue(v.getTargets().isEmpty());
        assertTrue(v.toString().contains("A"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullLabelThrows() {
        new Vertex(null);
    }
}
