package br.ufmg.dees.insane.parser.transcriptor.mesh;

public class MeshEdgeTranscription {
  
  private String id;
  private int node1;
  private int node2;
  
  public MeshEdgeTranscription(String id, int node1, int node2) {
    super();
    this.node1 = node1;
    this.node2 = node2;
    this.id = node1 + "-" + node2;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public int getNode1() {
    return node1;
  }

  public void setNode1(int node1) {
    this.node1 = node1;
  }

  public int getNode2() {
    return node2;
  }

  public void setNode2(int node2) {
    this.node2 = node2;
  }
  
  
  

}
