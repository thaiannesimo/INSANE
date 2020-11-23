package br.ufmg.dees.insane.parser.transcriptor.mesh;



/**
 * A class that represents the node for Gmsh importation.
 * @author Rafael Bayao
 * @since 23/11/2020
 */
public class MeshNodeTranscription {
  
  private int id;
  
  private double x;
  private double y;
  private double z;
  
  /**
   * The constructor of this class.
   * @param id id
   * @param x x
   * @param y y
   * @param z z
   */
  public MeshNodeTranscription(int id, double x, double y, double z) {
    this.id = id;
    this.x = x;
    this.y = y;
    this.z = z;
  }
  
  /**
   * The constructor of this class.
   * @param id id
   */
  public MeshNodeTranscription(int id) {
    this.id = id;
  }
  
  /**
   * Return the id the int.
   * @return id the int
   */
  public int getId() {
    return id;
  }
  
  /**
   * Set the int the id.
   * @param id the int
   */
  public void setId(int id) {
    this.id = id;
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

  
}
