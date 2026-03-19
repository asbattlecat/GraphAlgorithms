package algorithms;

import collections.S21QueueImpl;
import collections.S21StackImpl;
import collections.interfaces.S21Queue;
import collections.interfaces.S21Stack;
import graph.Graph;
import graph.GraphService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class GraphAlgorithms {
  private static final int MAX_ITERATIONS = 100; // к-во итераций алгоритма
  private static final double ALPHA = 1.0; // влияние феромона
  private static final double BETA = 2.0; // влияние расстояния
  private static final double RHO = 0.1; // индекс испарения феромона
  private static final double Q = 100.0; // константа количества откладываемого феромона

  public int[] depthFirstSearch(Graph graph, int startVertex) {
    checkStartVertex(graph, startVertex);
    GraphService graphService = new GraphService(graph);
    S21Stack<Integer> stack = new S21StackImpl<>();

    List<Integer> result = new ArrayList<>(); // результат обхода (все посещенные вершины)
    boolean[] visited = new boolean[graph.getVertexCount()]; // список посещенных вершин

    stack.push(startVertex);
    visited[startVertex] = true;

    List<Integer> neighbours;

    while (!stack.isEmpty()) {
      Integer vertex = stack.pop();

      result.add(vertex);

      neighbours = graphService.getNeighboursReversed(vertex);
      for (Integer neighbour : neighbours) {
        if (!visited[neighbour]) { // проверка на то, что мы еще не посетили
          stack.push(neighbour);
          visited[neighbour] = true;
        }
      }
    }

    return listOfIntegerToArray(result);
  }

  public int[] breadthFirstSearch(Graph graph, int startVertex) {
    GraphService graphService = new GraphService(graph);
    S21Queue<Integer> queue = new S21QueueImpl<>();

    List<Integer> result = new ArrayList<>();
    boolean[] visited = new boolean[graph.getVertexCount()];

    queue.push(startVertex);
    visited[startVertex] = true;
    List<Integer> neighbours;

    while (!queue.isEmpty()) {
      Integer vertex = queue.pop();
      result.add(vertex);

      neighbours = graphService.getNeighbours(vertex);
      for (Integer neighbour : neighbours) {
        if (!visited[neighbour]) {
          queue.push(neighbour);
          visited[neighbour] = true;
        }
      }
    }

    return listOfIntegerToArray(result);
  }

  public int[][] getLeastSpanningTree(Graph graph) {
    GraphService service = new GraphService(graph);

    int verticesAmount = graph.getVertexCount();
    boolean[] inTree =
        new boolean[verticesAmount]; // для определения, находится ли вершина в остове
    int[] minEdge = new int[verticesAmount]; // минимальное по весу ребро до вершины
    int[] parent = new int[verticesAmount]; // родитель вершины дерева

    int start = 0; // вершина, с которой начинаем работу

    for (int i = 0; i < verticesAmount; i++) { // заполняем массивы начальными данными
      minEdge[i] = Integer.MAX_VALUE;
      parent[i] = -1;
    }

    minEdge[start] = 0; // т.к. вес до самой себя 0 (логично вроде)

    for (int i = 0; i < verticesAmount; i++) {
      int minWeight = Integer.MAX_VALUE; // минимальный вес ребра к вершине
      int vertex = -1; // вершина, которую мы будем вставлять в остновное дерево

      // тут мы находим следующую вершину, имеющую минимальный вес к текущему остовному дереву
      for (int j = 0; j < verticesAmount; j++) {
        if (!inTree[j] && minEdge[j] < minWeight) {
          minWeight = minEdge[j];
          vertex = j;
        }
      }

      if (vertex == -1) {
        throw new IllegalStateException(
            "the graph is disconnected, it is impossible to construct a spanning tree!");
      }

      // добавляем в остов вершину
      inTree[vertex] = true;

      // создаем инфу о весе ребер, ведущих к вершинам построенного дерева
      for (int k = 0; k < verticesAmount; k++) {
        int weight = service.getWeight(vertex, k);

        if (weight != 0 && weight < minEdge[k] && !inTree[k]) {
          minEdge[k] = weight;
          parent[k] = vertex;
        }
      }
    }

    return dataToAdjacencyMatrix(minEdge, parent, verticesAmount);
  }

  public int getShortestPathBetweenVertices(Graph graph, int vertex1, int vertex2) {
    final var INF = Integer.MAX_VALUE;

    var verticesCount = graph.getVertexCount();

    if (vertex1 < 0 || vertex1 >= verticesCount || vertex2 < 0 || vertex2 >= verticesCount) {
      throw new IllegalArgumentException("Invalid number of vertices");
    }

    var distances = new int[verticesCount];
    var visited = new boolean[verticesCount];
    Arrays.fill(distances, INF);
    distances[vertex1] = 0;

    for (var i = 0; i < verticesCount; i++) {
      var minDistance = INF;
      var currentVertex = -1;
      for (var vertex = 0; vertex < verticesCount; vertex++) {
        if (!visited[vertex] && distances[vertex] < minDistance) {
          minDistance = distances[vertex];
          currentVertex = vertex;
        }
      }

      if (currentVertex == -1 || distances[currentVertex] == INF) {
        break;
      }

      visited[currentVertex] = true;
      if (currentVertex == vertex2) {
        break;
      }

      for (var neighbor = 0; neighbor < verticesCount; neighbor++) {
        var weight = graph.getWeight(currentVertex, neighbor);

        if (weight > 0 && !visited[neighbor]) {
          var newDistance = distances[currentVertex] + weight;
          if (newDistance < distances[neighbor]) {
            distances[neighbor] = newDistance;
          }
        }
      }
    }

    var res = distances[vertex2];
    if (distances[vertex2] == INF) {
      res = -1;
    }
    return res;
  }

  public int[][] getShortestPathsBetweenAllVertices(Graph graph) {
    final var INF = Integer.MAX_VALUE;
    var verticesCount = graph.getVertexCount();
    var distances = new int[verticesCount][verticesCount];

    for (var i = 0; i < verticesCount; i++) {
      for (var j = 0; j < verticesCount; j++) {
        if (i == j) {
          distances[i][j] = 0;
        } else {
          var weight = graph.getWeight(i, j);
          distances[i][j] = (weight > 0) ? weight : INF;
        }
      }
    }

    for (var k = 0; k < verticesCount; k++) { // промежуточная вершина
      for (var i = 0; i < verticesCount; i++) { // начальная вершина
        for (var j = 0; j < verticesCount; j++) { // конечная вершина
          if (distances[i][k] != INF && distances[k][j] != INF) {
            var newDistance = distances[i][k] + distances[k][j];
            if (newDistance < distances[i][j]) {
              distances[i][j] = newDistance;
            }
          }
        }
      }
    }

    for (var i = 0; i < verticesCount; i++) {
      for (var j = 0; j < verticesCount; j++) {
        if (distances[i][j] == INF) {
          distances[i][j] = -1;
        }
      }
    }

    return distances;
  }

  public TsmResult solveTravelingSalesmanProblem(Graph graph) {
    validateGraph(graph);
    int vertexCount = graph.getVertexCount();
    int antCount = vertexCount; // к-во муравьев равно к-ву вершин (не обязательно)

    double[][] pheromones = new double[vertexCount][vertexCount];
    initPheromone(pheromones, vertexCount);

    TsmResult result = new TsmResult();
    result.distance = Double.MAX_VALUE;

    Random random = new Random();
    for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
      List<TsmResult> antPaths = new ArrayList<>();

      // Каждый муравей строит свой путь от рандомной вершины
      for (int ant = 0; ant < antCount; ant++) {
        int startVertex = random.nextInt(vertexCount);
        TsmResult antPath = buildAntPath(graph, pheromones, startVertex, ALPHA, BETA);
        antPaths.add(antPath);

        if (antPath.distance < result.distance) {
          result = antPath;
        }
      }
      // Обновляем феромоны
      updatePheromones(pheromones, antPaths, RHO, Q);
    }
    return result;
  }

  public TsmResult buildAntPath(
      Graph graph, double[][] pheromones, int startVertex, double alpha, double beta) {
    int vertexCount = graph.getVertexCount();
    boolean[] visited = new boolean[vertexCount];
    int[] path = new int[vertexCount + 1]; // +1 для возврата в начало
    double totalDistance = 0;

    path[0] = startVertex;
    visited[startVertex] = true;
    int currentVertex = startVertex;

    for (int i = 1; i < vertexCount; i++) {
      int nextVertex = selectNextVertex(graph, pheromones, currentVertex, visited, alpha, beta);
      path[i] = nextVertex;
      visited[nextVertex] = true;

      totalDistance += graph.getWeight(currentVertex, nextVertex);
      currentVertex = nextVertex;
    }

    path[vertexCount] = startVertex;
    totalDistance += graph.getWeight(currentVertex, startVertex);

    return createResult(path, totalDistance);
  }

  public int selectNextVertex(Graph graph, double[][] pheromones, int currentVertex,
      boolean[] visited, double alpha, double beta) {
    int vertexCount = graph.getVertexCount();
    double[] probabilities = new double[vertexCount];
    double sum = 0;

    for (int i = 0; i < vertexCount; i++) {
      if (!visited[i]) {
        double pheromone = pheromones[currentVertex][i];
        double distance = graph.getWeight(currentVertex, i);
        probabilities[i] = Math.pow(pheromone, alpha) * Math.pow(1.0 / distance, beta);
        sum += probabilities[i];
      }
    }

    if (sum == 0) {
      for (int i = 0; i < vertexCount; i++) {
        if (!visited[i]) {
          return i;
        }
      }
    }
    // Нормализация вероятностей
    for (int i = 0; i < vertexCount; i++) {
      probabilities[i] /= sum;
    }
    // Выбор вершины на основе вероятностей
    double random = Math.random();
    double cumulative = 0;
    for (int i = 0; i < vertexCount; i++) {
      if (!visited[i]) {
        cumulative += probabilities[i];
        if (random <= cumulative) {
          return i;
        }
      }
    }
    throw new IllegalStateException("Can't find next vertex");
  }

  public void initPheromone(double[][] pheromone, int vertexCount) {
    for (int i = 0; i < vertexCount; i++) {
      Arrays.fill(pheromone[i], 1.0);
    }
  }

  // Испарение феромона
  public void evaporatePheromones(double[][] pheromones, double evaporationRate) {
    int vertexCount = pheromones.length;
    for (int i = 0; i < vertexCount; i++) {
      for (int j = 0; j < vertexCount; j++) {
        pheromones[i][j] *= (1 - evaporationRate);
      }
    }
  }

  // Валидация графа
  public void validateGraph(Graph graph) {
    int vertexCount = graph.getVertexCount();
    if (vertexCount < 2)
      throw new IllegalArgumentException("The graph must have at least 2 vertices");
    // Проверяем, что все веса положительные
    for (int i = 0; i < vertexCount; i++) {
      for (int j = i + 1; j < vertexCount; j++) {
        double weight = graph.getWeight(i, j);
        if (weight <= 0) {
          throw new IllegalArgumentException("The weight of the edge must be positive " + weight);
        }
      }
    }
  }

  private void updatePheromones(
      double[][] pheromones, List<TsmResult> antPaths, double evaporationRate, double q) {
    // Сначала испаряем феромон
    evaporatePheromones(pheromones, evaporationRate);
    // Потом добавляем новые феромоны
    for (TsmResult path : antPaths) {
      addPheromonesForPath(pheromones, path, q);
    }
  }

  private void addPheromonesForPath(double[][] pheromones, TsmResult path, double q) {
    double delta = q / path.distance;
    // Добавляем феромон для каждого ребра в пути
    for (int j = 0; j < path.vertices.length - 1; j++) {
      int from = path.vertices[j];
      int to = path.vertices[j + 1];
      addPheromoneToEdge(pheromones, from, to, delta);
    }
  }

  private void addPheromoneToEdge(double[][] pheromones, int from, int to, double delta) {
    pheromones[from][to] += delta;
    pheromones[to][from] += delta;
  }

  public TsmResult createResult(int[] path, double distance) {
    TsmResult result = new TsmResult();
    result.vertices = path;
    result.distance = distance;
    return result;
  }

  private void checkStartVertex(Graph graph, int startVertex) {
    if (startVertex < 0 || startVertex >= graph.getVertexCount()) {
      throw new ArrayIndexOutOfBoundsException("There is no such startVertex");
    }
  }

  private int[] listOfIntegerToArray(List<Integer> list) {
    return list.stream().mapToInt(Integer::intValue).toArray();
  }

  private int[][] dataToAdjacencyMatrix(int[] edgeWeight, int[] parentVertex, int verticesAmount) {
    int[][] adjacencyMatrix = new int[verticesAmount][verticesAmount];

    for (int vertex = 0; vertex < verticesAmount; vertex++) {
      if (parentVertex[vertex] != -1) {
        int parent = parentVertex[vertex];
        int weight = edgeWeight[vertex];

        adjacencyMatrix[vertex][parent] = weight;
        adjacencyMatrix[parent][vertex] = weight;
      }
    }

    return adjacencyMatrix;
  }
}
