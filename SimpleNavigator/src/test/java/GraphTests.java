import static org.junit.jupiter.api.Assertions.*;

import graph.Graph;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import util.TestFileName;

public class GraphTests {
  private Graph graph;
  private Path tempDotFile;

  @BeforeEach
  void setUp() throws IOException {
    graph = new Graph();
    tempDotFile = Files.createTempFile("graph_test", ".dot");
  }

  @AfterEach
  void tearDown() throws IOException {
    Files.deleteIfExists(tempDotFile);
  }

  @Test
  void loadGraphFromFile_undirected_success() {
    graph.loadGraphFromFile(TestFileName.GRAPH1_UNDIRECTED);

    assertEquals(4, graph.getVertexCount());
    int[][] m = graph.getAdjacencyMatrix();
    assertArrayEquals(new int[] {0, 1, 0, 1}, m[0]);
    assertArrayEquals(new int[] {1, 0, 1, 0}, m[1]);
    assertArrayEquals(new int[] {0, 1, 0, 1}, m[2]);
    assertArrayEquals(new int[] {1, 0, 1, 0}, m[3]);
  }

  @Test
  void loadGraphFromFile_directed_success() {
    graph.loadGraphFromFile(TestFileName.GRAPH2_DIRECTED);

    assertEquals(3, graph.getVertexCount());
    int[][] m = graph.getAdjacencyMatrix();
    assertArrayEquals(new int[] {0, 1, 0}, m[0]);
    assertArrayEquals(new int[] {0, 0, 1}, m[1]);
    assertArrayEquals(new int[] {1, 0, 0}, m[2]);
  }

  @Test
  void loadGraphFromFile_directedWithWeight_success() {
    graph.loadGraphFromFile(TestFileName.GRAPH3_WEIGHTED);

    assertEquals(3, graph.getVertexCount());
    int[][] m = graph.getAdjacencyMatrix();
    assertArrayEquals(new int[] {0, 5, 0}, m[0]);
    assertArrayEquals(new int[] {0, 0, 1}, m[1]);
    assertArrayEquals(new int[] {3, 0, 0}, m[2]);
  }

  @Test
  void loadGraphFromFile_emptyFile() {
    IllegalArgumentException ex = assertThrows(
        IllegalArgumentException.class, () -> graph.loadGraphFromFile(TestFileName.GRAPH4_EMPTY));

    assertEquals("File is empty", ex.getMessage());
  }

  @Test
  void loadGraphFromFile_invalidNumVertices() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
        () -> graph.loadGraphFromFile(TestFileName.GRAPH5_INV_NUM_VERTICES));

    assertEquals("Invalid number of vertices", ex.getMessage());
  }

  @Test
  void loadGraphFromFile_invalidNumberFormat() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
        () -> graph.loadGraphFromFile(TestFileName.GRAPH6_INV_NUM_FORMAT));

    assertEquals("Invalid number format in file", ex.getMessage());
  }

  @Test
  void loadGraphFromFile_incorrectRowLength() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
        () -> graph.loadGraphFromFile(TestFileName.GRAPH7_INCORRECT_ROW_LENGTH));

    assertEquals("Incorrect row length", ex.getMessage());
  }

  @Test
  void exportFileToDot_undirected_success() throws IOException {
    graph.loadGraphFromFile(TestFileName.GRAPH1_UNDIRECTED);
    graph.exportGraphToDot(tempDotFile.toString());

    String content = Files.readString(tempDotFile);

    assertTrue(content.contains("graph "));
    assertTrue(content.contains("1 -- 2;"));
    assertTrue(content.contains("1 -- 4;"));
    assertFalse(content.contains("->"));
    assertFalse(content.contains("[label="));
  }

  @Test
  void exportFileToDot_directed_success() throws IOException {
    graph.loadGraphFromFile(TestFileName.GRAPH2_DIRECTED);
    graph.exportGraphToDot(tempDotFile.toString());

    String content = Files.readString(tempDotFile);

    assertTrue(content.contains("digraph "));
    assertTrue(content.contains("1 -> 2;"));
    assertTrue(content.contains("2 -> 3;"));
    assertTrue(content.contains("3 -> 1;"));
    assertFalse(content.contains("--"));
    assertFalse(content.contains("[label="));
  }

  @Test
  void exportFileToDot_directedWithWeight_success() throws IOException {
    graph.loadGraphFromFile(TestFileName.GRAPH3_WEIGHTED);
    graph.exportGraphToDot(tempDotFile.toString());

    String content = Files.readString(tempDotFile);

    assertTrue(content.contains("1 -> 2 [label=\"5\"];"));
    assertTrue(content.contains("2 -> 3;"));
    assertTrue(content.contains("3 -> 1 [label=\"3\"];"));
  }

  @Test
  void loadGraphFromFile_fileNotFound_throwsIllegalArgumentException() {
    String nonExistentFile = "src/test/resources/non_existent_file_xyz.txt";

    IllegalArgumentException ex = assertThrows(
        IllegalArgumentException.class, () -> graph.loadGraphFromFile(nonExistentFile));

    assertTrue(ex.getMessage().startsWith("Cannot read file:"));
    assertTrue(ex.getMessage().contains(nonExistentFile));
  }

  @Test
  void exportGraphToDot_invalidPath_throwsRuntimeException() {
    String invalidPath = "src/test/resources/non_existent_dir/output.dot";

    graph.loadGraphFromFile(TestFileName.GRAPH1_UNDIRECTED);

    RuntimeException ex =
        assertThrows(RuntimeException.class, () -> graph.exportGraphToDot(invalidPath));

    assertTrue(ex.getMessage().startsWith("Failed to write DOT file:"));
    assertTrue(ex.getMessage().contains(invalidPath));
  }

  @ParameterizedTest
  @CsvSource({"-1, 0", "0, -1", "4, 0", "0, 4", "100, 1", "1, 100"})
  void getWeight_invalidIndices_throwsException(int v1, int v2) {
    graph.loadGraphFromFile(TestFileName.GRAPH1_UNDIRECTED);
    assertThrows(IndexOutOfBoundsException.class, () -> graph.getWeight(v1, v2));
  }

  @Test
  void getWeight_validIndices_returnsCorrectWeight() {
    graph.loadGraphFromFile(TestFileName.GRAPH1_UNDIRECTED);
    assertEquals(1, graph.getWeight(0, 1));
    assertEquals(0, graph.getWeight(0, 2));
  }

  @Test
  void getAdjacencyMatrix_beforeLoad_returnsNull() {
    int[][] matrix = graph.getAdjacencyMatrix();

    assertNull(matrix);
  }

  @Test
  void loadGraphFromFile_fileTooShort_throwsException() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
        () -> graph.loadGraphFromFile(TestFileName.GRAPH10_INV_NUM_VERTICES_TOO_MUCH));
    assertEquals("File is too short", ex.getMessage());
  }
}
