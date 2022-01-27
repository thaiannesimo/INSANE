package br.ufmg.dees.insane.parser.transcriptor.mesh;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;

/**
 * A class that represents the node for Gmsh importation.
 * @author Rafael Bayao
 * @since 23/11/2020
 */
public class GmshNodeTranscription extends Vertex implements GmshElementTranscription{
  
  /**
   * 
   */
  private static final long serialVersionUID = 1L;
  private double x;
  private double y;
  private double z;
  
  protected Object idGmsh;
  private GmshEntityBlock block;
  
  /**
   * The constructor of this class.
   * @param id id
   * @param x x
   * @param y y
   * @param z z
   */
  public GmshNodeTranscription(int id, double x, double y, double z) {
    super(Integer.toString(id), null);
    this.setIdGmsh(Integer.valueOf(id));
    this.x = x;
    this.y = y;
    this.z = z;
  }
  
  /**
   * The constructor of this class.
   * @param id id
   * @param blockDim blockDim
   * @param dimTag dimTag
   */
  public GmshNodeTranscription(int id, GmshEntityBlock block) {
    super(Integer.toString(id), null);
    this.setIdGmsh(Integer.valueOf(id));
    this.setBlock(block);
  }

  public GmshNodeTranscription() {
    // TODO Auto-generated constructor stub
  }

  /**
   * Return the x the double.
   * @return x the double
   */
  public double getX() {
    return x;
  }

  /**
   * Set the double the x.
   * @param x the double
   */
  public void setX(double x) {
    this.x = x;
  }

  /**
   * Return the y the double.
   * @return y the double
   */
  public double getY() {
    return y;
  }

  /**
   * Set the y the double.
   * @param y the double
   */
  public void setY(double y) {
    this.y = y;
  }

  /**
   * Return the z the double.
   * @return z the double
   */
  public double getZ() {
    return z;
  }

  /**
   * Set the z the double.
   * @param z the double
   */
  public void setZ(double z) {
    this.z = z;
  }
  
  public GmshEntityBlock getBlock() {
    return block;
  }

  /**
   * @param block the block to set
   */
  public void setBlock(GmshEntityBlock block) {
    this.block = block;
  }

  /**
   * @return the id
   */
  public Object getIdGmsh() {
    return idGmsh;
  }

  /**
   * @param id the id to set
   */
  public void setIdGmsh(Object id) {
    this.idGmsh = id;
  }

  /**
   * @return the dimBlock
   */
  public int getDimBlock() {
    return this.block.getDimBlock();
  }

  /**
   * @param dimBlock the dimBlock to set
   */
  public void setDimBlock(int dimBlock) {
    this.block.setDimBlock(dimBlock);
  }

  /**
   * @return the dimTag
   */
  public int getDimTag() {
    return this.block.getDimTag();
  }

  /**
   * @param dimTag the dimTag to set
   */
  public void setDimTag(int dimTag) {
    this.block.setDimTag(dimTag);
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

  public void updateVertexCoord() {
    this.setCoords(new double[] {this.x, this.y, this.z});
  }
  
  public Vertex toVertex() {
    Vertex newVertex = new Vertex(this.getId(),this.getCoords());
    newVertex.setKeys(this.getKeys());
    newVertex.setValues(this.getValues());
    newVertex.setCtrlVertex(this.isCtrlVertex());
    newVertex.setNotMovable(this.isNotMovable());
    newVertex.setFacesId(this.getFacesId());
    
    return newVertex;
  }
}

