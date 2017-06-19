package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a triangular parametric interface element.
 * 
 * @author Thais de Oliveira Azevedo, Samuel Silva Penna, Rodrigo Guerra Peixoto
 * @since May 2017
 * @version 01/05/2017, last modified May 2017
 */

public class TriangularInterfaceElement extends Triangular{
  
  /**
   * 
   */
  private static final long serialVersionUID = 1L;
  /** The HEIGHT of this Element. */
  private static final String HEIGHT = "HEIGHT";
  private static final String BASE = "BASE";


  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param a The array containing the tree natural coordinates of the point.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   */
  public IVector getPointInternalVariables(double[] a) {
    
    double dist1 = this.getNode(1).distance(this.getNode(2));
    double dist2 = this.getNode(2).distance(this.getNode(3));
    double dist3 = this.getNode(1).distance(this.getNode(3));
    double i = 0;
    double j = 0;
    double k = 0;
    Node n1 = null;
    Node n2 = null;
    Node n3 = null;
      if(dist1 < dist2){
        if(dist2 < dist3){
          i = dist1;
          j = dist2;
          k = dist3;
          n1 = this.getNode(2);
          n2 = this.getNode(1);
          n3 = this.getNode(3);
        }else if(dist3 < dist1){
          i = dist3;
          j = dist1;
          k = dist2;
          n1 = this.getNode(1);
          n2 = this.getNode(3);
          n3 = this.getNode(2);
        }else
          i = dist1;
          j = dist3;
          k = dist2;
          n1 = this.getNode(1);
          n2 = this.getNode(2);
          n3 = this.getNode(3);
        }else if(dist2 < dist1){
        if(dist1 < dist3){
          i = dist2;
          j = dist1;
          k = dist3;
          n1 = this.getNode(2);
          n2 = this.getNode(3);
          n3 = this.getNode(1);
        }else if(dist3 < dist2){
          i = dist3;
          j = dist2;
          k = dist1;
          n1 = this.getNode(3);
          n2 = this.getNode(1);
          n3 = this.getNode(2);
        }else
          i = dist2;
          j = dist3;
          k = dist1;
          n1 = this.getNode(3);
          n2 = this.getNode(2);
          n3 = this.getNode(1);
      }
      
      Node n1_proj = null;
      Node n2_l = null;
      Node n1_l = null;
      Node n3_l = null;
      n2_l.setX(n2.getX() - n2.getX());
      n2_l.setY(n2.getY() - n2.getY());
      n2_l.setZ(n2.getZ() - n2.getZ());
      n1_l.setX(n1.getX() - n2.getX());
      n1_l.setY(n1.getY() - n2.getY());
      n1_l.setZ(n1.getZ() - n2.getZ());
      n3_l.setX(n3.getX() - n2.getX());
      n3_l.setY(n3.getY() - n2.getY());
      n3_l.setZ(n3.getZ() - n2.getZ());
      double cosTeta = (n3.getX()-n2.getX())/(k);
      double senTeta = (n3.getY()-n2.getY())/(k);
      n1_proj.setX(n1_l.getX());
      n1_proj.setY(n2_l.getY());
      n1_proj.setZ(n1_l.getZ());
      //falta calcular a rotação do ponto n1_proj
      this.setElementValues(TriangularInterfaceElement.HEIGHT, n1_l.distance(n1_proj));
      this.setElementValues(TriangularInterfaceElement.BASE, k);
    
    double cosTeta1 = (this.getCartesianNodalCoordsMatrix().getElement(1, 0) - this.getCartesianNodalCoordsMatrix().getElement(0, 0))/dist1;
    double cosTeta2 = (this.getCartesianNodalCoordsMatrix().getElement(1, 0) - this.getCartesianNodalCoordsMatrix().getElement(2, 0))/dist2;
    double cosTeta3 = (this.getCartesianNodalCoordsMatrix().getElement(2, 0) - this.getCartesianNodalCoordsMatrix().getElement(0, 0))/dist3;  
    double senTeta1 = (this.getCartesianNodalCoordsMatrix().getElement(1, 1) - this.getCartesianNodalCoordsMatrix().getElement(0, 1))/dist1;
    double senTeta2 = (this.getCartesianNodalCoordsMatrix().getElement(1, 1) - this.getCartesianNodalCoordsMatrix().getElement(2, 1))/dist2;
    double senTeta3 = (this.getCartesianNodalCoordsMatrix().getElement(2, 1) - this.getCartesianNodalCoordsMatrix().getElement(0, 1))/dist3;  
  
    IMatrix trans1 = new IMatrix (2,2);
    IMatrix trans2 = new IMatrix (2,2);
    IMatrix trans3 = new IMatrix (2,2);
    
    trans1.setElement(0, 0, cosTeta1);
    trans1.setElement(0, 1, senTeta1);
    trans1.setElement(1, 0, -senTeta1);
    trans1.setElement(1, 1, cosTeta1);
    trans2.setElement(0, 0, cosTeta2);
    trans2.setElement(0, 1, senTeta2);
    trans2.setElement(1, 0, -senTeta2);
    trans2.setElement(1, 1, cosTeta2);
    trans3.setElement(0, 0, cosTeta3);
    trans3.setElement(0, 1, senTeta3);
    trans3.setElement(1, 0, -senTeta3);
    trans3.setElement(1, 1, cosTeta3);
    
    IVector d = new IVector(this.getStateVariables());
    
    IVector d1 = new IVector(2);
    d1.setElement(0, d.getElement(0));
    d1.setElement(1, d.getElement(1));
    IVector u1 = trans1.mul(d1);
    IVector d2 = new IVector(2);
    d2.setElement(0, d.getElement(2));
    d2.setElement(1, d.getElement(3));
    IVector u2 = trans2.mul(d2);
    IVector d3 = new IVector(2);
    d3.setElement(0, d.getElement(4));
    d3.setElement(1, d.getElement(5));
    IVector u3 = trans3.mul(d3);
    
    IVector e_tilde = new IVector(3);
    IVector e_hat = new IVector(3);
    
    e_tilde.setElement(0, 0);
    e_tilde.setElement(1, (u3.getElement(1)-u2.getElement(1))*(1/k));
    e_tilde.setElement(2, (u3.getElement(0)-u2.getElement(0))*(1/(2*k)));
    
    e_hat.setElement(1, 0);
    e_hat.setElement(0, (u1.getElement(0)-u2.getElement(0))*(1/(n1_l.distance(n1_proj))));
    e_hat.setElement(2, (u1.getElement(1)-u2.getElement(0))*(1/(2*(n1_l.distance(n1_proj)))));
    
    IVector e = e_tilde.add2(e_hat);
    
    return e;
    
  }
}