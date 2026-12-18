package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 *
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {

    /*
     * Testing strategy:
     *
     * Partition for add(vertex):
     *   - graph: empty, non-empty
     *   - vertex: not yet in graph (returns true), already in graph (returns false)
     *
     * Partition for set(source, target, weight):
     *   - weight: 0 (remove edge), > 0 (add or update edge)
     *   - edge existence: edge does not exist (returns 0), edge exists (returns previous weight)
     *   - vertices existence: neither in graph, one in graph, both in graph
     *   - self-loop: source.equals(target) vs source != target
     *
     * Partition for remove(vertex):
     *   - vertex in graph: isolated vertex, vertex with incoming edges only,
     *     vertex with outgoing edges only, vertex with both incoming and outgoing edges (including self-loop)
     *   - vertex not in graph: returns false, graph unchanged
     *
     * Partition for vertices():
     *   - empty graph, single vertex, multiple vertices
     *   - verify returned set is unmodifiable (UnsupportedOperationException) or defensive
     *
     * Partition for sources(target):
     *   - target not in graph -> empty map
     *   - target in graph with 0, 1, >1 incoming edges (including self-loop)
     *
     * Partition for targets(source):
     *   - source not in graph -> empty map
     *   - source in graph with 0, 1, >1 outgoing edges (including self-loop)
     */

    /**
     * Overridden by implementation-specific test classes.
     *
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    @Test
    public void testAddVerticesAndPreventDuplicates() {
        Graph<String> g = emptyInstance();
        assertTrue("expected true when adding new vertex A", g.add("A"));
        assertTrue("expected true when adding new vertex B", g.add("B"));
        assertFalse("expected false when adding duplicate vertex A", g.add("A"));

        Set<String> expected = new HashSet<>();
        expected.add("A");
        expected.add("B");
        assertEquals("expected vertices A and B", expected, g.vertices());
    }

    @Test
    public void testVerticesUnmodifiable() {
        Graph<String> g = emptyInstance();
        g.add("A");
        Set<String> verts = g.vertices();
        try {
            verts.add("B");
            fail("expected UnsupportedOperationException when modifying vertices() set");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        assertEquals("graph should still contain only A",
                Collections.singleton("A"), g.vertices());
    }

    @Test
    public void testSetAddUpdateAndDeleteEdges() {
        Graph<String> g = emptyInstance();

        // Add edge between vertices not yet in graph
        assertEquals("expected previous weight 0", 0, g.set("A", "B", 5));
        assertTrue(g.vertices().contains("A"));
        assertTrue(g.vertices().contains("B"));
        assertEquals(Integer.valueOf(5), g.targets("A").get("B"));
        assertEquals(Integer.valueOf(5), g.sources("B").get("A"));

        // Update existing edge
        assertEquals("expected previous weight 5", 5, g.set("A", "B", 10));
        assertEquals(Integer.valueOf(10), g.targets("A").get("B"));

        // Delete existing edge with weight 0
        assertEquals("expected previous weight 10", 10, g.set("A", "B", 0));
        assertTrue("expected no targets for A after deletion", g.targets("A").isEmpty());
        assertTrue("expected no sources for B after deletion", g.sources("B").isEmpty());
        // Vertices remain in graph after edge deletion
        assertTrue(g.vertices().contains("A"));
        assertTrue(g.vertices().contains("B"));

        // Delete non-existent edge
        assertEquals("expected 0 when deleting non-existent edge", 0, g.set("A", "C", 0));
        assertFalse("C should not be added when weight is 0", g.vertices().contains("C"));
    }

    @Test
    public void testSetSelfLoop() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "A", 7));
        assertEquals(Collections.singleton("A"), g.vertices());
        assertEquals(Collections.singletonMap("A", 7), g.sources("A"));
        assertEquals(Collections.singletonMap("A", 7), g.targets("A"));

        assertEquals(7, g.set("A", "A", 0));
        assertTrue(g.sources("A").isEmpty());
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testRemoveVertexWithAndWithoutEdges() {
        Graph<String> g = emptyInstance();
        g.add("Isolated");
        g.set("A", "B", 3);
        g.set("B", "C", 4);
        g.set("B", "B", 2);

        // Remove non-existent vertex
        assertFalse("expected false for non-existent vertex", g.remove("Z"));

        // Remove isolated vertex
        assertTrue("expected true removing isolated vertex", g.remove("Isolated"));
        assertFalse(g.vertices().contains("Isolated"));

        // Remove vertex with incoming, outgoing, and self-loop edges
        assertTrue("expected true removing B", g.remove("B"));
        assertFalse(g.vertices().contains("B"));
        assertTrue("A should have no outgoing edges after B removed", g.targets("A").isEmpty());
        assertTrue("C should have no incoming edges after B removed", g.sources("C").isEmpty());
    }

    @Test
    public void testSourcesAndTargetsMultiple() {
        Graph<String> g = emptyInstance();
        g.set("A", "C", 2);
        g.set("B", "C", 5);
        g.set("C", "D", 8);
        g.set("C", "E", 1);

        Map<String, Integer> expectedSources = new HashMap<>();
        expectedSources.put("A", 2);
        expectedSources.put("B", 5);
        assertEquals(expectedSources, g.sources("C"));

        Map<String, Integer> expectedTargets = new HashMap<>();
        expectedTargets.put("D", 8);
        expectedTargets.put("E", 1);
        assertEquals(expectedTargets, g.targets("C"));

        assertEquals(Collections.emptyMap(), g.sources("NonExistent"));
        assertEquals(Collections.emptyMap(), g.targets("NonExistent"));
    }
}
