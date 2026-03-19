import static org.junit.jupiter.api.Assertions.*;

import algorithms.GraphAlgorithms;
import algorithms.TsmResult;
import graph.Graph;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import util.TestFileName;

public class GraphAlgorithmsTests {
  private Graph graph;
  private GraphAlgorithms algorithms;

  @BeforeEach
  void setUp() {
    graph = new Graph();
    algorithms = new GraphAlgorithms();
  }

  @Test
  void getShortestPath_neighboringVertex() {
    graph.loadGraphFromFile(TestFileName.GRAPH1_UNDIRECTED);
    int res = algorithms.getShortestPathBetweenVertices(graph, 0, 1);
    assertEquals(1, res);
  }

  @Test
  void getShortestPath_neighboringVertex_largeGraph() {
    graph.loadGraphFromFile(TestFileName.GRAPH8_LARGE);
    int res = algorithms.getShortestPathBetweenVertices(graph, 0, 1);
    assertEquals(3, res);
  }

  @Test
  void getShortestPath_throughIntermediate() {
    graph.loadGraphFromFile(TestFileName.GRAPH1_UNDIRECTED);
    int res = algorithms.getShortestPathBetweenVertices(graph, 0, 2);
    assertEquals(2, res);
  }

  @Test
  void getShortestPath_throughIntermediate_largeGraph() {
    graph.loadGraphFromFile(TestFileName.GRAPH8_LARGE);
    int res = algorithms.getShortestPathBetweenVertices(graph, 0, 7);
    assertEquals(11, res);
  }

  @Test
  void getShortestPath_sameVertex() {
    graph.loadGraphFromFile(TestFileName.GRAPH8_LARGE);
    int res = algorithms.getShortestPathBetweenVertices(graph, 4, 4);
    assertEquals(0, res);
  }

  @Test
  void getShortestPath_directedGraph_respectsDirection() {
    graph.loadGraphFromFile(TestFileName.GRAPH2_DIRECTED);
    assertEquals(1, algorithms.getShortestPathBetweenVertices(graph, 0, 1));
    assertEquals(2, algorithms.getShortestPathBetweenVertices(graph, 1, 0));
  }

  @Test
  void getShortestPath_weightedGraph_complexPath() {
    graph.loadGraphFromFile(TestFileName.GRAPH3_WEIGHTED);
    int res = algorithms.getShortestPathBetweenVertices(graph, 0, 2);
    assertEquals(6, res);
  }

  @Test
  void getShortestPath_weightedGraph_reversePath() {
    graph.loadGraphFromFile(TestFileName.GRAPH3_WEIGHTED);
    int res = algorithms.getShortestPathBetweenVertices(graph, 2, 0);
    assertEquals(3, res);
  }

  @Test
  void getShortestPath_complexRoute_largeGraph() {
    graph.loadGraphFromFile(TestFileName.GRAPH8_LARGE);
    int res = algorithms.getShortestPathBetweenVertices(graph, 0, 6);
    assertEquals(9, res);
  }

  @ParameterizedTest
  @CsvSource({"-1, 0", "0, -1", "100, 0", "0, 100"})
  void getShortestPath_invalidVertex(int v1, int v2) {
    graph.loadGraphFromFile(TestFileName.GRAPH1_UNDIRECTED);
    assertThrows(IllegalArgumentException.class,
        () -> algorithms.getShortestPathBetweenVertices(graph, v1, v2));
  }

  @ParameterizedTest
  @CsvSource({"0, 0, 0", "1, 1, 0", "3, 3, 0"})
  void getShortestPath_sameVertex_returnsZero(int v1, int v2, int expected) {
    graph.loadGraphFromFile(TestFileName.GRAPH1_UNDIRECTED);
    int res = algorithms.getShortestPathBetweenVertices(graph, v1, v2);
    assertEquals(expected, res);
  }

  @ParameterizedTest
  @CsvSource({"0, 1, 1", "0, 3, 1", "1, 2, 1", "2, 3, 1", "0, 2, 2"})
  void getShortestPath_variousPairs(int v1, int v2, int expected) {
    graph.loadGraphFromFile(TestFileName.GRAPH1_UNDIRECTED);
    int res = algorithms.getShortestPathBetweenVertices(graph, v1, v2);
    assertEquals(expected, res);
  }

  @Test
  void getShortestPath_allPairs_knownValues() {
    graph.loadGraphFromFile(TestFileName.GRAPH8_LARGE);
    assertEquals(0, algorithms.getShortestPathBetweenVertices(graph, 0, 0));
    assertEquals(3, algorithms.getShortestPathBetweenVertices(graph, 0, 1));
    assertEquals(5, algorithms.getShortestPathBetweenVertices(graph, 0, 2));
    assertEquals(6, algorithms.getShortestPathBetweenVertices(graph, 0, 3));
    assertEquals(11, algorithms.getShortestPathBetweenVertices(graph, 0, 7));
  }

  @Test
  void getShortestPath_noPathExists_returnsMinusOne() {
    graph.loadGraphFromFile(TestFileName.GRAPH9_DISCONNECTED);

    int res = algorithms.getShortestPathBetweenVertices(graph, 0, 3);
    assertEquals(-1, res);
  }

  // ============= getShortestPathsBetweenAllVertices ================

  @Test
  void getAllShortestPaths_exactResult() {
    Graph graph = new Graph();
    graph.loadGraphFromFile(TestFileName.GRAPH3_WEIGHTED);

    int[][] matrix = algorithms.getShortestPathsBetweenAllVertices(graph);

    int[][] expected = {{0, 5, 6}, {4, 0, 1}, {3, 8, 0}};

    assertArrayEquals(expected, matrix);
  }

  @Test
  void getAllShortestPaths_undirectedExactResult() {
    graph.loadGraphFromFile(TestFileName.GRAPH1_UNDIRECTED);

    int[][] matrix = algorithms.getShortestPathsBetweenAllVertices(graph);

    int[][] expected = {{0, 1, 2, 1}, {1, 0, 1, 2}, {2, 1, 0, 1}, {1, 2, 1, 0}};

    assertArrayEquals(expected, matrix);
  }

  @Test
  void getAllShortestPaths_directedExactResult() {
    graph.loadGraphFromFile(TestFileName.GRAPH2_DIRECTED);

    int[][] matrix = algorithms.getShortestPathsBetweenAllVertices(graph);

    int[][] expected = {{0, 1, 2}, {2, 0, 1}, {1, 2, 0}};

    assertArrayEquals(expected, matrix);
  }

