package view;

public class GraphMenu {
  private GraphMenuHandler graphMenuHandler;

  public GraphMenu(GraphMenuHandler graphMenuHandler) {
    this.graphMenuHandler = graphMenuHandler;
  }

  public void run() {
    var running = true;

    while (running) {
      printMenu();
      var choice = graphMenuHandler.getIntInput("Select menu item: ");

      switch (choice) {
        case 1: // Загрузка исходного графа из файла.
          graphMenuHandler.loadGraphFromFile();
          break;
        case 2: // Обход графа в ширину с выводом результата обхода в консоль.
          graphMenuHandler.breadthFirstSearch();
          break;
        case 3: // Обход графа в глубину с выводом результата обхода в консоль.
          graphMenuHandler.depthFirstSearch();
          break;
        case 4: // Поиск кратчайшего пути между произвольными двумя вершинами с выводом результата в
                // консоль.
          graphMenuHandler.getShortestPathBetweenVertices();
          break;
        case 5: // Поиск кратчайших путей между всеми парами вершин в графе с выводом результирующей
                // матрицы в консоль.
          graphMenuHandler.getShortestPathsBetweenAllVertices();
          break;
        case 6: // Поиск минимального остовного дерева в графе с выводом результирующей матрицы
                // смежности в консоль.
          graphMenuHandler.getLeastSpanningTree();
          break;
        case 7: // Решение задачи коммивояжера с выводом результирующего маршрута и его длины в
                // консоль.
          graphMenuHandler.solveTravelingSalesmanProblem();
          break;
        case 8:
          running = false;
          break;
        default:
          System.out.println("Invalid choice");
      }
    }
  }

  private void printMenu() {
    System.out.println("\n--- Graph Management Menu ---");
    System.out.println("1. Load Graph From File");
    System.out.println("2. Breadth-First Search");
    System.out.println("3. Depth-First Search");
    System.out.println("4. Get Shortest Path Between Vertices");
    System.out.println("5. Get Shortest Path Between All Vertices");
    System.out.println("6. Least Spanning Tree");
    System.out.println("7. Solve Traveling Salesman Problem");
    System.out.println("8. Exit");
  }
}
