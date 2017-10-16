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
  /** The HEIGHT of this Element. */
  private static final String HEIGHT = "HEIGHT";
  private static final String BASE = "BASE";

  /**
   * Return the Internal Variables in a provided Triangular Interface Element.
   * 
   * @return e The IVector containing the internal variables in a provided
   *         element.
   */
  public IVector getPointInternalVariables(Degeneration dg) {

    // Estratégia para ordenar os nós de acordo com as distâncias entre eles./
    double dist1 = ((ElementNode) this.getNode(0)).getNode().getPoint()
        .distance(((ElementNode) this.getNode(1)).getNode().getPoint());
    double dist2 = ((ElementNode) this.getNode(1)).getNode().getPoint()
        .distance(((ElementNode) this.getNode(2)).getNode().getPoint());
    double dist3 = ((ElementNode) this.getNode(0)).getNode().getPoint()
        .distance(((ElementNode) this.getNode(2)).getNode().getPoint());

    Node n1 = new Node();
    Node n2 = new Node();
    Node n3 = new Node();
    double k = 0;

    if (dist1 < dist2) {
      if (dist2 < dist3) {
        n1 = ((ElementNode) this.getNode(1)).getNode();
        n2 = ((ElementNode) this.getNode(0)).getNode();
        n3 = ((ElementNode) this.getNode(2)).getNode();
        k = dist3;
      } else if (dist3 < dist1) {
        n1 = ((ElementNode) this.getNode(0)).getNode();
        n2 = ((ElementNode) this.getNode(2)).getNode();
        n3 = ((ElementNode) this.getNode(1)).getNode();
        k = dist2;
      } else if (dist3 > dist1) {
        n1 = ((ElementNode) this.getNode(0)).getNode();
        n2 = ((ElementNode) this.getNode(1)).getNode();
        n3 = ((ElementNode) this.getNode(2)).getNode();
        k = dist2;
      }
    } else if (dist2 < dist1) {
      if (dist1 < dist3) {
        n1 = ((ElementNode) this.getNode(1)).getNode();
        n2 = ((ElementNode) this.getNode(2)).getNode();
        n3 = ((ElementNode) this.getNode(0)).getNode();
        k = dist3;
      } else if (dist3 < dist2) {
        k = dist1;
        n1 = ((ElementNode) this.getNode(2)).getNode();
        n2 = ((ElementNode) this.getNode(0)).getNode();
        n3 = ((ElementNode) this.getNode(1)).getNode();
      } else if (dist3 > dist2) {
        n1 = ((ElementNode) this.getNode(2)).getNode();
        n2 = ((ElementNode) this.getNode(1)).getNode();
        n3 = ((ElementNode) this.getNode(0)).getNode();
        k = dist1;
      }
    }

    // Obtenção das variáveis de deslocamento locais da projeção do ponto 1 a
    // partir dos valores de deslocamento locais dos outros nós do elemento de
    // interface.

    double cosTeta = (n3.getX() - n2.getX()) / k;
    double senTeta = (n3.getY() - n2.getY()) / k;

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

    double h = this.getH(n1, n2, n3, k);

    this.setElementValues(TriangularInterfaceElement.HEIGHT, h);
    this.setElementValues(TriangularInterfaceElement.BASE, k);


    double us2 = u.getElement(2);
    double un2 = u.getElement(3);
    double us3 = u.getElement(4);
    double un3 = u.getElement(5);
    
    IVector epsilonTilde = new IVector(3);

    epsilonTilde.setElement(0, (us3 - us2) / k);
    epsilonTilde.setElement(1, 0);
    epsilonTilde.setElement(2, (un3 - un2) / (2 * k));

    double a = n1.getPoint().distance(n2.getPoint());
    
    double b2 = Math.sqrt(Math.pow(a, 2) - Math.pow(h, 2));
    double alfa = b2 / k;
    alfa = 0.0;
    
    
    double us1 = u.getElement(0);  
    double un1 = u.getElement(1);   
    double un1proj = (alfa * un3) + ((1 - alfa) * un2);
    double us1proj = (alfa * us3) + ((1 - alfa) * us2);
    
    IVector epsilonHat = new IVector(3);
    epsilonHat.setElement(0, 0);
    epsilonHat.setElement(1, (un1 - un1proj) /  h);
    epsilonHat.setElement(2, (us1 - us1proj) / (2 * h));

    IVector epsilonLocal = epsilonTilde.add2(epsilonHat);
    
    IMatrix aux = new IMatrix(3, 3);
    
    aux.setElement(0, 0, Math.pow(cosTeta, 2));
    aux.setElement(0, 1, Math.pow(senTeta, 2));
    aux.setElement(0, 2, 2 * senTeta * cosTeta);
    aux.setElement(1, 0, Math.pow(senTeta, 2));
    aux.setElement(1, 1, Math.pow(cosTeta, 2));
    aux.setElement(1, 2, -2 * senTeta * cosTeta);
    aux.setElement(2, 0, -senTeta * cosTeta);
    aux.setElement(2, 1, senTeta * cosTeta);
    aux.setElement(2, 2, (Math.pow(cosTeta, 2) - Math.pow(senTeta, 2)));
    
    IVector epsilonGlobal = aux.mul(epsilonLocal);

    return epsilonGlobal;
  }

  // Retorna o vetor de deslocamentos na ordem dos nós passados de parâmetro.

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

  // Cálculo da altura do triângulo.

  private double getH(Node n1, Node n2, Node n3, double b) {

    //  Cálculo da área do triângulo
    IMatrix coord = new IMatrix(3, 3);

    coord.setElement(0, 0, n1.getX());
    coord.setElement(0, 1, n1.getY());
    coord.setElement(0, 2, 1);
    coord.setElement(1, 0, n2.getX());
    coord.setElement(1, 1, n2.getY());
    coord.setElement(1, 2, 1);
    coord.setElement(2, 0, n3.getX());
    coord.setElement(2, 1, n3.getY());
    coord.setElement(2, 2, 1);

    double area = coord.determinantLu();
    double h = (area) / b;
    h = Math.abs(h);
    h = 0.0001;
    return h;
  }
}