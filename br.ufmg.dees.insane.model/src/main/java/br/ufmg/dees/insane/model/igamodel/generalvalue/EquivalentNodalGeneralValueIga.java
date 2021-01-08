package br.ufmg.dees.insane.model.igamodel.generalvalue;

import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Hexahedral;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralIga;
import br.ufmg.dees.insane.model.femmodel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.EquivalentNodalGeneralValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.VolumeGaussPoint;

public class EquivalentNodalGeneralValueIga extends EquivalentNodalGeneralValue {

  public EquivalentNodalGeneralValueIga(Element element, ElementValue value) {
    super(element, value);
  }

  @Override
  public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords) {
    IMatrix cN = null;
    IMatrix cE = ((QuadrilateralIga) this.getElement()).getcE();
    IVector wE = ((QuadrilateralIga) this.getElement()).getWeightElement();

    IMatrix localDerivates = this.getElement().getShape().getDerivedShapeFunction(naturalCoords, cN, cE, wE);
    IVector shape = this.getElement().getShape().getShapeFunction(naturalCoords, cN, cE, wE);
    IMatrix n = this.getElement().getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
    return n;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @Override
  public IMatrix getStiffnessMatrixPm() {

    IMatrix finalStiffnessMatrixPm;

    finalStiffnessMatrixPm = new IMatrix(this.getElement().getNumberOfDegreesOfFreedom(), this.getElement().getNumberOfDegreesOfFreedom());

    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((QuadrilateralIga) this.getElement()).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.getElement().elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      nrowns = 1;
      ncol = iO;
    }

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    if (this.getElement().elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      IntegrationPoint ip = new GaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    IMatrix integrationPointsNaturalCoords = ipMatrix;
    IVector integrationPointsWeights = weight;

    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double j = this.getTransformationFactor(naturalCoords); // The
                                                              // transformation
                                                              // factor between
                                                              // global and
                                                              // value natural
                                                              // system

      /*
       * if (element.getAnalysisModel() instanceof Axisymmetric) { j *=
       * this.getAxisymmetricFactor(naturalCoords); } if (this.element
       * instanceof Tetrahedral) { j = j / 6; }
       */

      // IMatrix stiffnessMatrixPM = new
      // IMatrix(this.element.getNumberOfDegreesOfFreedom(),
      // this.element.getNumberOfDegreesOfFreedom());

      IMatrix stiffnessMatrixPm;

      stiffnessMatrixPm = new IMatrix(this.getElement().getNumberOfDegreesOfFreedom(), this.getElement().getNumberOfDegreesOfFreedom());

      double[] rst = getParentElementNaturalCoords(naturalCoords); // natural
                                                                   // coordinates
                                                                   // in the
                                                                   // parent
                                                                   // element
                                                                   // system
      // IMatrix n = this.getStateVariableFunctionMatrix(rst,
      // this.getElement().getIncidence());

      IMatrix n = this.getStateVariableFunctionMatrix(rst);

      // karla doutorado

      boolean indicadorX = true;
      boolean indicadorY = true;
      IVector VectorZero = new IVector(this.getElement().getNumberOfDegreesOfFreedom());

      for (int in = 0; in < this.getElmValue().getPointValuesList().size(); in++) {

        if (this.getElmValue().getPointValuesList().get(in).getNature(0) == false) {
          indicadorX = false;
        }
        if (this.getElmValue().getPointValuesList().get(in).getNature(1) == false) {
          indicadorY = false;
        }

      }
      
      int marcador=0;
      int contador = n.getNumCol()/2;
      if(indicadorX==false)
      {
        for(int col=0; col<contador;col++)
        {
          n.setColumn(col+marcador, VectorZero);
          marcador++;
        }
      }
      
      marcador=1;
      
      if(indicadorY==false)
      {
        for(int col=0; col<contador;col++)
        {
          n.getColumn(col+marcador).setAllElements(0);
          marcador++;
        }
      }

      // Karla doutorado

      stiffnessMatrixPm.mulTransposeLeft(n, n);
      stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
      finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of
                                                     // each Gauss point
    }
    return finalStiffnessMatrixPm;
  }
}
