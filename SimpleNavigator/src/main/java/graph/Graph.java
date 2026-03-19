package graph;

import java.io.*;

public class Graph {
  private int[][] adjacencyMatrix;
  private int vertexCount;

  public Graph() {}

  public Graph(int[][] adjacencyMatrix, int vertexCount) {
    this.adjacencyMatrix = adjacencyMatrix;
    this.vertexCount = vertexCount;
  }

  public void loadGraphFromFile(String filename) {
    try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
      String line = reader.readLine();
      if (line == null)
        throw new IllegalArgumentException("File is empty");

      // считываем кол-во вершин графа
      int size = Integer.parseInt(line.trim());
      if (size <= 0)
        throw new IllegalArgumentException("Invalid number of vertices");
      // создаем двумерный массив...
      adjacencyMatrix = new int[size][size];
      vertexCount = size;
      // ... и заполняем его
      for (int i = 0; i < size; i++) {
        line = reader.readLine();
        if (line == null)
          throw new IllegalArgumentException("File is too short");

        String[] tokens = line.trim().split("\\s+");
        if (tokens.length != size)
          throw new IllegalArgumentException("Incorrect row length");

        for (int j = 0; j < size; j++) {
          adjacencyMatrix[i][j] = Integer.parseInt(tokens[j]);
        }
      }

    } catch (NumberFormatException ex) {
      throw new IllegalArgumentException("Invalid number format in file");
    } catch (IOException ex) {
      throw new IllegalArgumentException("Cannot read file: " + filename + "\nPlease try again: ");
    }
  }

  public void exportGraphToDot(String filename) {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
      // тут выясняем направленный граф или нет
      boolean isDirectedGraph = false;
      for (int i = 0; i < vertexCount && !isDirectedGraph; i++) {
        for (int j = 0; j < vertexCount; j++) {
          // если матрица несимметрична относительно главной диагонали, то граф направленный
          // (ориентированный)
          if (adjacencyMatrix[i][j] != adjacencyMatrix[j][i]) {
            isDirectedGraph = true;
            break;
          }
        }
      }
      // выводим заголовок файла, в зависимости от того, направленный граф или нет
      writer.write(isDirectedGraph ? "digraph " + filename + "{\n" : "graph " + filename + "{\n");

      String connector = isDirectedGraph ? " -> " : " -- ";
      // заполняем схематично связи между вершинами
      for (int i = 0; i < vertexCount; i++) {
        for (int j = 0; j < vertexCount; j++) {
          int weight = adjacencyMatrix[i][j];
          if (weight != 0) {
            if (!isDirectedGraph && i >= j)
              continue;

            writer.write("\t" + (i + 1) + connector + (j + 1));

            if (weight != 1)
              writer.write(" [label=\"" + weight + "\"]");

            writer.write(";\n");
          }
        }
      }
      writer.write("}\n");

    } catch (IOException ex) {
      throw new RuntimeException("Failed to write DOT file: " + filename);
    }
  }

  public int[][] getAdjacencyMatrix() {
    return adjacencyMatrix != null ? adjacencyMatrix.clone() : null;
  }

  public int getVertexCount() {
    return vertexCount;
  }

  public int getWeight(int vertex1, int vertex2) {
    if (vertex1 < 0 || vertex1 >= vertexCount || vertex2 < 0 || vertex2 >= vertexCount) {
      throw new IndexOutOfBoundsException("Vertex index out of range");
    }

    return adjacencyMatrix[vertex1][vertex2];
  }
}
