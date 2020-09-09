package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

public class BH1 extends BH8 implements SubElementable, Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public String getType() {
    return "BH1";
  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {

    IVector n = new IVector(1);

    n.setElement(0, 1.0);

    return (n);

  }

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN, double[] lb) {

    return getShapeFunction(g, cN);

  }

  @Override
  public ArrayList<double[][]> getSubElementsNodesNaturalCoordinatesForConstElem() {

    ArrayList<double[][]> elmsNaturalCoords = new ArrayList<double[][]>();

    IMatrix natCoords = getNaturalNodalCoords();

//    double[] n1 = natCoords.getColumn(0).toDoubleArray();
//    double[] n2 = natCoords.getColumn(1).toDoubleArray();
//    double[] n3 = natCoords.getColumn(2).toDoubleArray();
//    double[] n4 = natCoords.getColumn(3).toDoubleArray();
//
//    double[] cp = { 0.0, 0.0 };
//
//    elmsNaturalCoords.add(new double[][] { cp, cp, n1, n2 });
//    elmsNaturalCoords.add(new double[][] { cp, cp, n2, n3 });
//    elmsNaturalCoords.add(new double[][] { cp, cp, n3, n4 });
//    elmsNaturalCoords.add(new double[][] { cp, cp, n4, n1 });

    return elmsNaturalCoords;

  }

  @Override
  public ArrayList<double[][]> getOuterBoundaryNodesNaturalCoordinatesForConstElem() {

    ArrayList<double[][]> oBoundary = new ArrayList<double[][]>();

//    ListIterator<double[][]> elIterator = getSubElementsNodesNaturalCoordinatesForConstElem().listIterator();
//    while (elIterator.hasNext()) {
//      double[][] elmNaturalCoords = elIterator.next();
//      oBoundary.add(new double[][] { elmNaturalCoords[2], elmNaturalCoords[3] });
//    }

    return oBoundary;

  }

  @Override
  public int getNumberOfNodes() {
    return 1;
  }

}
