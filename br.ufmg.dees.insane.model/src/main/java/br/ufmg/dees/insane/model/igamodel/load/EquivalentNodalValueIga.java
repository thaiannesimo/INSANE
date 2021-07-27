package br.ufmg.dees.insane.model.igamodel.load;

import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.HeatTransferAxisymmetric;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralIga;
import br.ufmg.dees.insane.model.femmodel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.EquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.model.xiga.xigaelement.XigaElement;
import br.ufmg.dees.insane.model.xigamodel.shape.EnrichedShapeXiga;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

import java.util.ArrayList;
import java.util.ListIterator;

public class EquivalentNodalValueIga extends EquivalentNodalValue {

  public EquivalentNodalValueIga(Element element, ElementLoad load) {
    super(element, load);
  }

  @Override
  public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords) {
    IMatrix cN = null;
    IMatrix cE=null;
    IVector wE=null;

    if (this.getElement() instanceof XigaElement) {
      cE = ((QuadrilateralIga) this.getElement().getParametricElm()).getcE();
      wE = ((QuadrilateralIga) this.getElement().getParametricElm()).getWeightElement();
    } else {
      cE = ((QuadrilateralIga) this.getElement()).getcE();
      wE = ((QuadrilateralIga) this.getElement()).getWeightElement();
    }

    IMatrix localDerivates = this.getElement().getShape().getDerivedShapeFunction(naturalCoords, cN, cE, wE);
    IVector shape = this.getElement().getShape().getShapeFunction(naturalCoords, cN, cE, wE);
    IMatrix n = this.getElement().getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
    return n;
  }

  /*
   * @Override public IVector getEquivalentNodalValues() { IVector feq = new
   * IVector(this.getElement().getNumberOfDegreesOfFreedom()); feq.zero();
   * IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape)
   * this.getElmLoad().getShape()).getIntegrationPointsNaturalCoords(); IVector
   * integrationPointsWeights = ((NaturalCoordsShape)
   * this.getElmLoad().getShape()).getIntegrationPointsWeights(); for (int i =
   * 0; i < integrationPointsNaturalCoords.getNumCol(); i++) { double[]
   * naturalCoords =
   * integrationPointsNaturalCoords.getColumn(i).toDoubleArray(); double[] rst =
   * getParentElementNaturalCoords(naturalCoords); // natural // coordinates //
   * in the // parent // element // system if (rst[0] < -1 || rst[0] > 1 ||
   * rst[1] < -1 || rst[1] > 1) { IVector feqi = new
   * IVector(this.getElement().getNumberOfDegreesOfFreedom()); feqi.zero();
   * feq.add(feqi); } else { IMatrix n =
   * this.getStateVariableFunctionMatrix(rst); double j =
   * this.getTransformationFactor(naturalCoords); // The // transformation //
   * factor // between // global and // load natural // system if
   * (this.getElement().getAnalysisModel() instanceof Axisymmetric ||
   * this.getElement().getAnalysisModel() instanceof HeatTransferAxisymmetric) {
   * j *= this.getAxisymmetricFactor(naturalCoords); } if (this.getElement()
   * instanceof Tetrahedral) { j = j / 6.0; } n.transpose(); IVector load =
   * this.getLoadVector(rst); // Load vector as an // interpolation of // the
   * load function IVector feqi = n.mul(load);
   * feqi.scale(integrationPointsWeights.getElement(i) * (j)); if
   * (this.getElement() instanceof XfemElement && feq.getSize() >
   * feqi.getSize()) { IVector v = new IVector(feq.getSize() - feqi.getSize());
   * v.zero(); feqi.expands(v); } feq.add(feqi); // adds the contribution of
   * each Gauss point } } return feq; }
   */

  /*
   * @Override public double[] getParentElementNaturalCoords(double[]
   * naturalCoords) { double[] naturalCoordsnew = new double[2];
   * naturalCoordsnew[0]=naturalCoords[0]; naturalCoordsnew[1]=1;
   */

  // IVector karla =
  // this.getElement().getCartesianPointCoords(naturalCoordsnew);

  // IPoint3d novoPonto = new
  // IPoint3d(karla.getElement(0),karla.getElement(1),karla.getElement(2));

  // double[] novoNovoPonto =
  // this.getElement().getNaturalCoords(novoPonto).getCoords();

  /*
   * naturalCoords=novoNovoPonto; PointLoad pf; IVector n = new
   * IVector(this.getElmLoad().getPointLoadsList().size()); IVector xp = new
   * IVector(this.getElmLoad().getPointLoadsList().size()); IVector yp = new
   * IVector(this.getElmLoad().getPointLoadsList().size()); IVector zp = new
   * IVector(this.getElmLoad().getPointLoadsList().size()); n.zero(); n =
   * (this.getElmLoad().getShape()).getShapeFunction(naturalCoords, null);
   * ListIterator<PointLoad> pfs =
   * this.getElmLoad().getPointLoadsList().listIterator(); int i = 0; while
   * (pfs.hasNext()) { pf = pfs.next(); xp.setElement(i,
   * ((pf.getCoord()).getX())); yp.setElement(i, ((pf.getCoord()).getY()));
   * zp.setElement(i, ((pf.getCoord()).getZ())); i++; } double x = n.dot(xp);
   * double y = n.dot(yp); double z = n.dot(zp);
   */
  // return this.getElement().getNaturalCoords(new IPoint3d(x, y,
  // z)).getCoords();

  // return naturalCoordsnew;
  // }

  /*
   * @Override public IVector getLoadVector(double[] naturalCoords) {
   * naturalCoords[1]=1; IVector karla =
   * this.getElement().getCartesianPointCoords(naturalCoords); double[] real =
   * new double[3]; real[0]=karla.getElement(0); real[1]=karla.getElement(1);
   * real[2]=0; naturalCoords = this.getNaturalCoords(real); IVector
   * loadFunction =
   * (this.getElmLoad().getShape()).getShapeFunction(naturalCoords, null); int
   * nloads = loadFunction.getSize(); int ngdl =
   * this.getElement().getIncidence().get(0).getDofLables().getSize(); IVector t
   * = new IVector(ngdl); for (int i = 0; i < ngdl; i++) { // for all degrees of
   * freedom (DOF) IVector tnodal = new IVector(nloads); // for each DOF, stores
   * the values // of all point loads ListIterator<PointLoad> pfs =
   * this.getElmLoad().getPointLoadsList().listIterator(); int k = 0; while
   * (pfs.hasNext()) { PointLoad pf; pf = pfs.next(); tnodal.setElement(k,
   * ((pf.getLoads()).getDoublePointValue(i))); // for all point loads, puts in
   * k position of tNi the values associated // with DOF i k++; } double ti =
   * loadFunction.dot(tnodal); t.setElement(i, ti); } return t; }
   */
  
  /**
   * Mounts the state variable function matrix.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @param incidence The incidence
   * @return the state variable function matrix
   */
  public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords, ArrayList<ElementNode> incidence) {
    int numberOfNodes = incidence.size();
    int problemDimension = this.getElement().getNode(0).getDofLables().getSize(); // Attention!!
    // Taking problem dimension from
    // number of dof lables in the
    // first node from element!!
    //IMatrix cE=null;
    //IVector wE=null;
    //cE = ((QuadrilateralIga) this.getElement()).getcE();
    //wE = ((QuadrilateralIga) this.getElement()).getWeightElement();
    IMatrix cN = new IMatrix(numberOfNodes, problemDimension);
    for (int i = 0; i < numberOfNodes; i++) {
      if (problemDimension == 1) {
        cN.setElement(i, 0, incidence.get(i).getNode().getPoint().getX());
      } else if (problemDimension == 2) {
        cN.setElement(i, 0, incidence.get(i).getNode().getPoint().getX());
        cN.setElement(i, 1, incidence.get(i).getNode().getPoint().getY());
      } else if (problemDimension == 3) {
        cN.setElement(i, 0, incidence.get(i).getNode().getPoint().getX());
        cN.setElement(i, 1, incidence.get(i).getNode().getPoint().getY());
        cN.setElement(i, 2, incidence.get(i).getNode().getPoint().getZ());
      }
    }

    IVector naturalCoordsInGlobalCoords = this.getElement().getCartesianPointCoords(naturalCoords);
    IMatrix localDerivates = this.getElement().getShape().getDerivedShapeFunction(naturalCoords, naturalCoordsInGlobalCoords, cN, incidence);
    // IVector shape = this.element.getShape().getShapeFunction(naturalCoords,
    // naturalCoordsInGlobalCoords, cN, incidence);
    IMatrix shape = ((EnrichedShapeXiga) this.getElement().getShape()).getShapeFunction(naturalCoords, this.getElement());
    IMatrix n = this.getElement().getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
    return n;
  }

}
