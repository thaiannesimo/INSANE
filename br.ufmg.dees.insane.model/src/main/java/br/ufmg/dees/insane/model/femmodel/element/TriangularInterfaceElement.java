package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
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

public class TriangularInterfaceElement extends Triangular {

  private static final long serialVersionUID = 1L;

  /**
   * Return the Internal Variables in a provided Triangular Interface Element.
   * 
   * @return e The IVector containing the internal variables in a provided
   *         element.
   */
  public IVector getPointInternalVariables(Degeneration dg) {
    // Strategy to order the nodes of the given triangle, according to the larger side of the triangle, 
    // and the clockwise.
    double dist1 = ((ElementNode) this.getNode(0)).getNode().getPoint().distance(((ElementNode) this.getNode(1)).getNode().getPoint());
    double dist2 = ((ElementNode) this.getNode(1)).getNode().getPoint().distance(((ElementNode) this.getNode(2)).getNode().getPoint());
    double dist3 = ((ElementNode) this.getNode(0)).getNode().getPoint().distance(((ElementNode) this.getNode(2)).getNode().getPoint());

    Node n1 = new Node();
    Node n2 = new Node();
    Node n3 = new Node();
    double b = 0;

    if (dist1 >= dist2 && dist1 >= dist3) {
      n1 = ((ElementNode) this.getNode(2)).getNode();
      n2 = ((ElementNode) this.getNode(0)).getNode();
      n3 = ((ElementNode) this.getNode(1)).getNode();
      b = dist1;
    } else if (dist2 >= dist1 && dist2 >= dist3) {
      n1 = ((ElementNode) this.getNode(0)).getNode();
      n2 = ((ElementNode) this.getNode(1)).getNode();
      n3 = ((ElementNode) this.getNode(2)).getNode();
      b = dist2;
    } else if (dist3 >= dist1 && dist3 >= dist1) {
      n1 = ((ElementNode) this.getNode(1)).getNode();
      n2 = ((ElementNode) this.getNode(2)).getNode();
      n3 = ((ElementNode) this.getNode(0)).getNode();
      b = dist3;
    }
    
    //Obtaining the rotating characteristics of the triangle relative 
    //to the new local coordinate system s and n.
    double cosTeta = (n3.getX() - n2.getX()) / b;
    double senTeta = (n3.getY() - n2.getY()) / b;

    IMatrix trans = new IMatrix(6, 6);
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

    IVector d = this.getStateVariables(n1, n2, n3);
    IVector u = new IVector(6);
    u = trans.mul(d);

    double h = this.getH(n1, n2, n3, b);

    double us2 = u.getElement(2);
    double un2 = u.getElement(3);
    double us3 = u.getElement(4);
    double un3 = u.getElement(5);
    
    IVector epsilonTilde = new IVector(3);
    double ets = (us3 - us2) / b;
    double etn = 0.0;
    double etns = (un3 - un2) / b;
    epsilonTilde.setElement(0, ets);
    epsilonTilde.setElement(1, etn);
    epsilonTilde.setElement(2, etns);
   
    double a = n1.getPoint().distance(n2.getPoint());
    double b2 = Math.sqrt(Math.pow(a, 2.0) - Math.pow(h, 2.0));
    double alfa = b2 / b;

    double us1 = u.getElement(0);
    double un1 = u.getElement(1);
    double un1proj = (alfa * un3) + ((1.0 - alfa) * un2);
    double us1proj = (alfa * us3) + ((1.0 - alfa) * us2);

    IVector epsilonHat = new IVector(3);
    double ehs = 0.0;
    double ehn = (un1 - un1proj) / h;
    double ehns = (us1 - us1proj) / h;
    epsilonHat.setElement(0, ehs);
    epsilonHat.setElement(1, ehn);
    epsilonHat.setElement(2, ehns);
    
    IVector epsilonLocal = epsilonTilde.add2(epsilonHat);
    dg.getRepresentation().getConstitutiveVariables().put("LOCAL_STRAINS", epsilonLocal);

    //Tepsilon inversa
    IMatrix teinv = new IMatrix(3, 3);
    teinv.setElement(0, 0, Math.pow(cosTeta, 2.0));
    teinv.setElement(0, 1, Math.pow(senTeta, 2.0));
    teinv.setElement(0, 2,  -senTeta * cosTeta);
    teinv.setElement(1, 0, Math.pow(senTeta, 2.0));
    teinv.setElement(1, 1, Math.pow(cosTeta, 2.0));
    teinv.setElement(1, 2,  senTeta * cosTeta);
    teinv.setElement(2, 0, 2.0 * senTeta * cosTeta);
    teinv.setElement(2, 1, -2.0 * senTeta * cosTeta);
    teinv.setElement(2, 2, (Math.pow(cosTeta, 2.0) - Math.pow(senTeta, 2.0)));
    
    
     //Tepsilon used in constitutive model 
    IMatrix te = new IMatrix(3, 3);
    te.setElement(0, 0, Math.pow(cosTeta, 2.0));
    te.setElement(0, 1, Math.pow(senTeta, 2.0));
    te.setElement(0, 2,  senTeta * cosTeta);
    te.setElement(1, 0, Math.pow(senTeta, 2.0));
    te.setElement(1, 1, Math.pow(cosTeta, 2.0));
    te.setElement(1, 2,  -senTeta * cosTeta);
    te.setElement(2, 0, -2.0 * senTeta * cosTeta);
    te.setElement(2, 1, 2.0 * senTeta * cosTeta);
    te.setElement(2, 2, (Math.pow(cosTeta, 2.0) - Math.pow(senTeta, 2.0)));
    dg.getRepresentation().getConstitutiveVariables().put("ELEMENT_TRANSFORMATION_MATRIX", te);

    IVector epsilonGlobal = teinv.mul(epsilonLocal);
    
    return epsilonGlobal;
  }
  
