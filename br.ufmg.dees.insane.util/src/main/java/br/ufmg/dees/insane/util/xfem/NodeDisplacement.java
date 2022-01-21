package br.ufmg.dees.insane.util.xfem;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * This class represents a FEM node displacement.
 * @author Roque Pitangueira & Kelson Wolff
 * @since August 2017
 *
 */
public class NodeDisplacement implements Serializable {
  
  private static final long serialVersionUID = 1L;
  
  private String label;

  private IPoint3d point = new IPoint3d();
  
  private ArrayList<NodeDof> nodeDofs = new ArrayList<NodeDof>();

  /**
   * The default constructor of this class.
   */
  public NodeDisplacement() {
    
  }

  /**
   * The constructor with parameters.
   * @param label The label of this NodeDisplacement
   * @param point The point coordinates of this NodeDisplacement
   * @param nodeDofs The list of DOF's (degrees of freedom) of this NodeDisplacement
   */
  public NodeDisplacement(String label, IPoint3d point, ArrayList<NodeDof> nodeDofs) {
    this.label = label;
    this.point = point;
    this.nodeDofs = nodeDofs;
  }

  /**
   * Returns the label of this NodeDisplacement.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label of this NodeDisplacement.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns the point coordinates of this NodeDisplacement.
   * @return the point
   */
  public IPoint3d getPoint() {
    return point;
  }

  /**
   * Sets the point coordinates of this NodeDisplacement.
   * @param point the point to set
   */
  public void setPoint(IPoint3d point) {
    this.point = point;
  }

  /**
   * Returns the ArrayList containing the NodeDofs of this NodeDisplacement.
   * @return the nodeDofs
   */
  public ArrayList<NodeDof> getNodeDofs() {
    return nodeDofs;
  }

  /**
   * Sets the ArrayList containing the NodeDofs of this NodeDisplacement.
   * @param nodeDofs the nodeDofs to set
   */
  public void setNodeDofs(ArrayList<NodeDof> nodeDofs) {
    this.nodeDofs = nodeDofs;
  }
  
  /**
   * Adds a NodeDof to this NodeDisplacement.
   * @param nodeDof A DOF (degree of freedom) to be added this NodeDisplacement
   */
  public void addNodeDof(NodeDof nodeDof) {
    this.nodeDofs.add(nodeDof);
  }
  
  /**
   * Returns the NodeDof at the provided position.
   * @param position The provided position
   * @return The NodeDof at the provided position
   */
  public NodeDof getNodeDof(int position) {
    return this.nodeDofs.get(position);
  }
  
  /**
   * Returns the number of DOFs of this NodeDisplacement.
   * @return The number of DOFs of this NodeDisplacement
   */
  public int getNumberOfDofs() {
    return this.nodeDofs.size();
  }
  

}
