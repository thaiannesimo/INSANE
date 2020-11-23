package br.ufmg.dees.insane.parser.transcriptor.mesh;

/**
 * A class that represents the face for Gmsh importation.
 * @author Rafael Bayao
 * @since 23/11/2020
 */
public class MeshFaceTranscription {
  private String[] edges;
  
  /**
   * The constructor of this class.
   * @param edges list of edges
   */
  public MeshFaceTranscription(String[] edges) {
    this.edges = edges.clone();
  }

  /**
   * Return the edges the String[].
   * @return edges the String[]
   */
  public String[] getEdges() {
    return edges;
  }
  
  /**
   * Set the edges the String[].
   * @param edges the String[]
   */
  public void setEdges(String[] edges) {
    this.edges = edges;
  }
  
  /**
   * Return the edges in string format "edge1 edge2 ...".
   * @return printEdges the string
   */
  public String printEdges() {
    String printEdges = "";
    boolean first = true;
    for (String oneEdge : edges) {
      if (!first) {
        printEdges = printEdges + " " + oneEdge;
      } else {
        printEdges = oneEdge;
        first = false;
      }
    }
    return printEdges;
  }
}




