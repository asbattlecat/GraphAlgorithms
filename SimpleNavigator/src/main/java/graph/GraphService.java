package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GraphService {
  private final Graph graph;

  public GraphService(Graph graph) {
    this.graph = graph;
  }

  public List<Integer> getNeighbours(int vertex) throws ArrayIndexOutOfBoundsException {
    if (vertex >= graph.getVertexCount() || vertex < 0) {
      throw new ArrayIndexOutOfBoundsException("There is no such vertex!");
    }

    List<Integer> neighbours = new ArrayList<>();
    int[][] adjacencyMatrix = graph.getAdjacencyMatrix();

    for (int i = 0; i < graph.getVertexCount(); i++) {
      if (adjacencyMatrix[vertex][i] != 0)
        neighbours.add(i);
    }

    return neighbours;
  }

  public List<Integer> getNeighboursReversed(int vertex) throws ArrayIndexOutOfBoundsException {
    List<Integer> neighbours = getNeighbours(vertex);

    List<Integer> reversed = new ArrayList<>(neighbours);
    Collections.reverse(reversed);

    return reversed;
  }

  public int getWeight(int firstVertex, int secondVertex) throws ArrayIndexOutOfBoundsException {
    if (firstVertex < 0 || secondVertex < 0 || firstVertex >= graph.getVertexCount()
        || secondVertex >= graph.getVertexCount()) {
      throw new ArrayIndexOutOfBoundsException("There is no such vertex!");
    }

    int[][] matrix = graph.getAdjacencyMatrix();
    return matrix[firstVertex][secondVertex];
  }
}