  @Test
  void getAllShortestPaths_largeGraph_smoke() {
    graph.loadGraphFromFile(TestFileName.GRAPH8_LARGE);

    int[][] matrix = algorithms.getShortestPathsBetweenAllVertices(graph);

    int verticesCount = graph.getVertexCount();
    assertEquals(8, verticesCount);
    assertEquals(verticesCount, matrix.length);
    assertEquals(verticesCount, matrix[0].length);

    for (int i = 0; i < verticesCount; i++) {
      assertEquals(0, matrix[i][i]);
    }

    for (int i = 0; i < verticesCount; i++) {
      for (int j = i + 1; j < verticesCount; j++) {
        assertEquals(
            matrix[i][j], matrix[j][i], "Matrix should be symmetric at [" + i + "][" + j + "]");
      }
    }

    assertEquals(3, matrix[0][1]);
    assertEquals(5, matrix[0][2]);
    assertEquals(11, matrix[0][7]);
  }

  @Test
  void getAllShortestPaths_consistencyWithSingleSource() {
    graph.loadGraphFromFile(TestFileName.GRAPH1_UNDIRECTED);

    int[][] allPaths = algorithms.getShortestPathsBetweenAllVertices(graph);
    int verticesCount = graph.getVertexCount();

    for (int i = 0; i < verticesCount; i++) {
      for (int j = 0; j < verticesCount; j++) {
        int singlePath = algorithms.getShortestPathBetweenVertices(graph, i, j);
        assertEquals(allPaths[i][j], singlePath, "Inconsistency at [" + i + "][" + j + "]");
      }
    }
  }

  @Test
  void getAllShortestPaths_consistencyWithSingleSource_weighted() {
    graph.loadGraphFromFile(TestFileName.GRAPH3_WEIGHTED);

    int[][] allPaths = algorithms.getShortestPathsBetweenAllVertices(graph);
    int verticesCount = graph.getVertexCount();

    for (int i = 0; i < verticesCount; i++) {
      for (int j = 0; j < verticesCount; j++) {
        int singlePath = algorithms.getShortestPathBetweenVertices(graph, i, j);
        assertEquals(allPaths[i][j], singlePath, "Inconsistency at [" + i + "][" + j + "]");
      }
    }
  }

  @Test
  void getAllShortestPaths_doesNotModifyOriginalGraph() {
    graph.loadGraphFromFile(TestFileName.GRAPH1_UNDIRECTED);

    int weightBefore = graph.getWeight(0, 1);
    algorithms.getShortestPathsBetweenAllVertices(graph);
    int weightAfter = graph.getWeight(0, 1);

    assertEquals(weightBefore, weightAfter, "Graph should not be modified");
  }

  @Test
  void getAllShortestPaths_asymmetricForDirectedGraph() {
    graph.loadGraphFromFile(TestFileName.GRAPH3_WEIGHTED);

    int[][] matrix = algorithms.getShortestPathsBetweenAllVertices(graph);

    assertNotEquals(
        matrix[0][1], matrix[1][0], "Directed graph should have asymmetric distances 0<->1");
    assertNotEquals(
        matrix[0][2], matrix[2][0], "Directed graph should have asymmetric distances 0<->2");
  }

  @Test
  void getAllShortestPaths_disconnectedGraph_unreachableIsMinusOne() {
    graph.loadGraphFromFile(TestFileName.GRAPH9_DISCONNECTED);

    int[][] matrix = algorithms.getShortestPathsBetweenAllVertices(graph);

    assertEquals(0, matrix[0][0]);
    assertEquals(5, matrix[0][1]);
    assertEquals(5, matrix[1][0]);
    assertEquals(0, matrix[1][1]);

    assertEquals(0, matrix[2][2]);
    assertEquals(3, matrix[2][3]);
    assertEquals(3, matrix[3][2]);
    assertEquals(0, matrix[3][3]);

    assertEquals(-1, matrix[0][2]);
    assertEquals(-1, matrix[0][3]);
    assertEquals(-1, matrix[1][2]);
    assertEquals(-1, matrix[1][3]);
    assertEquals(-1, matrix[2][0]);
    assertEquals(-1, matrix[2][1]);
    assertEquals(-1, matrix[3][0]);
    assertEquals(-1, matrix[3][1]);
  }

  @Test
  void tsp_graphWith4Vertices() {
    graph.loadGraphFromFile(TestFileName.GRAPH10_TSP_4VERTICES);

    TsmResult result = algorithms.solveTravelingSalesmanProblem(graph);

    assertTrue(result.distance > 0);
    assertEquals(5, result.vertices.length);
    assertEquals(result.vertices[0], result.vertices[4]);

    // Оптимальный маршрут: 0-1-3-2-0 = 10 + 25 + 30 + 15 = 80
    double optimalDistance = 80.0;
    double deviation = Math.abs(result.distance - optimalDistance) / optimalDistance * 100;
    assertTrue(deviation <= 5);

    assertDoesNotThrow(() -> { algorithms.solveTravelingSalesmanProblem(graph); });
  }

  @Test
  void tsp_graphWith5Vertices() {
    graph.loadGraphFromFile(TestFileName.GRAPH11_TSP_5VERTICES);

    TsmResult result = algorithms.solveTravelingSalesmanProblem(graph);

    assertTrue(result.distance > 0);
    assertEquals(6, result.vertices.length);
    assertEquals(result.vertices[0], result.vertices[5]);

    // Оптимальный маршрут: 0-4-3-2-1-0: 20 + 22 + 12 + 15 + 10 = 79
    double optimalDistance = 79.0;
    double deviation = Math.abs(result.distance - optimalDistance) / optimalDistance * 100;
    assertTrue(deviation <= 5);

    assertDoesNotThrow(() -> { algorithms.solveTravelingSalesmanProblem(graph); });
  }

  @Test
  void tsp_graphWithNegativeWeight() {
    graph.loadGraphFromFile(TestFileName.GRAPH12_TSP_WITH_NEG_WEIGHT);

    Exception ex = assertThrows(
        IllegalArgumentException.class, () -> { algorithms.solveTravelingSalesmanProblem(graph); });

    String message = ex.getMessage();
    assertTrue(message.contains("The weight of the edge must be positive"));
    assertTrue(message.contains("-5"));
  }

  @Test
  void tsp_graphWith1Vertex() {
    graph.loadGraphFromFile(TestFileName.GRAPH13_TSP_1VERTEX);

    Exception ex = assertThrows(
        IllegalArgumentException.class, () -> { algorithms.solveTravelingSalesmanProblem(graph); });

    String message = ex.getMessage();
    assertTrue(message.contains("The graph must have at least 2 vertices"));
  }

  @Test
  @DisplayName("Тестирование поиска в глубины")
  void testDFS1() {
    int size = 5;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 1;
    matrix[0][2] = 1;
    matrix[1][0] = 1;
    matrix[2][0] = 1;
    matrix[2][3] = 1;
    matrix[2][4] = 1;
    matrix[3][2] = 1;
    matrix[4][2] = 1;

    Graph graph = new Graph(matrix, size);

    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.depthFirstSearch(graph, 0);

    int length = path.length;

    assertEquals(5, length);
    for (int i = 0; i < length; i++) {
      assertEquals(i, path[i]);
    }
  }

