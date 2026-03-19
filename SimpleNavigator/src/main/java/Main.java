import algorithms.GraphAlgorithms;
import graph.Graph;
import java.util.Scanner;
import view.GraphMenu;
import view.GraphMenuHandler;

public class Main {
  public static void main(String[] args) {
    var scanner = new Scanner(System.in);
    var graph = new Graph();
    var graphAlgorithms = new GraphAlgorithms();
    var graphMenuHandler = new GraphMenuHandler(scanner, graph, graphAlgorithms);
    var graphMenu = new GraphMenu(graphMenuHandler);

    try {
      graphMenu.run();
    } catch (Exception ex) {
      System.err.println("Unexpected error: " + ex.getMessage());
    }
  }
}