  public IVector getPointInternalVariables(double[] g) {
    
    // Strategy to order the nodes of the given triangle, according to the larger side of the triangle, 
    // and the clockwise.
    double dist1 = ((ElementNode) this.getNode(0)).getNode().getPoint().distance(((ElementNode) this.getNode(1)).getNode().getPoint());
    double dist2 = ((ElementNode) this.getNode(1)).getNode().getPoint().distance(((ElementNode) this.getNode(2)).getNode().getPoint());
    double dist3 = ((ElementNode) this.getNode(0)).getNode().getPoint().distance(((ElementNode) this.getNode(2)).getNode().getPoint());

    Node n1 = new Node();
    Node n2 = new Node();
    Node n3 = new Node();
    double b = 0;

    if (dist1 >= dist2 && dist1 >= dist3) {
      n1 = ((ElementNode) this.getNode(2)).getNode();
      n2 = ((ElementNode) this.getNode(0)).getNode();
      n3 = ((ElementNode) this.getNode(1)).getNode();
      b = dist1;
    } else if (dist2 >= dist1 && dist2 >= dist3) {
      n1 = ((ElementNode) this.getNode(0)).getNode();
      n2 = ((ElementNode) this.getNode(1)).getNode();
      n3 = ((ElementNode) this.getNode(2)).getNode();
      b = dist2;
    } else if (dist3 >= dist1 && dist3 >= dist1) {
      n1 = ((ElementNode) this.getNode(1)).getNode();
      n2 = ((ElementNode) this.getNode(2)).getNode();
      n3 = ((ElementNode) this.getNode(0)).getNode();
      b = dist3;
    }
    
    //Obtaining the rotating characteristics of the triangle relative 
    //to the new local coordinate system s and n.
    double cosTeta = (n3.getX() - n2.getX()) / b;
    double senTeta = (n3.getY() - n2.getY()) / b;

    IMatrix trans = new IMatrix(6, 6);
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

    IVector d = this.getStateVariables(n1, n2, n3);
    IVector u = new IVector(6);
    u = trans.mul(d);

    double h = this.getH(n1, n2, n3, b);

    double us2 = u.getElement(2);
    double un2 = u.getElement(3);
    double us3 = u.getElement(4);
    double un3 = u.getElement(5);
    
    IVector epsilonTilde = new IVector(3);
    double ets = (us3 - us2) / b;
    double etn = 0.0;
    double etns = (un3 - un2) / b;
    epsilonTilde.setElement(0, ets);
    epsilonTilde.setElement(1, etn);
    epsilonTilde.setElement(2, etns);
   
    double a = n1.getPoint().distance(n2.getPoint());
    double b2 = Math.sqrt(Math.pow(a, 2.0) - Math.pow(h, 2.0));
    double alfa = b2 / b;

    double us1 = u.getElement(0);
    double un1 = u.getElement(1);
    double un1proj = (alfa * un3) + ((1.0 - alfa) * un2);
    double us1proj = (alfa * us3) + ((1.0 - alfa) * us2);

    IVector epsilonHat = new IVector(3);
    double ehs = 0.0;
    double ehn = (un1 - un1proj) / h;
    double ehns = (us1 - us1proj) / h;
    epsilonHat.setElement(0, ehs);
    epsilonHat.setElement(1, ehn);
    epsilonHat.setElement(2, ehns);
    
    IVector epsilonLocal = epsilonTilde.add2(epsilonHat);

    //Tepsilon inversa
    IMatrix aux = new IMatrix(3, 3);
    aux.setElement(0, 0, Math.pow(cosTeta, 2.0));
    aux.setElement(0, 1, Math.pow(senTeta, 2.0));
    aux.setElement(0, 2,  -senTeta * cosTeta);
    aux.setElement(1, 0, Math.pow(senTeta, 2.0));
    aux.setElement(1, 1, Math.pow(cosTeta, 2.0));
    aux.setElement(1, 2,  senTeta * cosTeta);
    aux.setElement(2, 0, 2.0 * senTeta * cosTeta);
    aux.setElement(2, 1, -2.0 * senTeta * cosTeta);
    aux.setElement(2, 2, (Math.pow(cosTeta, 2.0) - Math.pow(senTeta, 2.0)));

    IVector epsilonGlobal = aux.mul(epsilonLocal);
    
    return epsilonGlobal;
  }