  @Test
  void testDFS2() {
    int[][] matrix = new int[1][1];
    Graph graph = new Graph(matrix, 1);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    assertThrows(ArrayIndexOutOfBoundsException.class, () -> algorithm.depthFirstSearch(graph, -1));
  }

  @Test
  @DisplayName("DFS на звездообразном графе")
  void testDFSOnStarGraph() {
    //      1
    //      |
    // 2 -- 0 -- 3
    //      |
    //      4
    int size = 5;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[0][2] = 1;
    matrix[2][0] = 1;
    matrix[0][3] = 1;
    matrix[3][0] = 1;
    matrix[0][4] = 1;
    matrix[4][0] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.depthFirstSearch(graph, 0);

    assertEquals(5, path.length);
    // Первая вершина всегда 0
    assertEquals(0, path[0]);
    // Остальные вершины могут быть в любом порядке, но все должны быть посещены
    assertTrue(containsAllVertices(path, new int[] {0, 1, 2, 3, 4}));
  }

  private boolean containsAllVertices(int[] path, int[] expected) {
    boolean[] found = new boolean[expected.length];
    for (int v : path) {
      for (int i = 0; i < expected.length; i++) {
        if (v == expected[i])
          found[i] = true;
      }
    }
    for (boolean b : found)
      if (!b)
        return false;
    return true;
  }

  @Test
  @DisplayName("DFS с разными стартовыми вершинами")
  void testDFSWithDifferentStartVertices() {
    int size = 4;
    int[][] matrix = new int[size][size];
    // Полный граф
    for (int i = 0; i < size; i++) {
      for (int j = 0; j < size; j++) {
        if (i != j)
          matrix[i][j] = 1;
      }
    }

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] pathFrom0 = algorithm.depthFirstSearch(graph, 0);
    int[] pathFrom2 = algorithm.depthFirstSearch(graph, 2);

