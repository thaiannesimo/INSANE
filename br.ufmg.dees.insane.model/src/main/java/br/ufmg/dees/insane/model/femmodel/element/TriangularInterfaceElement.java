package br.ufmg.dees.insane.model.femmodel.element;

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
    double h = 0;
    double b = 0;
      if(dist1 < dist2){
        if(dist2 < dist3){
          h = dist1;
          b = dist2;
        }else if(dist3 < dist1){
          h = dist3;
          b = dist1;
        }else
          h = dist1;
          b = dist3;
        }else if(dist2 < dist1){
        if(dist1 < dist3){
          h = dist2;
          b = dist1;
        }else if(dist3 < dist2){
          h = dist3;
          b = dist2;
        }else
          h = dist2;
          b = dist3;
      }
      
      this.setElementValues(TriangularInterfaceElement.HEIGHT, h);
      this.setElementValues(TriangularInterfaceElement.BASE, b);
    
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
    e_tilde.setElement(1, (u3.getElement(1)-u2.getElement(1))*(1/b));
    e_tilde.setElement(2, (u3.getElement(0)-u2.getElement(0))*(1/(2*b)));
    
    e_hat.setElement(1, 0);
    e_hat.setElement(0, (u1.getElement(0)-u2.getElement(0))*(1/h));
    e_hat.setElement(2, (u1.getElement(1)-u2.getElement(0))*(1/(2*h)));
    
    IVector e = e_tilde.add2(e_hat);
    
    return e;
    
  }
}