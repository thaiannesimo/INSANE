package br.ufmg.dees.insane.parser.transcriptor.mesh;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;

/**
 * A class that represents the face for Gmsh importation.
 * @author Rafael Bayao
 * @since 23/11/2020
 */
public class MeshFaceTranscription extends Face implements MeshElementTranscription{
  
  /**
   * 
   */
  private static final long serialVersionUID = 1L;
  private String[] edges;
  private int idGmsh;
  private EntityBlock block;
  
  /**
   * The constructor of this class.
   * @param edges list of edges
   */
  public MeshFaceTranscription(String[] edges, int id, EntityBlock block) {
    super();
    this.setIdGmsh(Integer.valueOf(id));
    this.edges = edges.clone();
    this.setBlock(block);
    this.setId(Integer.toString(idGmsh));
  }

  public MeshFaceTranscription() {
    // TODO Auto-generated constructor stub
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
  
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    } else if (obj == null || getClass() != obj.getClass()) {
      return false;
    } else {
      return this.getIdGmsh().equals(((MeshElementTranscription) obj).getIdGmsh());
    }
  }
  
  @Override
  public int hashCode() {
    return this.getIdGmsh().hashCode() * 51;
  }

  @Override
  public EntityBlock getBlock() {
    return this.block;
  }

  @Override
  public void setBlock(EntityBlock block) {
    this.block = block;
    
  }

  @Override
  public Object getIdGmsh() {
    return this.idGmsh;
  }

  @Override
  public void setIdGmsh(Object idGmsh) {
    this.idGmsh = (int) idGmsh;
    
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

}