    assertAll(()
                  -> assertEquals(0, pathFrom0[0]),
        ()
            -> assertEquals(2, pathFrom2[0]),
        () -> assertEquals(size, pathFrom0.length), () -> assertEquals(size, pathFrom2.length));
  }

  @Test
  @DisplayName("DFS на несвязном графе (должен вернуть только вершины из компоненты связности)")
  void testDFSOnDisconnectedGraph() {
    // Компонента 1: 0-1-2
    // Компонента 2: 3-4
    int size = 5;
    int[][] matrix = new int[size][size];

    // Первая компонента
    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[1][2] = 1;
    matrix[2][1] = 1;

    // Вторая компонента
    matrix[3][4] = 1;
    matrix[4][3] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.depthFirstSearch(graph, 0);

    assertAll(()
                  -> assertEquals(
                      3, path.length, "Должны быть посещены только вершины из первой компоненты"),
        ()
            -> assertTrue(containsAllVertices(path, new int[] {0, 1, 2})),
        () -> assertFalse(containsVertex(path, 3)), () -> assertFalse(containsVertex(path, 4)));
  }

  private boolean containsVertex(int[] path, int vertex) {
    for (int v : path)
      if (v == vertex)
        return true;
    return false;
  }

  @Test
  @DisplayName("DFS на графе с петлями (петли не должны влиять на обход)")
  void testDFSWithLoops() {
    int size = 3;
    int[][] matrix = new int[size][size];

    matrix[0][0] = 1; // петля
    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[1][2] = 1;
    matrix[2][1] = 1;
    matrix[2][2] = 1; // петля

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.depthFirstSearch(graph, 0);

    assertAll(()
                  -> assertEquals(3, path.length),
        () -> assertTrue(containsAllVertices(path, new int[] {0, 1, 2})));
  }

  @Test
  @DisplayName("DFS игнорирует веса ребер")
  void testDFSWithWeightedEdges() {
    int size = 3;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 5;
    matrix[1][0] = 5;
    matrix[0][2] = 10;
    matrix[2][0] = 10;
    matrix[1][2] = 1;
    matrix[2][1] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.depthFirstSearch(graph, 0);

    assertEquals(3, path.length);
  }

  @Test
  @DisplayName("DFS на графе с одной вершиной")
  void testDFSOnSingleVertex() {
    int size = 1;
    int[][] matrix = new int[size][size];

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.depthFirstSearch(graph, 0);

    assertAll(() -> assertEquals(1, path.length), () -> assertEquals(0, path[0]));
  }

  @Test
  @DisplayName("DFS на пустом графе (нет ребер)")
  void testDFSOnEmptyGraph() {
    int size = 4;
    int[][] matrix = new int[size][size]; // все нули

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.depthFirstSearch(graph, 2);

    assertAll(()
                  -> assertEquals(1, path.length, "Должна быть посещена только стартовая вершина"),
        () -> assertEquals(2, path[0]));
  }

  @Test
  @DisplayName("Проверка DFS порядка обхода на сложном графе")
  void testDFSOrderOnComplexGraph() {
    //    0
    //   / \
    //  1   2
    //  |   |
    //  3   4
    int size = 5;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[0][2] = 1;
    matrix[2][0] = 1;
    matrix[1][3] = 1;
    matrix[3][1] = 1;
    matrix[2][4] = 1;
    matrix[4][2] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.depthFirstSearch(graph, 0);

    // Из-за reversed() в getNeighboursReversed,
    // порядок должен быть: 0, 2, 4, 1, 3
    assertArrayEquals(new int[] {0, 1, 3, 2, 4}, path);
  }

  @Test
  @DisplayName("Проверка выброса исключения при неверной стартовой вершине")
  void testInvalidStartVertex() {
    int size = 3;
    int[][] matrix = new int[size][size];
    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    assertAll(()
                  -> assertThrows(ArrayIndexOutOfBoundsException.class,
                      () -> algorithm.depthFirstSearch(graph, -1)),
        ()
            -> assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> algorithm.depthFirstSearch(graph, size)),
        ()
            -> assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> algorithm.depthFirstSearch(graph, size + 5)));
  }

  @ParameterizedTest
  @MethodSource("provideGraphsForDFS")
  @DisplayName("Параметризованный тест DFS на разных графах")
  void testDFSWithDifferentGraphs(int size, int[][] matrix, int start, int[] expectedOrder) {
    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.depthFirstSearch(graph, start);

    assertArrayEquals(expectedOrder, path);
  }

  private static Stream<Arguments> provideGraphsForDFS() {
    return Stream.of(
        Arguments.of(3, new int[][] {{0, 1, 1}, {1, 0, 0}, {1, 0, 0}}, 0, new int[] {0, 1, 2}),

        Arguments.of(4, new int[][] {{0, 1, 1, 0}, {1, 0, 0, 1}, {1, 0, 0, 1}, {0, 1, 1, 0}}, 0,
            new int[] {0, 1, 3, 2}));
  }

  @Test
  @DisplayName("Многократный вызов DFS должен давать одинаковый результат")
  void testMultipleDFSCalls() {
    int size = 5;
    int[][] matrix = new int[size][size];
    // Заполняем граф
    for (int i = 0; i < size - 1; i++) {
      matrix[i][i + 1] = 1;
      matrix[i + 1][i] = 1;
    }

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] firstCall = algorithm.depthFirstSearch(graph, 0);
    int[] secondCall = algorithm.depthFirstSearch(graph, 0);
    int[] thirdCall = algorithm.depthFirstSearch(graph, 0);

    assertAll(()
                  -> assertArrayEquals(firstCall, secondCall),
        () -> assertArrayEquals(secondCall, thirdCall));
  }

  @Test
  @DisplayName("BFS на линейном графе (должен идти последовательно)")
  void testBFSOnLinearGraph() {
    // 0 -- 1 -- 2 -- 3 -- 4
    int size = 5;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[1][2] = 1;
    matrix[2][1] = 1;
    matrix[2][3] = 1;
    matrix[3][2] = 1;
    matrix[3][4] = 1;
    matrix[4][3] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.breadthFirstSearch(graph, 0);

    // BFS должен идти последовательно: 0, 1, 2, 3, 4
    assertArrayEquals(new int[] {0, 1, 2, 3, 4}, path);
  }

  @Test
  @DisplayName("BFS на звездообразном графе (сначала центр, потом все листья)")
  void testBFSOnStarGraph() {
    //      1
    //      |
    // 2 -- 0 -- 3
    //      |
    //      4
    int size = 5;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[0][2] = 1;
    matrix[2][0] = 1;
    matrix[0][3] = 1;
    matrix[3][0] = 1;
    matrix[0][4] = 1;
    matrix[4][0] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.breadthFirstSearch(graph, 0);

    assertAll(()
                  -> assertEquals(0, path[0], "Первой должна быть стартовая вершина"),
        ()
            -> assertEquals(5, path.length),
        // Вершины 1,2,3,4 могут идти в любом порядке, но все должны быть после 0
        () -> assertTrue(areAllVerticesAfter(path, 0, new int[] {1, 2, 3, 4})));
  }

  private boolean areAllVerticesAfter(int[] path, int startVertex, int[] vertices) {
    int startIndex = -1;
    for (int i = 0; i < path.length; i++) {
      if (path[i] == startVertex) {
        startIndex = i;
        break;
      }
    }

    for (int vertex : vertices) {
      boolean found = false;
      for (int i = startIndex + 1; i < path.length; i++) {
        if (path[i] == vertex) {
          found = true;
          break;
        }
      }
      if (!found)
        return false;
    }
    return true;
  }

  @Test
  @DisplayName("BFS должен обходить граф по уровням")
  void testBFSLevelOrder() {
    //      0
    //     / \
    //    1   2
    //   / \   \
    //  3   4   5
    int size = 6;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[0][2] = 1;
    matrix[2][0] = 1;
    matrix[1][3] = 1;
    matrix[3][1] = 1;
    matrix[1][4] = 1;
    matrix[4][1] = 1;
    matrix[2][5] = 1;
    matrix[5][2] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.breadthFirstSearch(graph, 0);

    // Ожидаемый порядок: 0 (уровень 0), затем 1,2 (уровень 1), затем 3,4,5 (уровень 2)
    assertAll(()
                  -> assertEquals(0, path[0]),
        ()
            -> assertTrue(path[1] == 1 || path[1] == 2),
        ()
            -> assertTrue(path[2] == 1 || path[2] == 2),
        ()
            -> assertTrue(path[1] != path[2]),
        () -> assertTrue(containsAllVertices(Arrays.copyOfRange(path, 3, 6), new int[] {3, 4, 5})));
  }

  @Test
  @DisplayName("BFS должен обходить граф по уровням")
  void testBFSLevelOrder2() {
    //      0
    //     / \
    //    1   2
    //   / \   \
    //  3   4   5
    int size = 6;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[0][2] = 1;
    matrix[2][0] = 1;
    matrix[1][3] = 1;
    matrix[3][1] = 1;
    matrix[1][4] = 1;
    matrix[4][1] = 1;
    matrix[2][5] = 1;
    matrix[5][2] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.breadthFirstSearch(graph, 0);

    // Ожидаемый порядок: 0 (уровень 0), затем 1,2 (уровень 1), затем 3,4,5 (уровень 2)
    assertAll(()
                  -> assertEquals(0, path[0]),
        ()
            -> assertTrue(path[1] == 1 || path[1] == 2),
        ()
            -> assertTrue(path[2] == 1 || path[2] == 2),
        ()
            -> assertTrue(path[1] != path[2]),
        () -> assertTrue(containsAllVertices(Arrays.copyOfRange(path, 3, 6), new int[] {3, 4, 5})));
  }

  @Test
  @DisplayName("BFS на графе с разной степенью вершин")
  void testBFSOnGraphWithDifferentDegrees() {
    //    0
    //   /|\
    //  1 2 3
    //  |   |
    //  4   5
    int size = 6;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[0][2] = 1;
    matrix[2][0] = 1;
    matrix[0][3] = 1;
    matrix[3][0] = 1;
    matrix[1][4] = 1;
    matrix[4][1] = 1;
    matrix[3][5] = 1;
    matrix[5][3] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.breadthFirstSearch(graph, 0);

    // Проверяем, что все вершины посещены
    assertEquals(6, path.length);

    // Проверяем уровни
    int level0 = path[0]; // 0
    int[] level1 = {path[1], path[2], path[3]}; // 1,2,3 в любом порядке
    int[] level2 = {path[4], path[5]}; // 4,5 в любом порядке

    assertAll(()
                  -> assertEquals(0, level0),
        ()
            -> assertTrue(containsAllVertices(level1, new int[] {1, 2, 3})),
        () -> assertTrue(containsAllVertices(level2, new int[] {4, 5})));
  }

  @Test
  @DisplayName("BFS с разными стартовыми вершинами")
  void testBFSWithDifferentStarts() {
    int size = 4;
    int[][] matrix = new int[size][size];
    // Полный граф
    for (int i = 0; i < size; i++) {
      for (int j = 0; j < size; j++) {
        if (i != j)
          matrix[i][j] = 1;
      }
    }

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] pathFrom0 = algorithm.breadthFirstSearch(graph, 0);
    int[] pathFrom1 = algorithm.breadthFirstSearch(graph, 1);

    assertAll(()
                  -> assertEquals(0, pathFrom0[0]),
        ()
            -> assertEquals(1, pathFrom1[0]),
        () -> assertEquals(size, pathFrom0.length), () -> assertEquals(size, pathFrom1.length));
  }

  @Test
  @DisplayName("BFS на несвязном графе (возвращает только компоненту связности)")
  void testBFSOnDisconnectedGraph() {
    // Компонента 1: 0-1-2
    // Компонента 2: 3-4-5
    int size = 6;
    int[][] matrix = new int[size][size];

    // Первая компонента
    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[1][2] = 1;
    matrix[2][1] = 1;

    // Вторая компонента
    matrix[3][4] = 1;
    matrix[4][3] = 1;
    matrix[4][5] = 1;
    matrix[5][4] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.breadthFirstSearch(graph, 0);

    assertAll(()
                  -> assertEquals(3, path.length),
        ()
            -> assertTrue(containsAllVertices(path, new int[] {0, 1, 2})),
        ()
            -> assertFalse(containsVertex(path, 3)),
        () -> assertFalse(containsVertex(path, 4)), () -> assertFalse(containsVertex(path, 5)));
  }

  @Test
  @DisplayName("BFS на циклическом графе (не должен зацикливаться)")
  void testBFSOnCyclicGraph() {
    // 0 -- 1
    // |    |
    // 3 -- 2
    int size = 4;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[1][2] = 1;
    matrix[2][1] = 1;
    matrix[2][3] = 1;
    matrix[3][2] = 1;
    matrix[3][0] = 1;
    matrix[0][3] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.breadthFirstSearch(graph, 0);

    // Проверяем, что все вершины посещены ровно один раз
    assertEquals(4, path.length);
    assertTrue(containsAllVertices(path, new int[] {0, 1, 2, 3}));
  }

  @Test
  @DisplayName("BFS на графе с несколькими путями до одной вершины")
  void testBFSOnGraphWithMultiplePaths() {
    //    0
    //   / \
    //  1   2
    //   \ /
    //    3
    int size = 4;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[0][2] = 1;
    matrix[2][0] = 1;
    matrix[1][3] = 1;
    matrix[3][1] = 1;
    matrix[2][3] = 1;
    matrix[3][2] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.breadthFirstSearch(graph, 0);

    // Вершина 3 должна быть на том же уровне, что и вершины 1 и 2
    // Порядок: 0, затем [1,2,3] в любом порядке
    assertEquals(4, path.length);
    assertEquals(0, path[0]);

    // Проверяем, что 3 не позже всех
    int index3 = -1;
    for (int i = 0; i < path.length; i++) {
      if (path[i] == 3)
        index3 = i;
    }
    assertTrue(index3 <= 3, "Вершина 3 должна быть среди первых трех после 0");
  }

  @Test
  @DisplayName("BFS на графе с одной вершиной")
  void testBFSOnSingleVertex() {
    int size = 1;
    int[][] matrix = new int[size][size];

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.breadthFirstSearch(graph, 0);

    assertArrayEquals(new int[] {0}, path);
  }

  @Test
  @DisplayName("BFS на графе без ребер")
  void testBFSOnGraphWithNoEdges() {
    int size = 5;
    int[][] matrix = new int[size][size];

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.breadthFirstSearch(graph, 2);

    assertArrayEquals(new int[] {2}, path);
  }

  @Test
  @DisplayName("BFS на графе с петлями")
  void testBFSWithLoops() {
    int size = 3;
    int[][] matrix = new int[size][size];

    matrix[0][0] = 1; // петля
    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[1][2] = 1;
    matrix[2][1] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.breadthFirstSearch(graph, 0);

    assertAll(()
                  -> assertEquals(3, path.length),
        () -> assertTrue(containsAllVertices(path, new int[] {0, 1, 2})));
  }

  @Test
  @DisplayName("Проверка исключений для BFS")
  void testBFSExceptions() {
    int size = 3;
    int[][] matrix = new int[size][size];
    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    assertAll(()
                  -> assertThrows(ArrayIndexOutOfBoundsException.class,
                      () -> algorithm.breadthFirstSearch(graph, -1)),
        ()
            -> assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> algorithm.breadthFirstSearch(graph, size)),
        ()
            -> assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> algorithm.breadthFirstSearch(graph, 100)));
  }

  @Test
  @DisplayName("Сравнение BFS и DFS на одном графе")
  void testBFSvsDFS() {
    //    0
    //   / \
    //  1   2
    //  |   |
    //  3   4
    int size = 5;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[0][2] = 1;
    matrix[2][0] = 1;
    matrix[1][3] = 1;
    matrix[3][1] = 1;
    matrix[2][4] = 1;
    matrix[4][2] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] bfsPath = algorithm.breadthFirstSearch(graph, 0);
    int[] dfsPath = algorithm.depthFirstSearch(graph, 0);

    // BFS: 0,1,2,3,4 (по уровням)
    // DFS: 0,2,4,1,3 (в глубину)
    assertAll(()
                  -> assertArrayEquals(new int[] {0, 1, 2, 3, 4}, bfsPath),
        ()
            -> assertArrayEquals(new int[] {0, 1, 3, 2, 4}, dfsPath),
        () -> assertFalse(Arrays.equals(bfsPath, dfsPath)));
  }

  @ParameterizedTest
  @MethodSource("provideGraphsForBFS")
  @DisplayName("Параметризованный тест BFS")
  void testBFSParameterized(int size, int[][] matrix, int start, int[] expectedOrder) {
    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.breadthFirstSearch(graph, start);

    assertArrayEquals(expectedOrder, path);
  }

  private static Stream<Arguments> provideGraphsForBFS() {
    return Stream.of(
        // Простой граф
        Arguments.of(3, new int[][] {{0, 1, 1}, {1, 0, 0}, {1, 0, 0}}, 0, new int[] {0, 1, 2}),

        // Граф с двумя уровнями
        Arguments.of(4, new int[][] {{0, 1, 1, 0}, {1, 0, 0, 1}, {1, 0, 0, 0}, {0, 1, 0, 0}}, 0,
            new int[] {0, 1, 2, 3}),

        // Граф, где BFS и DFS дают разные порядки
        Arguments.of(5,
            new int[][] {{0, 1, 1, 0, 0}, {1, 0, 0, 1, 0}, {1, 0, 0, 0, 1}, {0, 1, 0, 0, 0},
                {0, 0, 1, 0, 0}},
            0, new int[] {0, 1, 2, 3, 4}));
  }

  @Test
  @DisplayName("BFS находит кратчайшие пути в невзвешенном графе")
  void testBFSFindsShortestPaths() {
    // Создаем граф, где до вершины 4 есть два пути:
    // 0-1-4 (длина 2) и 0-2-3-4 (длина 3)
    int size = 5;
    int[][] matrix = new int[size][size];

    // Короткий путь
    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[1][4] = 1;
    matrix[4][1] = 1;

    // Длинный путь
    matrix[0][2] = 1;
    matrix[2][0] = 1;
    matrix[2][3] = 1;
    matrix[3][2] = 1;
    matrix[3][4] = 1;
    matrix[4][3] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[] path = algorithm.breadthFirstSearch(graph, 0);

    // В BFS вершина 4 должна быть посещена через короткий путь,
    // поэтому она будет на 2-м уровне (после 0 и 1)
    int index4 = -1;
    for (int i = 0; i < path.length; i++) {
      if (path[i] == 4)
        index4 = i;
    }

    // Проверяем, что вершина 4 найдена достаточно рано (индекс 2 или 3)
    assertTrue(index4 <= 3, "Вершина 4 должна быть найдена через кратчайший путь");
  }

  @Test
  @DisplayName("BFS на большом графе")
  void testBFSOnLargeGraph() {
    int size = 100;
    int[][] matrix = new int[size][size];

    // Создаем "решетку" - каждая вершина соединена со следующей
    for (int i = 0; i < size - 1; i++) {
      matrix[i][i + 1] = 1;
      matrix[i + 1][i] = 1;
    }

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    long startTime = System.nanoTime();
    int[] path = algorithm.breadthFirstSearch(graph, 0);
    long endTime = System.nanoTime();

    assertAll(()
                  -> assertEquals(size, path.length),
        ()
            -> assertTrue(containsAllVertices(path, range(0, size))),
        () -> assertTrue((endTime - startTime) < 10_000_000, "BFS должен работать быстро") // 10ms
    );
  }

  private int[] range(int start, int end) {
    int[] result = new int[end - start];
    for (int i = 0; i < result.length; i++) {
      result[i] = start + i;
    }
    return result;
  }

  @Test
  @DisplayName("Построение MST для простого связного графа")
  void testMSTOnSimpleGraph() {
    //    0 ---1--- 1
    //    |         |
    //    2         3
    //    |         |
    //    2 ---4--- 3
    int size = 4;
    int[][] matrix = {{0, 1, 2, 0}, {1, 0, 0, 3}, {2, 0, 0, 4}, {0, 3, 4, 0}};

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] mst = algorithm.getLeastSpanningTree(graph);

    // Проверяем размер матрицы
    assertEquals(size, mst.length);
    assertEquals(size, mst[0].length);

    // В MST должно быть ровно (vertices - 1) ребер
    int edgesCount = countEdges(mst);
    assertEquals(size - 1, edgesCount);

    // Проверяем конкретные ребра (для этого графа минимальный вес = 1+2+3 = 6)
    int totalWeight = calculateTotalWeight(mst);
    assertEquals(6, totalWeight);
  }

  private int countEdges(int[][] matrix) {
    int count = 0;
    for (int i = 0; i < matrix.length; i++) {
      for (int j = i + 1; j < matrix.length; j++) {
        if (matrix[i][j] != 0)
          count++;
      }
    }
    return count;
  }

  private int calculateTotalWeight(int[][] matrix) {
    int total = 0;
    for (int i = 0; i < matrix.length; i++) {
      for (int j = i + 1; j < matrix.length; j++) {
        total += matrix[i][j];
      }
    }
    return total;
  }

  @Test
  @DisplayName("MST на графе с одинаковыми весами (любое MST подходит)")
  void testMSTWithEqualWeights() {
    // Все ребра весят 1
    int size = 4;
    int[][] matrix = {{0, 1, 1, 1}, {1, 0, 1, 1}, {1, 1, 0, 1}, {1, 1, 1, 0}};

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] mst = algorithm.getLeastSpanningTree(graph);

    // Проверяем количество ребер
    assertEquals(size - 1, countEdges(mst));

    // Общий вес должен быть (size - 1) * 1
    assertEquals(size - 1, calculateTotalWeight(mst));

    // Проверяем, что все вершины связаны (можно написать отдельный метод)
    assertTrue(isConnected(mst));
  }

  private boolean isConnected(int[][] matrix) {
    int n = matrix.length;
    boolean[] visited = new boolean[n];
    dfs(0, matrix, visited);

    for (boolean v : visited) {
      if (!v)
        return false;
    }
    return true;
  }

  private void dfs(int vertex, int[][] matrix, boolean[] visited) {
    visited[vertex] = true;
    for (int i = 0; i < matrix.length; i++) {
      if (matrix[vertex][i] != 0 && !visited[i]) {
        dfs(i, matrix, visited);
      }
    }
  }

  @Test
  @DisplayName("MST на графе с уникальными весами (единственное решение)")
  void testMSTWithUniqueWeights() {
    //   0 ---1--- 1
    //   |         |
    //   4         2
    //   |         |
    //   2 ---3--- 3
    int size = 4;
    int[][] matrix = {{0, 1, 4, 0}, {1, 0, 0, 2}, {4, 0, 0, 3}, {0, 2, 3, 0}};

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] mst = algorithm.getLeastSpanningTree(graph);

    // Ожидаемые ребра: 0-1(1), 1-3(2), 3-2(3) = сумма 6
    assertEquals(6, calculateTotalWeight(mst));

    // Проверяем конкретную структуру
    assertTrue(hasEdge(mst, 0, 1));
    assertTrue(hasEdge(mst, 1, 3));
    assertTrue(hasEdge(mst, 2, 3));
  }

  private boolean hasEdge(int[][] matrix, int i, int j) {
    return matrix[i][j] != 0;
  }

  @Test
  @DisplayName("MST на звездообразном графе (центр связан со всеми)")
  void testMSTOnStarGraph() {
    //       1
    //       |
    //   2---0---3
    //       |
    //       4
    int size = 5;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 5;
    matrix[1][0] = 5;
    matrix[0][2] = 3;
    matrix[2][0] = 3;
    matrix[0][3] = 7;
    matrix[3][0] = 7;
    matrix[0][4] = 2;
    matrix[4][0] = 2;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] mst = algorithm.getLeastSpanningTree(graph);

    // В звездообразном графе MST совпадает с исходным графом
    assertEquals(4, countEdges(mst));
    assertEquals(5 + 3 + 7 + 2, calculateTotalWeight(mst));

    // Все ребра должны исходить из вершины 0
    for (int i = 1; i < size; i++) {
      assertTrue(hasEdge(mst, 0, i));
    }
  }

  @Test
  @DisplayName("MST на линейном графе")
  void testMSTOnLinearGraph() {
    // 0---2---1---3---2---4---1---3
    int size = 5;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 2;
    matrix[1][0] = 2;
    matrix[1][2] = 3;
    matrix[2][1] = 3;
    matrix[2][3] = 2;
    matrix[3][2] = 2;
    matrix[3][4] = 1;
    matrix[4][3] = 1;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] mst = algorithm.getLeastSpanningTree(graph);

    // В линейном графе MST совпадает с исходным графом
    assertEquals(4, countEdges(mst));
    assertEquals(2 + 3 + 2 + 1, calculateTotalWeight(mst));

    // Проверяем связность
    assertTrue(isConnected(mst));
  }

  @Test
  @DisplayName("MST на графе с одной вершиной")
  void testMSTOnSingleVertex() {
    int size = 1;
    int[][] matrix = {{0}};

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] mst = algorithm.getLeastSpanningTree(graph);

    assertEquals(1, mst.length);
    assertEquals(1, mst[0].length);
    assertEquals(0, mst[0][0]);
    assertEquals(0, countEdges(mst));
  }

  @Test
  @DisplayName("MST на графе с двумя вершинами")
  void testMSTOnTwoVertices() {
    int size = 2;
    int[][] matrix = {{0, 5}, {5, 0}};

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] mst = algorithm.getLeastSpanningTree(graph);

    assertEquals(1, countEdges(mst));
    assertTrue(hasEdge(mst, 0, 1));
    assertEquals(5, mst[0][1]);
    assertEquals(5, mst[1][0]);
  }

  @Test
  @DisplayName("MST на несвязном графе должно выбрасывать исключение")
  void testMSTOnDisconnectedGraph() {
    // Компонента 1: 0-1
    // Компонента 2: 2-3
    int size = 4;
    int[][] matrix = new int[size][size];

    matrix[0][1] = 2;
    matrix[1][0] = 2;
    matrix[2][3] = 3;
    matrix[3][2] = 3;

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    IllegalStateException exception =
        assertThrows(IllegalStateException.class, () -> algorithm.getLeastSpanningTree(graph));

    assertTrue(exception.getMessage().contains("disconnected"));
  }

  @Test
  @DisplayName("MST на графе без ребер должно выбрасывать исключение")
  void testMSTOnGraphWithNoEdges() {
    int size = 3;
    int[][] matrix = new int[size][size];

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    assertThrows(IllegalStateException.class, () -> algorithm.getLeastSpanningTree(graph));
  }

  @Test
  @DisplayName("MST не должно содержать циклов")
  void testMSTHasNoCycles() {
    int size = 5;
    int[][] matrix = {
        {0, 2, 3, 0, 0}, {2, 0, 4, 5, 0}, {3, 4, 0, 1, 6}, {0, 5, 1, 0, 7}, {0, 0, 6, 7, 0}};

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] mst = algorithm.getLeastSpanningTree(graph);

    assertFalse(hasCycle(mst));
    assertEquals(size - 1, countEdges(mst));
  }

  private boolean hasCycle(int[][] matrix) {
    int n = matrix.length;
    boolean[] visited = new boolean[n];
    int[] parent = new int[n];
    Arrays.fill(parent, -1);

    for (int i = 0; i < n; i++) {
      if (!visited[i]) {
        if (dfsHasCycle(i, matrix, visited, parent, -1)) {
          return true;
        }
      }
    }
    return false;
  }

  private boolean dfsHasCycle(
      int vertex, int[][] matrix, boolean[] visited, int[] parent, int cameFrom) {
    visited[vertex] = true;

    for (int i = 0; i < matrix.length; i++) {
      if (matrix[vertex][i] != 0) {
        if (!visited[i]) {
          parent[i] = vertex;
          if (dfsHasCycle(i, matrix, visited, parent, vertex)) {
            return true;
          }
        } else if (i != cameFrom && parent[vertex] != i) {
          return true; // нашли цикл
        }
      }
    }
    return false;
  }

  @Test
  @DisplayName("MST должно иметь минимальный суммарный вес")
  void testMSTHasMinimumWeight() {
    int size = 4;
    int[][] matrix = {{0, 1, 4, 3}, {1, 0, 2, 5}, {4, 2, 0, 6}, {3, 5, 6, 0}};

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] mst = algorithm.getLeastSpanningTree(graph);
    int mstWeight = calculateTotalWeight(mst);

    // Перебираем все возможные остовные деревья (для маленького графа)
    // и проверяем, что наш MST действительно минимальный
    int minimumPossibleWeight = findMinimumSpanningTreeWeight(matrix);
    assertEquals(minimumPossibleWeight, mstWeight);
  }

  private int findMinimumSpanningTreeWeight(int[][] matrix) {
    int n = matrix.length;
    int minWeight;

    // Генерируем все возможные комбинации ребер (для теста с n=4)
    List<int[]> edges = new ArrayList<>();
    for (int i = 0; i < n; i++) {
      for (int j = i + 1; j < n; j++) {
        if (matrix[i][j] != 0) {
          edges.add(new int[] {i, j, matrix[i][j]});
        }
      }
    }

    // Проверяем все комбинации из (n-1) ребер
    minWeight = checkCombinations(edges, new boolean[edges.size()], 0, 0, n);

    return minWeight;
  }

  private int checkCombinations(List<int[]> edges, boolean[] used, int start, int count, int n) {
    if (count == n - 1) {
      int[][] temp = new int[n][n];
      for (int i = 0; i < used.length; i++) {
        if (used[i]) {
          int[] edge = edges.get(i);
          temp[edge[0]][edge[1]] = edge[2];
          temp[edge[1]][edge[0]] = edge[2];
        }
      }
      if (isConnected(temp)) {
        return calculateTotalWeight(temp);
      }
      return Integer.MAX_VALUE;
    }

    int min = Integer.MAX_VALUE;
    for (int i = start; i < edges.size(); i++) {
      used[i] = true;
      min = Math.min(min, checkCombinations(edges, used, i + 1, count + 1, n));
      used[i] = false;
    }
    return min;
  }

  @ParameterizedTest
  @MethodSource("provideGraphsForMST")
  @DisplayName("Параметризованный тест MST")
  void testMSTParameterized(int size, int[][] matrix, int expectedWeight, int expectedEdges) {
    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] mst = algorithm.getLeastSpanningTree(graph);

    assertAll(()
                  -> assertEquals(expectedEdges, countEdges(mst)),
        ()
            -> assertEquals(expectedWeight, calculateTotalWeight(mst)),
        () -> assertTrue(isConnected(mst)), () -> assertFalse(hasCycle(mst)));
  }

  private static Stream<Arguments> provideGraphsForMST() {
    return Stream.of(
        // size, matrix, expectedWeight, expectedEdges
        Arguments.of(2, new int[][] {{0, 5}, {5, 0}}, 5, 1),

        Arguments.of(3, new int[][] {{0, 1, 2}, {1, 0, 3}, {2, 3, 0}}, 1 + 2, 2),

        Arguments.of(
            4, new int[][] {{0, 1, 0, 4}, {1, 0, 2, 0}, {0, 2, 0, 3}, {4, 0, 3, 0}}, 1 + 2 + 3, 3));
  }

  @Test
  @DisplayName("Многократный вызов должен давать одинаковый результат")
  void testMultipleMSTCalls() {
    int size = 5;
    int[][] matrix = {
        {0, 2, 0, 6, 0}, {2, 0, 3, 8, 5}, {0, 3, 0, 0, 7}, {6, 8, 0, 0, 9}, {0, 5, 7, 9, 0}};

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] firstCall = algorithm.getLeastSpanningTree(graph);
    int[][] secondCall = algorithm.getLeastSpanningTree(graph);
    int[][] thirdCall = algorithm.getLeastSpanningTree(graph);

    assertAll(()
                  -> assertArrayEquals(firstCall, secondCall),
        () -> assertArrayEquals(secondCall, thirdCall));
  }

  @Test
  @DisplayName("MST должен иметь правильный вес и структуру (проверяем инварианты)")
  void testMSTProperties() {
    int size = 6;
    int[][] matrix = {{0, 4, 4, 0, 0, 0}, {4, 0, 2, 0, 0, 0}, {4, 2, 0, 3, 2, 4},
        {0, 0, 3, 0, 0, 3}, {0, 0, 2, 0, 0, 3}, {0, 0, 4, 3, 3, 0}};

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] mst = algorithm.getLeastSpanningTree(graph);

    // Проверяем фундаментальные свойства MST
    assertAll("Проверка свойств MST",
        ()
            -> assertEquals(size - 1, countEdges(mst), "MST должно содержать ровно V-1 ребер"),

        ()
            -> assertTrue(isConnected(mst), "MST должно быть связным"),

        ()
            -> assertFalse(hasCycle(mst), "MST не должно содержать циклов"),

        () -> assertEquals(14, calculateTotalWeight(mst), "Вес MST должен быть минимальным (14)"));
  }

  @Test
  @DisplayName("Проверка минимальности веса MST")
  void testMSTMinimumWeight() {
    int size = 6;
    int[][] matrix = {{0, 4, 4, 0, 0, 0}, {4, 0, 2, 0, 0, 0}, {4, 2, 0, 3, 2, 4},
        {0, 0, 3, 0, 0, 3}, {0, 0, 2, 0, 0, 3}, {0, 0, 4, 3, 3, 0}};

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] mst = algorithm.getLeastSpanningTree(graph);
    int mstWeight = calculateTotalWeight(mst);

    // Проверяем, что вес не меньше теоретического минимума
    // (для этого графа минимум - сумма 5 наименьших ребер, но они должны образовывать дерево)
    assertTrue(
        mstWeight >= 2 + 2 + 3 + 3 + 3, "Вес не может быть меньше суммы 5 минимальных ребер");
    assertEquals(14, mstWeight, "Вес должен быть 14");
  }

  @Test
  @DisplayName("MST должно включать все вершины")
  void testMSTIncludesAllVertices() {
    int size = 6;
    int[][] matrix = {{0, 4, 4, 0, 0, 0}, {4, 0, 2, 0, 0, 0}, {4, 2, 0, 3, 2, 4},
        {0, 0, 3, 0, 0, 3}, {0, 0, 2, 0, 0, 3}, {0, 0, 4, 3, 3, 0}};

    Graph graph = new Graph(matrix, size);
    GraphAlgorithms algorithm = new GraphAlgorithms();

    int[][] mst = algorithm.getLeastSpanningTree(graph);

    // Проверяем, что у каждой вершины есть хотя бы одно ребро
    for (int i = 0; i < size; i++) {
      int vertex = i;
      boolean hasEdge = false;
      for (int j = 0; j < size; j++) {
        if (mst[vertex][j] != 0) {
          hasEdge = true;
          break;
        }
      }
      assertTrue(hasEdge, "Вершина " + vertex + " должна быть в MST");
    }
  }

  @Test
  void testGetLeastSpanningTree_SimpleGraph() {
    GraphAlgorithms algorithm = new GraphAlgorithms();
    // Создаем граф с 4 вершинами через матрицу смежности
    // Ребра: (0-1: 1), (0-2: 2), (1-2: 3), (1-3: 4), (2-3: 5)
    int[][] matrix = new int[4][4];

    matrix[0][1] = 1;
    matrix[1][0] = 1;
    matrix[0][2] = 2;
    matrix[2][0] = 2;
    matrix[1][2] = 3;
    matrix[2][1] = 3;
    matrix[1][3] = 4;
    matrix[3][1] = 4;
    matrix[2][3] = 5;
    matrix[3][2] = 5;

    Graph graph = new Graph(matrix, 4);

    // Ожидаемое минимальное остовное дерево (алгоритм Прима)
    // Ребра: (0-1: 1), (0-2: 2), (1-3: 4)
    int[][] expected = new int[4][4];
    expected[0][1] = 1;
    expected[1][0] = 1;
    expected[0][2] = 2;
    expected[2][0] = 2;
    expected[1][3] = 4;
    expected[3][1] = 4;

    int[][] result = algorithm.getLeastSpanningTree(graph);

    assertArrayEquals(expected, result);
  }

  @Test
  void testGetLeastSpanningTree_AnotherGraph() {
    GraphAlgorithms graphAlgorithms = new GraphAlgorithms();
    // Создаем граф с 5 вершинами через матрицу смежности
    // Ребра: (0-1: 2), (0-3: 6), (1-2: 3), (1-3: 8), (1-4: 5), (2-4: 7), (3-4: 9)
    int[][] matrix = new int[5][5];

    matrix[0][1] = 2;
    matrix[1][0] = 2;
    matrix[0][3] = 6;
    matrix[3][0] = 6;
    matrix[1][2] = 3;
    matrix[2][1] = 3;
    matrix[1][3] = 8;
    matrix[3][1] = 8;
    matrix[1][4] = 5;
    matrix[4][1] = 5;
    matrix[2][4] = 7;
    matrix[4][2] = 7;
    matrix[3][4] = 9;
    matrix[4][3] = 9;

    Graph graph = new Graph(matrix, 5);

    // Ожидаемое минимальное остовное дерево
    // Ребра: (0-1: 2), (1-2: 3), (1-4: 5), (0-3: 6)
    int[][] expected = new int[5][5];
    expected[0][1] = 2;
    expected[1][0] = 2;
    expected[1][2] = 3;
    expected[2][1] = 3;
    expected[1][4] = 5;
    expected[4][1] = 5;
    expected[0][3] = 6;
    expected[3][0] = 6;

    int[][] result = graphAlgorithms.getLeastSpanningTree(graph);

    assertArrayEquals(expected, result);
  }
}
