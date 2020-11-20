package br.ufmg.dees.insane.parser.transcriptor.mesh;


public class MeshEdgeTranscription {

  private String id;
  private int node1;
  private int node2;

  public MeshEdgeTranscription(String id, int node1, int node2) {
    this.node1 = node1;
    this.node2 = node2;
    this.id = id;
  }

  public MeshEdgeTranscription(String id) {
    this(id, Integer.parseInt(id.split("-")[0]),Integer.parseInt(id.split("-")[1]));
  }

  public MeshEdgeTranscription(int node1, int node2) {
    if (node2 >= node1) {
      this.node1 = node1;
      this.node2 = node2;
    } else {
      this.node1 = node2;
      this.node2 = node1;
    }
    this.id = this.node1 + "-" + this.node2;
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

  public boolean checkId(int node1, int node2) {

    if (node1 > node2) {
      if (this.id.equals(node2 + "-" + node1)) {
        return true;
      } else {
        return false;
      }
    } else {
      if (this.id.equals(node1 + "-" + node2)) {
        return true;
      } else {
        return false;
      }
    }

  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    } else if (obj == null || getClass() != obj.getClass()){
      return false;
    } else {
      return this.getId().equals(((MeshEdgeTranscription) obj).getId());
    }
  }
  
  @Override
  public int hashCode() {
    return this.getId().hashCode() * 51;
  }
}