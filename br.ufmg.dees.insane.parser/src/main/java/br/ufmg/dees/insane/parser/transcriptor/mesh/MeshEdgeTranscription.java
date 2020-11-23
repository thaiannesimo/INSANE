package br.ufmg.dees.insane.parser.transcriptor.mesh;

/**
 * A class that represents the edge for Gmsh importation.
 * @author Rafael Bayao
 * @since 23/11/2020
 */

public class MeshEdgeTranscription {

  private String id;
  private int node1;
  private int node2;

  /**
   * The constructor of this class.
   * Recommendation: node1 < node2
   * @param id id
   * @param node1 node 1
   * @param node2 node 2
   */
  public MeshEdgeTranscription(String id, int node1, int node2) {
    this.node1 = node1;
    this.node2 = node2;
    this.id = id;
  }
  
  /**
   * The constructor of this class.
   * Recommendation: node1 < node2
   * @param id id
   */
  
  public MeshEdgeTranscription(String id) {
    this(id, Integer.parseInt(id.split("-")[0]),Integer.parseInt(id.split("-")[1]));
  }
  
  /**
   * The constructor of this class.
   * @param node1 the int
   * @param node2 the int
   */
  
  public MeshEdgeTranscription(int node1, int node2) {
    // Nodes sorted in order to make a pattern for faces formation
    if (node2 >= node1) {
      this.node1 = node1;
      this.node2 = node2;
    } else {
      this.node1 = node2;
      this.node2 = node1;
    }
    this.id = this.node1 + "-" + this.node2;
  }

  /**
   * Return the id the String.
   * @return id
   */
  public String getId() {
    return id;
  }

  /**
   * Set the String to id.
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Return the node1 the int.
   * @return node1 the int
   */
  public int getNode1() {
    return node1;
  }

  /**
   * Set the int to node1.
   * @param node1 the node1 to set
   */
  public void setNode1(int node1) {
    this.node1 = node1;
  }
  
  /**
   * Return the node2 the int.
   * @return node2 the int
   */
  public int getNode2() {
    return node2;
  }
  
  /**
   * Set the int to node2.
   * @param node2 the int
   */

  public void setNode2(int node2) {
    this.node2 = node2;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    } else if (obj == null || getClass() != obj.getClass()) {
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




