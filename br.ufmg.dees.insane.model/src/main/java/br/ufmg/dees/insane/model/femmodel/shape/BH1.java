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

    double[] n1 = natCoords.getColumn(0).toDoubleArray();
    double[] n2 = natCoords.getColumn(1).toDoubleArray();
    double[] n3 = natCoords.getColumn(2).toDoubleArray();
    double[] n4 = natCoords.getColumn(3).toDoubleArray();
    double[] n5 = natCoords.getColumn(4).toDoubleArray();
    double[] n6 = natCoords.getColumn(5).toDoubleArray();
    double[] n7 = natCoords.getColumn(6).toDoubleArray();
    double[] n8 = natCoords.getColumn(7).toDoubleArray();
    double[] cp = { 0.0, 0.0, 0.0 };

    elmsNaturalCoords.add(new double[][] { cp, cp, cp, cp, n5, n6, n7, n8 });    // original version
    elmsNaturalCoords.add(new double[][] { cp, cp, cp, cp, n1, n4, n3, n2 });
    elmsNaturalCoords.add(new double[][] { cp, cp, cp, cp, n2, n3, n7, n6 });  
    elmsNaturalCoords.add(new double[][] { cp, cp, cp, cp, n1, n5, n8, n4 });  
    elmsNaturalCoords.add(new double[][] { cp, cp, cp, cp, n3, n4, n8, n7 });  
    elmsNaturalCoords.add(new double[][] { cp, cp, cp, cp, n1, n2, n6, n5 });
    
//    elmsNaturalCoords.add(new double[][] { cp, cp, cp, cp, n5, n6, n7, n8 });    // original version
//    elmsNaturalCoords.add(new double[][] { cp, cp, cp, cp, n4, n3, n2, n1 });
//    elmsNaturalCoords.add(new double[][] { cp, cp, cp, cp, n3, n7, n6, n2 });  
//    elmsNaturalCoords.add(new double[][] { cp, cp, cp, cp, n5, n8, n4, n1 });  
//    elmsNaturalCoords.add(new double[][] { cp, cp, cp, cp, n8, n7, n3, n4 });  
//    elmsNaturalCoords.add(new double[][] { cp, cp, cp, cp, n2, n6, n5, n1 });  
    
    return elmsNaturalCoords;

  }
    

  @Override
  public ArrayList<double[][]> getOuterBoundaryNodesNaturalCoordinatesForConstElem() {

    ArrayList<double[][]> oBoundary = new ArrayList<double[][]>();

    ListIterator<double[][]> elIterator = getSubElementsNodesNaturalCoordinatesForConstElem().listIterator();
    while (elIterator.hasNext()) {
      double[][] elmNaturalCoords = elIterator.next();
      oBoundary.add(new double[][] { elmNaturalCoords[4], elmNaturalCoords[5], elmNaturalCoords[6], elmNaturalCoords[7] });
    }
    return oBoundary;

  }
  
  
  @Override
  public int getNumberOfNodes() {
    return 1;
  }

}