  /**
   * Method that order the nodes of the given triangle according to the interface element, 
   * and gives the displacements vector in that specific order.
   * @param n1 node N1, after re-ordering the nodes.
   * @param n2 node N2, after re-ordering the nodes.
   * @param n3 node N3, after re-ordering the nodes.
   * @return v the vector of displacements in the re-ordered.
   */

  private IVector getStateVariables(Node n1, Node n2, Node n3) {

    IVector v = new IVector(6);
    v.setElement(0, n1.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0));
    v.setElement(1, n1.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1));
    v.setElement(2, n2.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0));
    v.setElement(3, n2.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1));
    v.setElement(4, n3.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0));
    v.setElement(5, n3.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(1));
    return v;
  }

  /**
   * Method that calculates the triangle area, and returns its height.
   * @param n1 node N1, after re-ordering the nodes.
   * @param n2 node N2, after re-ordering the nodes.
   * @param n3 node N3, after re-ordering the nodes.
   * @param b base of the triangle.
   * @return h the height of the triangle.
   */
  private double getH(Node n1, Node n2, Node n3, double b) {

    IMatrix coord = new IMatrix(3, 3);

    coord.setElement(0, 0, n1.getX());
    coord.setElement(0, 1, n1.getY());
    coord.setElement(0, 2, 1.0);
    coord.setElement(1, 0, n2.getX());
    coord.setElement(1, 1, n2.getY());
    coord.setElement(1, 2, 1.0);
    coord.setElement(2, 0, n3.getX());
    coord.setElement(2, 1, n3.getY());
    coord.setElement(2, 2, 1.0);

    double area = 0.5 * coord.determinantLu();
    double h = (2.0 * area) / b;
    h = Math.abs(h);
    return h;
    
    
  }
}