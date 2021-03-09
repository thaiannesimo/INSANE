package br.ufmg.dees.insane.parser.transcriptor.mesh;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.HashMap;

/**
 * A class that represents the edge for Gmsh importation.
 * @author Rafael Bayao
 * @since 23/11/2020
 */

public class GmshEdgeTranscription extends Edge implements GmshElementTranscription{

  /**
   * 
   */
  private static final long serialVersionUID = 1L;
  private int node1;
  private int node2;
  private String idGmsh;
  private IPoint3d coord1;
  private IPoint3d coord2;


  private GmshEntityBlock block;
  private double length;

  /**
   * The constructor of this class.
   * Recommendation: node1 < node2
   * @param idGmsh idGmsh
   * @param node1 node 1
   * @param node2 node 2
   */
  public GmshEdgeTranscription(String idGmsh, int node1, int node2, GmshEntityBlock block) {
    super();
    this.node1 = node1;
    this.node2 = node2;
    this.setIdGmsh(idGmsh);
    this.setBlock(block);
    this.setId(idGmsh);
  }
  
  /**
   * The constructor of this class.
   * Recommendation: node1 < node2
   * @param idGmsh idGmsh
   */
  
  public GmshEdgeTranscription(String idGmsh, GmshEntityBlock block) {
    this(idGmsh, Integer.parseInt(idGmsh.split("-")[0]),Integer.parseInt(idGmsh.split("-")[1]), block);

  }
  
  /**
   * The constructor of this class.
   * @param node1 the int
   * @param node2 the int
   */
  
  public GmshEdgeTranscription(int node1, int node2, GmshEntityBlock block) {
    super();
    if (node2 >= node1) {
      this.node1 = node1;
      this.node2 = node2;
    } else {
      this.node1 = node2;
      this.node2 = node1;
    }
    this.setIdGmsh(this.node1 + "-" + this.node2);
    this.setBlock(block);
    this.setId(idGmsh);
  }

  public GmshEdgeTranscription() {
    // just for fitting some methods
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
      return this.getIdGmsh().equals(((GmshElementTranscription) obj).getIdGmsh());
    }
  }
  
  @Override
  public int hashCode() {
    return this.getIdGmsh().hashCode() * 51;
  }

  @Override
  public GmshEntityBlock getBlock() {
    return this.block;
  }

  @Override
  public void setBlock(GmshEntityBlock block) {
    this.block = block;
    
  }

  @Override
  public Object getIdGmsh() {
    return this.idGmsh;
  }

  @Override
  public void setIdGmsh(Object idGmsh) {
    this.idGmsh = (String) idGmsh;
    
  }

  @Override
  public int getDimBlock() {
    return this.block.getDimBlock();
  }

  @Override
  public void setDimBlock(int dimBlock) {
    this.block.setDimBlock(dimBlock);
  }

  @Override
  public int getDimTag() {
    return this.block.getDimTag();
  }

  @Override
  public void setDimTag(int dimTag) {
    this.block.setDimTag(dimTag);
  }
  
  

  /**
   * @return the coord1
   */
  public IPoint3d getCoord1() {
    return coord1;
  }

  /**
   * @return the coord2
   */
  public IPoint3d getCoord2() {
    return coord2;
  }

  public void setCoords(IPoint3d coord1, IPoint3d coord2) {
    this.coord1 = coord1;
    this.coord2 = coord2;
    this.setLenght(coord1, coord2);
  }
  public void setLenght(IPoint3d coord1, IPoint3d coord2) {
    double dx = coord1.getX() - coord2.getX();
    double dy = coord1.getY() - coord2.getY();
    double dz = coord1.getZ() - coord2.getZ();
    this.length = Math.sqrt(dx * dx + dy * dy + dz * dz);
  }
  
 public void setLength(double length) {
    this.length = length;
  }
  
  @Override
  public double getLength() {
    return this.length;
  }
  
  public Edge toEdge(HashMap<String, Vertex> verticesMap) {
    Edge newEdge = new Edge(verticesMap.get(Integer.toString(node1)), verticesMap.get(Integer.toString(node2)));
    newEdge.setId(this.getId());
    newEdge.getLeftHalfEdge().setId("he" + this.getId() + "L");
    newEdge.getRightHalfEdge().setId("he" + this.getId() + "R");
    
    newEdge.setValues(this.getValues());
    
    return newEdge;
  }
}




