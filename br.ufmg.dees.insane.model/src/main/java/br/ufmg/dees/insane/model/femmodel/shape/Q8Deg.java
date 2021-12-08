package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;

public class Q8Deg extends NcsQuadrilateral implements Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];
    double c = 0;

    IVector n = new IVector(16);

    double n0 = ((-0.25) * (a - 1) * (b - 1) * (1 + a + b));
    double n1 = ((0.5) * (1 - (a * a)) * (1 - b));
    double n2 = ((0.25) * (1 + a) * (1 - b) * (a - b - 1));
    double n3 = ((0.5) * (1 + a) * (1 - (b * b)));
    double n4 = ((-0.25) * (-1 - a) * (-1 - b) * (1 - a - b));
    double n5 = ((0.5) * (1 - (a * a)) * (1 + b));
    double n6 = ((-0.25) * (a - 1) * (-1 - b) * (1 + a - b));
    double n7 = ((0.5) * (1 - a) * (1 - (b * b)));

    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);
    n.setElement(4, n4);
    n.setElement(5, n5);
    n.setElement(6, n6);
    n.setElement(7, n7);
    n.setElement(8, n0 * c / 2.0);
    n.setElement(9, n1 * c / 2.0);
    n.setElement(10, n2 * c / 2.0);
    n.setElement(11, n3 * c / 2.0);
    n.setElement(12, n4 * c / 2.0);
    n.setElement(13, n5 * c / 2.0);
    n.setElement(14, n6 * c / 2.0);
    n.setElement(15, n7 * c / 2.0);

    return (n);
  }

  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];
    double c = 0;

    IMatrix dl = new IMatrix(3, 16);

    // derivadas em relacao a xi (a = xi e b = eta)
    double dl0 = (0.25) * (1 - b) * ((2 * a) + b);
    double dl1 = (-1) * (1 - b) * (a);
    double dl2 = (0.25) * (1 - b) * ((2 * a) - b);
    double dl3 = (0.5) * (1 - (b * b));
    double dl4 = (0.25) * (1 + b) * ((2 * a) + b);
    double dl5 = (-1) * (1 + b) * (a);
    double dl6 = (0.25) * (1 + b) * ((2 * a) - b);
    double dl7 = (-0.5) * (1 - (b * b));
    double dl8 = (0.25) * (1 - b) * ((2 * a) + b) * c / 2.0;
    double dl9 = (-1) * (1 - b) * (a) * c / 2.0;
    double dl10 = (0.25) * (1 - b) * ((2 * a) - b) * c / 2.0;
    double dl11 = (0.5) * (1 - (b * b)) * c / 2.0;
    double dl12 = (0.25) * (1 + b) * ((2 * a) + b) * c / 2.0;
    double dl13 = (-1) * (1 + b) * (a) * c / 2.0;
    double dl14 = (0.25) * (1 + b) * ((2 * a) - b) * c / 2.0;
    double dl15 = (-0.5) * (1 - (b * b)) * c / 2.0;
    
    // derivadas em relacao a eta (a = xi e b = eta)
    double dl16 = (0.25) * (1 - a) * (a + (2 * b));
    double dl17 = (-0.5) * (1 - (a * a));
    double dl18 = (-0.25) * (1 + a) * (a - (2 * b));
    double dl19 = (-1) * (1 + a) * (b);
    double dl20 = (0.25) * (1 + a) * (a + (2 * b));
    double dl21 = (0.5) * (1 - (a * a));
    double dl22 = (-0.25) * (1 - a) * (a - (2 * b));
    double dl23 = (-1) * (1 - a) * (b);
    double dl24 = (0.25) * (1 - a) * (a + (2 * b)) * c / 2.0;
    double dl25 = (-0.5) * (1 - (a * a)) * c / 2.0;
    double dl26 = (-0.25) * (1 + a) * (a - (2 * b)) * c / 2.0;
    double dl27 = (-1) * (1 + a) * (b) * c / 2.0;
    double dl28 = (0.25) * (1 + a) * (a + (2 * b)) * c / 2.0;
    double dl29 = (0.5) * (1 - (a * a)) * c / 2.0;
    double dl30 = (-0.25) * (1 - a) * (a - (2 * b)) * c / 2.0;
    double dl31 = (-1) * (1 - a) * (b) * c / 2.0;
   
    // derivadas em relacao a zeta (a = xi e b = eta)
    double dl32 = ((-0.25) * (a - 1) * (b - 1) * (1 + a + b)) / 2.0;
    double dl33 = ((0.5) * (1 - (a * a)) * (1 - b)) / 2.0;
    double dl34 = ((0.25) * (1 + a) * (1 - b) * (a - b - 1)) / 2.0;
    double dl35 = ((0.5) * (1 + a) * (1 - (b * b))) / 2.0;
    double dl36 = ((-0.25) * (-1 - a) * (-1 - b) * (1 - a - b)) / 2.0;
    double dl37 = ((0.5) * (1 - (a * a)) * (1 + b)) / 2.0;
    double dl38 = ((-0.25) * (a - 1) * (-1 - b) * (1 + a - b)) / 2.0;
    double dl39 = ((0.5) * (1 - a) * (1 - (b * b))) / 2.0;

    // derivadas em relacao a xi na linha 0 da IMatrix
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);
    dl.setElement(0, 2, dl2);
    dl.setElement(0, 3, dl3);
    dl.setElement(0, 4, dl4);
    dl.setElement(0, 5, dl5);
    dl.setElement(0, 6, dl6);
    dl.setElement(0, 7, dl7);
    dl.setElement(0, 8, dl8);
    dl.setElement(0, 9, dl9);
    dl.setElement(0, 10, dl10);
    dl.setElement(0, 11, dl11);
    dl.setElement(0, 12, dl12);
    dl.setElement(0, 13, dl13);
    dl.setElement(0, 14, dl14);
    dl.setElement(0, 15, dl15);
    
    // derivadas em relacao a eta na linha 1 da IMatrix
    dl.setElement(1, 0, dl16);
    dl.setElement(1, 1, dl17);
    dl.setElement(1, 2, dl18);
    dl.setElement(1, 3, dl19);
    dl.setElement(1, 4, dl20);
    dl.setElement(1, 5, dl21);
    dl.setElement(1, 6, dl22);
    dl.setElement(1, 7, dl23);
    dl.setElement(1, 8, dl24);
    dl.setElement(1, 9, dl25);
    dl.setElement(1, 10, dl26);
    dl.setElement(1, 11, dl27);
    dl.setElement(1, 12, dl28);
    dl.setElement(1, 13, dl29);
    dl.setElement(1, 14, dl30);
    dl.setElement(1, 15, dl31);
    
    // derivadas em relacao a zeta na linha 2 da IMatrix
    dl.setElement(2, 8, dl32);
    dl.setElement(2, 9, dl33);
    dl.setElement(2, 10, dl34);
    dl.setElement(2, 11, dl35);
    dl.setElement(2, 12, dl36);
    dl.setElement(2, 13, dl37);
    dl.setElement(2, 14, dl38);
    dl.setElement(2, 15, dl39);

    return (dl);
  }

  @Override
  public IMatrix getNaturalNodalCoords() {
    IMatrix natCoords = new IMatrix(3, 8);

    // coordenadas naturais de xi
    natCoords.setElement(0, 0, -1);
    natCoords.setElement(0, 1, 0);
    natCoords.setElement(0, 2, 1);
    natCoords.setElement(0, 3, 1);
    natCoords.setElement(0, 4, 1);
    natCoords.setElement(0, 5, 0);
    natCoords.setElement(0, 6, -1);
    natCoords.setElement(0, 7, -1);

    // coodenadas naturais de eta
    natCoords.setElement(1, 0, -1);
    natCoords.setElement(1, 1, -1);
    natCoords.setElement(1, 2, -1);
    natCoords.setElement(1, 3, 0);
    natCoords.setElement(1, 4, 1);
    natCoords.setElement(1, 5, 1);
    natCoords.setElement(1, 6, 1);
    natCoords.setElement(1, 7, 0);
    
    // coodenadas naturais de zeta
    natCoords.setElement(2, 0, 0);
    natCoords.setElement(2, 1, 0);
    natCoords.setElement(2, 2, 0);
    natCoords.setElement(2, 3, 0);
    natCoords.setElement(2, 4, 0);
    natCoords.setElement(2, 5, 0);
    natCoords.setElement(2, 6, 0);
    natCoords.setElement(2, 7, 0);

    return natCoords;
  }

  @Override
  public String getType() {
    return "Q8Deg";
  }

  @Override
  public NaturalCoordsShape getLineShape() {
    return new L3();
  }

  @Override
  public NaturalCoordsShape getAreaShape() {
    return new Q8();
  }

  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new Q8();
  }

  @Override
  public int getIntegrationOrder() {
    return 3;
  }

  @Override
  public int[] getDerivedIntegrationOrder() {
    int[] a = { 3, 3, 3 };
    return a;
  }

  @Override
  public int getNumberOfNodes() {
    return 8;
  }

  @Override
  public int getNumberOfNaturalCoords() {
    return 3;
  }

}
