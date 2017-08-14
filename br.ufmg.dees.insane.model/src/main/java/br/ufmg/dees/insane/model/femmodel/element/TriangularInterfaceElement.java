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
  private Node n1, n2, n3;

  /**
   * Return the Internal Variables in a provided point.
   * 
   * @param a The array containing the tree natural coordinates of the point.
   * @return iv The IVector containing the internal variables in a provided
   *         point
   */
  public IVector getPointInternalVariables(double[] a) {
    
    //Estratégia para ordenar os nós de acordo com as distâncias entre eles.//  
    
    double dist1 = this.getNode(1).distance(this.getNode(2));
    double dist2 = this.getNode(2).distance(this.getNode(3));
    double dist3 = this.getNode(1).distance(this.getNode(3));
    
    double i = 0;
    double j = 0;
    double k = 0;
    
    n1 = new Node();
    n2 = new Node();
    n3 = new Node();

    if (dist1 < dist2) {
      if (dist2 < dist3) {
        i = dist1;
        j = dist2;
        k = dist3;
        n1 = this.getNode(2);
        n2 = this.getNode(1);
        n3 = this.getNode(3);
      } else if (dist3 < dist1) {
        i = dist3;
        j = dist1;
        k = dist2;
        n1 = this.getNode(1);
        n2 = this.getNode(3);
        n3 = this.getNode(2);
      } else
        i = dist1;
      j = dist3;
      k = dist2;
      n1 = this.getNode(1);
      n2 = this.getNode(2);
      n3 = this.getNode(3);
    } else if (dist2 < dist1) {
      if (dist1 < dist3) {
        i = dist2;
        j = dist1;
        k = dist3;
        n1 = this.getNode(2);
        n2 = this.getNode(3);
        n3 = this.getNode(1);
      } else if (dist3 < dist2) {
        i = dist3;
        j = dist2;
        k = dist1;
        n1 = this.getNode(3);
        n2 = this.getNode(1);
        n3 = this.getNode(2);
      } else
        i = dist2;
      j = dist3;
      k = dist1;
      n1 = this.getNode(3);
      n2 = this.getNode(2);
      n3 = this.getNode(1);
    }
      
      //Obtenção das variáveis de deslocamento locais da projeção do ponto 1 a partir dos valores de deslocamento locais dos outros nós do elemento de interface.//
      
      
      IVector d = this.getStateVariables(n1, n2, n3);
      IVector u = new IVector (6);
    
      double cosTeta = (this.getCartesianNodalCoordsVector().getElement(4)-this.getCartesianNodalCoordsVector().getElement(2))/k;
      double senTeta = (this.getCartesianNodalCoordsVector().getElement(5) - this.getCartesianNodalCoordsVector().getElement(3))/k;
    
      IMatrix trans = new IMatrix (6,6);
 
      trans.setElement(0, 0, cosTeta);
      trans.setElement(0, 1, senTeta);
      trans.setElement(1, 0, -senTeta);
      trans.setElement(1, 1, cosTeta);
      trans.setElement(2, 2, cosTeta);
      trans.setElement(2, 3, senTeta);
      trans.setElement(3, 2, -senTeta);
      trans.setElement(3, 3, cosTeta);
      trans.setElement(4, 4, cosTeta);
      trans.setElement(4, 5, senTeta);
      trans.setElement(5, 4, -senTeta);
      trans.setElement(5, 5, cosTeta);
      
      u = trans.mul(d);
      
      IMatrix t = new IMatrix (2,2);
      t.setElement(0, 0, cosTeta);
      t.setElement(0, 1, senTeta);
      t.setElement(1, 0, -senTeta);
      t.setElement(1, 1, cosTeta);
      
      IVector aux = new IVector (2);
      aux.setElement(0, n1.getX()-n2.getX());
      aux.setElement(1, n1.getY()-n2.getY());
      aux = t.mul(aux);
      
      double h = aux.getElement(1);
      double b = aux.getElement(0);
      
      this.setElementValues(TriangularInterfaceElement.HEIGHT, h );
      this.setElementValues(TriangularInterfaceElement.BASE, k);
    
    
      IVector e_tilde = new IVector(3);
      IVector e_hat = new IVector(3);
    
      e_tilde.setElement(0, 0);
      e_tilde.setElement(1, (u.getElement(5)-u.getElement(3))*(1/k));
      e_tilde.setElement(2, (u.getElement(4)-u.getElement(2))*(1/(2*k)));
    
      e_hat.setElement(0, (u.getElement(0)-((u.getElement(4)-u.getElement(2)/k)*b))*(1/h));
      e_hat.setElement(1, 0);
      e_hat.setElement(2, (u.getElement(1)-((u.getElement(5)-u.getElement(3)/k)*b))*(1/(2*h)));
    
      IVector e = e_tilde.add2(e_hat);
    
    return e;
    
  }
 //Retorna o vetor de deslocamentos na ordem dos nós passados de parâmetro. 
  private IVector getStateVariables(Node n1, Node n2, Node n3){
    IVector v = new IVector (6);
    v.setElement(0, n1.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0));
    v.setElement(1, n1.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1));
    v.setElement(2, n2.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0));
    v.setElement(3, n2.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1));
    v.setElement(4, n3.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0));
    v.setElement(5, n3.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1));
    return v;
  }
}