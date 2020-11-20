package br.ufmg.dees.insane.parser.transcriptor.mesh;

public class MeshFaceTranscription {
  private String[] edges;
  
  public MeshFaceTranscription(String[] edges) {
    this.edges = edges.clone();
  }

  public String[] getEdges() {
    return edges;
  }

  public void setEdges(String[] edges) {
    this.edges = edges;
  }
  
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
