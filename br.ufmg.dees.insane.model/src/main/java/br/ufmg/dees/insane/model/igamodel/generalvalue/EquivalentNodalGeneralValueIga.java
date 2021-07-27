package br.ufmg.dees.insane.model.igamodel.generalvalue;

import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Hexahedral;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralIga;
import br.ufmg.dees.insane.model.femmodel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.EquivalentNodalGeneralValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.xiga.xigaelement.XigaElement;
import br.ufmg.dees.insane.model.xigamodel.shape.EnrichedShapeXiga;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.VolumeGaussPoint;

import java.util.ArrayList;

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

  @Override
  public IMatrix getInternalVariablesOperatorMatrix(double[] naturalCoords) {

    IMatrix cN = this.getElement().getCartesianNodalCoordsMatrix();
    IMatrix d2 = null;
    IMatrix cE = ((QuadrilateralIga) this.getElement()).getcE();
    IVector wE = ((QuadrilateralIga) this.getElement()).getWeightElement();

    IMatrix localDerivates = this.getElement().getShape().getDerivedShapeFunction(naturalCoords, cN, cE, wE);
    IVector shape = this.getElement().getShape().getShapeFunction(naturalCoords, cN, cE, wE);
    IMatrix b = this.getElement().getAnalysisModel().getInternalVariablesOperator(localDerivates, d2, shape, cN);

    /*
     * int nNos = localDerivates.getNumCol()/2; IMatrix dG = new IMatrix(2,
     * localDerivates.getNumCol()); IMatrix b = new IMatrix(3, (2 * nNos));
     * IMatrix j1 = this.invertJacobian(this.getJacobian(d, c)); dG.mul(j1, d);
     * for (int i = 0; i < nNos; i++) { b.setElement(0, (2 * i),
     * dG.getElement(0, i)); b.setElement(1, ((2 * i) + 1), dG.getElement(1,
     * i)); b.setElement(2, (2 * i), dG.getElement(1, i)); b.setElement(2, ((2 *
     * i) + 1), dG.getElement(0, i)); }
     */
    return b;
  }

  /**
   * Returns the jacobian matrix.
   * 
   * @param dl The matrix of local derivates
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(2, 2);
    jacobian.mul(dl, cN);
    return jacobian;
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

    int[] integrationOrder = null;
    if (this.getElement() instanceof XigaElement) {
      integrationOrder = ((QuadrilateralIga) this.getElement().getParametricElm()).getIntegrationOrder();
    } else {
      integrationOrder = ((QuadrilateralIga) this.getElement()).getIntegrationOrder();
    }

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

      if (rst[0] < -1 || rst[0] > 1 || rst[1] < -1 || rst[1] > 1) {
        // stiffnessMatrixPm = new
        // IMatrix(this.getElement().getNumberOfDegreesOfFreedom(),
        // this.getElement().getNumberOfDegreesOfFreedom());
        stiffnessMatrixPm.setZero();
        finalStiffnessMatrixPm.add(stiffnessMatrixPm);
      } else {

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

        int contador = n.getNumCol() / 2;
        if (indicadorX == false) {
          int marcador = 0;
          for (int col = 0; col < contador; col++) {
            n.setColumn(col + marcador, VectorZero);
            marcador++;
          }
        }

        if (indicadorY == false) {
          int marcador = 1;
          for (int col = 0; col < contador; col++) {
            n.setColumn(col + marcador, VectorZero);
            marcador++;
          }
        }

        // Karla doutorado

        stiffnessMatrixPm.mulTransposeLeft(n, n);
        stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
        finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution
                                                       // of
                                                       // each Gauss point
      }
    }
    return finalStiffnessMatrixPm;
  }
  
  public IMatrix getXigaStiffnessMatrixPm() {

    IMatrix finalStiffnessMatrixPm;

    finalStiffnessMatrixPm = new IMatrix(this.getElement().getNumberOfDegreesOfFreedom(), this.getElement().getNumberOfDegreesOfFreedom());

    int nrowns = 0;
    int ncol = 0;

    int[] integrationOrder = null;
    if (this.getElement() instanceof XigaElement) {
      integrationOrder = ((QuadrilateralIga) this.getElement().getParametricElm()).getIntegrationOrder();
    } else {
      integrationOrder = ((QuadrilateralIga) this.getElement()).getIntegrationOrder();
    }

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

      if (rst[0] < -1 || rst[0] > 1 || rst[1] < -1 || rst[1] > 1) {
        // stiffnessMatrixPm = new
        // IMatrix(this.getElement().getNumberOfDegreesOfFreedom(),
        // this.getElement().getNumberOfDegreesOfFreedom());
        stiffnessMatrixPm.setZero();
        finalStiffnessMatrixPm.add(stiffnessMatrixPm);
      } else {

        IMatrix n = this.getStateVariableFunctionMatrix(rst,this.getElement().getIncidence());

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

        int contador = n.getNumCol() / 2;
        if (indicadorX == false) {
          int marcador = 0;
          for (int col = 0; col < contador; col++) {
            n.setColumn(col + marcador, VectorZero);
            marcador++;
          }
        }

        if (indicadorY == false) {
          int marcador = 1;
          for (int col = 0; col < contador; col++) {
            n.setColumn(col + marcador, VectorZero);
            marcador++;
          }
        }

        // Karla doutorado

        stiffnessMatrixPm.mulTransposeLeft(n, n);
        stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
        finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution
                                                       // of
                                                       // each Gauss point
      }
    }
    return finalStiffnessMatrixPm;
  }

  @Override
  public IMatrix getStiffnessMatrixNm() throws Exception {
    // todo
    IMatrix finalStiffnessMatrixNm;

    finalStiffnessMatrixNm = new IMatrix(this.getElement().getNumberOfDegreesOfFreedom(), this.getElement().getNumberOfDegreesOfFreedom());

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

      IMatrix stiffnessMatrixNm;

      stiffnessMatrixNm = new IMatrix(this.getElement().getNumberOfDegreesOfFreedom(), this.getElement().getNumberOfDegreesOfFreedom());

      double[] rst = getParentElementNaturalCoords(naturalCoords); // natural
                                                                   // coordinates
                                                                   // in the
                                                                   // parent
                                                                   // element
                                                                   // system
      // IMatrix n = this.getStateVariableFunctionMatrix(rst,
      // this.getElement().getIncidence());

      if (rst[0] < -1 || rst[0] > 1 || rst[1] < -1 || rst[1] > 1) {
        stiffnessMatrixNm = new IMatrix(this.getElement().getNumberOfDegreesOfFreedom(), this.getElement().getNumberOfDegreesOfFreedom());
        stiffnessMatrixNm.setZero();
        finalStiffnessMatrixNm.add(stiffnessMatrixNm);
      } else {

        IMatrix n = this.getStateVariableFunctionMatrix(rst);
        IMatrix b = this.getInternalVariablesOperatorMatrix(rst);

        Degeneration gns = this.getElement().getDegenerations().get(0);
        IMatrix matrixC = gns.mountC();
        IVector normal = this.getNormal(rst);

        IMatrix normalMatrix = new IMatrix(2, 3);
        System.out.println("Ver se vai ficar assim");
        normalMatrix.setElement(0, 0, normal.getElement(0));
        normalMatrix.setElement(1, 1, normal.getElement(1));
        normalMatrix.setElement(0, 2, normal.getElement(1));
        normalMatrix.setElement(1, 2, normal.getElement(0));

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

        int contador = n.getNumCol() / 2;
        if (indicadorX == false) {
          int marcador = 0;
          for (int col = 0; col < contador; col++) {
            n.setColumn(col + marcador, VectorZero);
            marcador++;
          }
        }

        if (indicadorY == false) {
          int marcador = 1;
          for (int col = 0; col < contador; col++) {
            n.setColumn(col + marcador, VectorZero);
            marcador++;
          }
        }

        // Karla doutorado

        IMatrix db = matrixC.mul2(b);
        IMatrix ndb = normalMatrix.mul2(db);
        stiffnessMatrixNm.mulTransposeLeft(n, ndb);

        stiffnessMatrixNm.scale(integrationPointsWeights.getElement(i) * (j));
        finalStiffnessMatrixNm.add(stiffnessMatrixNm); // adds the contribution
                                                       // of
                                                       // each Gauss point
      }
    }
    return finalStiffnessMatrixNm;
  }

  @Override
  public IMatrix getStiffnessMatrixPn() throws Exception {

    IMatrix finalStiffnessMatrixPn;

    finalStiffnessMatrixPn = new IMatrix(this.getElement().getNumberOfDegreesOfFreedom(), this.getElement().getNumberOfDegreesOfFreedom());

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

      IMatrix stiffnessMatrixPn;

      stiffnessMatrixPn = new IMatrix(this.getElement().getNumberOfDegreesOfFreedom(), this.getElement().getNumberOfDegreesOfFreedom());

      double[] rst = getParentElementNaturalCoords(naturalCoords); // natural
                                                                   // coordinates
                                                                   // in the
                                                                   // parent
                                                                   // element
                                                                   // system
      // IMatrix n = this.getStateVariableFunctionMatrix(rst,
      // this.getElement().getIncidence());

      if (rst[0] < -1 || rst[0] > 1 || rst[1] < -1 || rst[1] > 1) {
        stiffnessMatrixPn = new IMatrix(this.getElement().getNumberOfDegreesOfFreedom(), this.getElement().getNumberOfDegreesOfFreedom());
        stiffnessMatrixPn.setZero();
        finalStiffnessMatrixPn.add(stiffnessMatrixPn);
      } else {

        IMatrix n = this.getStateVariableFunctionMatrix(rst);
        IMatrix b = this.getInternalVariablesOperatorMatrix(rst);

        Degeneration gns = this.getElement().getDegenerations().get(0);
        IMatrix matrixC = gns.mountC();
        IVector normal = this.getNormal(rst);

        IMatrix normalMatrix = new IMatrix(2, 3);
        System.out.println("Ver se vai ficar assim");
        normalMatrix.setElement(0, 0, normal.getElement(0));
        normalMatrix.setElement(1, 1, normal.getElement(1));
        normalMatrix.setElement(0, 2, normal.getElement(1));
        normalMatrix.setElement(1, 2, normal.getElement(0));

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

        int contador = n.getNumCol() / 2;
        if (indicadorX == false) {
          int marcador = 0;
          for (int col = 0; col < contador; col++) {
            n.setColumn(col + marcador, VectorZero);
            marcador++;
          }
        }

        if (indicadorY == false) {
          int marcador = 1;
          for (int col = 0; col < contador; col++) {
            n.setColumn(col + marcador, VectorZero);
            marcador++;
          }
        }

        // Karla doutorado

        IMatrix db = matrixC.mul2(b);
        IMatrix ndb = normalMatrix.mul2(db);
        stiffnessMatrixPn.mulTransposeLeft(ndb, n);

        stiffnessMatrixPn.scale(integrationPointsWeights.getElement(i) * (j));
        finalStiffnessMatrixPn.add(stiffnessMatrixPn); // adds the contribution
                                                       // of
                                                       // each Gauss point
      }
    }
    return finalStiffnessMatrixPn;
  }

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

