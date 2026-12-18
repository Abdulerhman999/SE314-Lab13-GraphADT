# SE-314 Lab 13: Abstract Data Type (Graph<L>)

- **Name:** Abdul Rehman
- **CMS ID:** 501174
- **Class:** BESE 15A

## Structure
- `src/graph/Graph.java` — Generic mutable weighted directed graph interface (`Graph<L>`)
- `src/graph/ConcreteEdgesGraph.java` — Edge-list implementation (`ConcreteEdgesGraph` + immutable `Edge`)
- `src/graph/ConcreteVerticesGraph.java` — Adjacency/vertex-list implementation (`ConcreteVerticesGraph` + mutable `Vertex`)
- `test/graph/GraphStaticTest.java` — Tests for `Graph.empty()`
- `test/graph/GraphInstanceTest.java` — Specification tests for all `Graph<String>` instance methods
- `test/graph/ConcreteEdgesGraphTest.java` — Tests `ConcreteEdgesGraph` and `Edge`
- `test/graph/ConcreteVerticesGraphTest.java` — Tests `ConcreteVerticesGraph` and `Vertex`

## Running Tests
Compile and run with assertions enabled (`-ea`) using JUnit 4 (`junit-4.13.2.jar` and `hamcrest-core-1.3.jar`).
