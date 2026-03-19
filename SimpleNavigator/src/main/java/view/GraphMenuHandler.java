package view;

import algorithms.GraphAlgorithms;
import algorithms.TsmResult;
import graph.Graph;
import java.util.Arrays;
import java.util.Scanner;

public class GraphMenuHandler {
  private Scanner scanner;
  private Graph graph;
  private GraphAlgorithms graphAlgorithms;

  public GraphMenuHandler(Scanner scanner, Graph graph, GraphAlgorithms graphAlgorithms) {
    this.scanner = scanner;
    this.graph = graph;
    this.graphAlgorithms = graphAlgorithms;
  }

  public void loadGraphFromFile() {
    System.out.println("-LoadGraphFromFile-");
    getGraphPath();

    printFrameWall();
    System.out.println("Load graph from file:");
    printMatrix(graph.getAdjacencyMatrix());
    printFrameWall();
  }

  public void breadthFirstSearch() {
    System.out.println("-BreadthFirstSearch-");
    getGraphPath();
    var vertex = getVertexInput("Start vertex: ");
    var res = graphAlgorithms.breadthFirstSearch(graph, vertex);

    printFrameWall();
    System.out.println("Breadth-First search result:");
    System.out.println(Arrays.toString(res));
    printFrameWall();
  }

  public void depthFirstSearch() {
    System.out.println("-DepthFirstSearch-");
    getGraphPath();
    var vertex = getVertexInput("Start vertex: ");
    var res = graphAlgorithms.depthFirstSearch(graph, vertex);

    printFrameWall();
    System.out.println("Depth-First search result:");
    System.out.println(Arrays.toString(res));
    printFrameWall();
  }

  public void getShortestPathBetweenVertices() {
    System.out.println("-ShortestPathBetweenVertices-");
    getGraphPath();
    var vertex1 = getVertexInput("Vertex1: ");
    var vertex2 = getVertexInput("Vertex2: ");
    var res = graphAlgorithms.getShortestPathBetweenVertices(graph, vertex1, vertex2);

    printFrameWall();
    System.out.println(
        "Shortest path between vertices " + vertex1 + " and " + vertex2 + ": " + res);
    printFrameWall();
  }

  public void getShortestPathsBetweenAllVertices() {
    System.out.println("-ShortestPathsBetweenAllVertices-");
    getGraphPath();
    var res = graphAlgorithms.getShortestPathsBetweenAllVertices(graph);

    printFrameWall();
    System.out.println("Shortest path between all vertices:");
    printMatrix(res);
    printFrameWall();
  }

  public void getLeastSpanningTree() {
    System.out.println("-LeastSpanningTree-");
    getGraphPath();
    var res = graphAlgorithms.getLeastSpanningTree(graph);

    printFrameWall();
    System.out.println("Least spanning tree result:");
    printMatrix(res);
    printFrameWall();
  }

  public void solveTravelingSalesmanProblem() {
    System.out.println("-SolveTravelingSalesmanProblem-");
    TsmResult res;
    while (true) {
      try {
        getGraphPath();
        res = graphAlgorithms.solveTravelingSalesmanProblem(graph);

        printFrameWall();
        System.out.println("Vertices:" + Arrays.toString(res.vertices));
        System.out.println("Distance:" + res.distance);
        printFrameWall();
        return;
      } catch (IllegalArgumentException ex) {
        System.out.println(ex.getMessage());
      }
    }
  }

  public int getIntInput(String prompt) {
    System.out.print(prompt);
    while (true) {
      try {
        var input = scanner.nextLine();
        return Integer.parseInt(input);
      } catch (NumberFormatException e) {
        System.out.println("Enter a number");
      }
    }
  }

  private void getGraphPath() {
    System.out.print("Enter path: ");
    while (true) {
      try {
        graph.loadGraphFromFile(scanner.nextLine());
        return;
      } catch (IllegalArgumentException ex) {
        System.out.println(ex.getMessage());
      }
    }
  }

  private int getVertexInput(String prompt) {
    if (graph.getVertexCount() == 0) {
      throw new RuntimeException("Graph is empty");
    }

    while (true) {
      var vertex = getIntInput(prompt);
      if (vertex < 0 || vertex >= graph.getVertexCount()) {
        System.out.println("Enter vertex number between 0 and " + (graph.getVertexCount() - 1));
      } else {
        return vertex;
      }
    }
  }

  private void printMatrix(int[][] matrix) {
    if (matrix == null || matrix.length == 0) {
      return;
    }

    int maxVal = 0;
    for (int[] row : matrix) {
      for (int val : row) {
        if (val > maxVal) {
          maxVal = val;
        }
      }
    }

    int cellWidth = String.valueOf(maxVal).length() + 1;

    System.out.print("   |");
    for (int j = 0; j < matrix[0].length; j++) {
      System.out.printf("%" + cellWidth + "d", j);
    }
    System.out.println();

    System.out.print("---+");
    for (int j = 0; j < matrix[0].length; j++) {
      for (int k = 0; k < cellWidth; k++) System.out.print("-");
    }
    System.out.println();

    for (int i = 0; i < matrix.length; i++) {
      System.out.printf("%2d |", i);

      for (int col : matrix[i]) {
        System.out.printf("%" + cellWidth + "d", col);
      }
      System.out.println();
    }
  }

  private void printFrameWall() {
    System.out.println("----------------------------");
  }
}
