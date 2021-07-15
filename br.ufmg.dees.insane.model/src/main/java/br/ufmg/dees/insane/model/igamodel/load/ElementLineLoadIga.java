package br.ufmg.dees.insane.model.igamodel.load;

import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.L1;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.L3;
import br.ufmg.dees.insane.model.femmodel.shape.L4;
import br.ufmg.dees.insane.model.igamodel.shape.BernesteinBasis1D;
import br.ufmg.dees.insane.model.igamodel.shape.NurbsBasis1D;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

import java.util.ListIterator;

public class ElementLineLoadIga extends ElementLineLoad {

  private static final long serialVersionUID = 1L;

  private int dir;

  /**
   * Constructs a new ElementLoad.
   */
  public ElementLineLoadIga() {
    super();
  }

  /**
   * Constructs a new ElementLoad as a copy of the given one.
   * 
   * @param el the ElementLoad to be copied
   */
  public ElementLineLoadIga(ElementLoad el) {
    super(el);
    this.initShape();
  }

  /**
   * Return the shape for line loads.
   */
  public void initShape() {

    this.setShape(new BernesteinBasis1D());

  }

  public int getDir() {
    return dir;
  }

  public void setDir(int dir) {
    this.dir = dir;
  }

  public IPoint3d getNaturalCoords(IPoint3d aPoint) {
    IMatrix cn = this.getCartesianNodalCoordsMatrix(); // Nodes Coordinates

    IMatrix dl = this.getShape().getDerivedShapeFunction(new double[3], cn); // Local
    // derivatives
    int numberOfComponents = dl.getNumRow();
    IVector stepXyz = aPoint.toVector(); // Cartesian coordinates
    stepXyz.setSize(numberOfComponents);
    IVector stepRst = new IVector(numberOfComponents); // Natural coordinates
    IVector rstInc = new IVector(numberOfComponents); // Natural coordinates
                                                      // increment

    double tol = 1.0e-8; // Tolerance for convergence
    int numberOfIterations = 100;
    for (int j = 0; j < numberOfIterations; j++) {
      IMatrix tangent = this.getShape().getDerivedShapeFunction(stepRst.toDoubleArray(), cn);
      tangent.mul(cn);
      double detOfTangent = tangent.determinantLu();
      if (Math.abs(detOfTangent) < 1.0e-8) {
        System.out.println("*** Warning @ getNaturalCoords(@Element # " + "Carga" + "): determinant of this matrix (" + tangent.getNumRow() + "x" + tangent.getNumCol() + ") = " + detOfTangent
            + " < 10^-8 at (" + aPoint.getX() + "," + aPoint.getY() + ")");
      }
      IMatrix inverseOfTangent = tangent.pseudoInverse();

      if (Math.abs(detOfTangent) <= tol) {
        rstInc.zero();
      } else {
        IVector iterationXyz = this.getCartesianPointCoords(stepRst.toDoubleArray());
        iterationXyz.setSize(numberOfComponents);
        IVector xyzInc = new IVector(numberOfComponents);
        xyzInc.sub(stepXyz, iterationXyz);
        inverseOfTangent.transpose();
        rstInc = inverseOfTangent.mul(xyzInc);
        stepRst.add(rstInc);
        if (convergence(rstInc, stepRst, tol) && convergence(xyzInc, stepXyz, tol)) {
          break;
        }
      }
    }
    stepRst.setSize(3);
    return (new IPoint3d(stepRst.getElement(0), stepRst.getElement(1), stepRst.getElement(2)));
  }

  public IMatrix getCartesianNodalCoordsMatrix() {
    IMatrix cN = new IMatrix(this.getPointLoadsList().size(), 2);
    ListIterator<PointLoad> nds = this.getPointLoadsList().listIterator();
    int position = 0;
    while (nds.hasNext()) {
      PointLoad node = nds.next();
      for (int i = 0; i < 2; i++) {
        cN.setElement((position), i, node.getCoord().getCoords()[i]);
      }
      position++;
    }
    return (cN);
  }
  public IVector getCartesianPointCoords(double[] point) {
    /*
     * IMatrix matrixN =
     * this.getShape().getElement().getAnalysisModel().getGeometricOperator(this
     * .getShape().getShapeFunction(point,
     * this.getCartesianNodalCoordsMatrix())); IVector pointCoords = new
     * IVector(matrixN.getNumRow()); pointCoords.mul(matrixN,
     * this.getCartesianNodalCoordsVector()); return pointCoords;
     */
    return null;
  }
  public IVector getCartesianNodalCoordsVector() {
    IVector elmNodeCoords = new IVector(3 * this.getPointLoadsList().size());
    ListIterator<PointLoad> nodes = this.getPointLoadsList().listIterator();
    int j = 0;
    while (nodes.hasNext()) {
     PointLoad node = nodes.next();
      // for (int i = 0; i < this.getAnalysisModel().getDominion(); i++) {
      for (int i = 0; i < 3; i++) {
        elmNodeCoords.setElement(i + j, node.getCoord().getCoords()[i]);
      }
      // j = j + this.getAnalysisModel().getDominion();
      j = j + 3;
    }
    return (elmNodeCoords);
  }
  private boolean convergence(IVector dV, IVector v, double tol) {
    return dV.norm() / v.norm() < tol;
  }
}
