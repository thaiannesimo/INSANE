package br.ufmg.dees.insane.model.gfemmodel.newgeneralvalue;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Hexahedral;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.NewEnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.VolumeGaussPoint;

import java.util.ArrayList;

/**
 * A class to obtain the equivalent nodal values associated with a dual value prescribed in an
 * element.
 * 
 * @author Felício Barros, Phillipe Alves, Roque Pitangueira modified by Larissa Novelli
 * @since May 2011
 * @see Element
 * @see ElementValue
 */

/**
 * Class altered to also obtain the Matrix MT and MD to estimate kappa in the Cauchy boundary conditions according to Birner and Schweitzer (2019)
 * 
 * @author Felício Barros, Phillipe Alves, Roque Pitangueira modified by Larissa Novelli and Lais Benevides
 * @since 2019
 * @see Element
 * @see ElementValue
 */

public class NewEquivalentNodalGeneralValue {

  private Element element;
  private ElementValue elmValue;

  /**
   * The Constructor.
   * 
   * @param element The element that contains the prescribed dual value
   * @param value The dual value prescribed in the element
   */
  public NewEquivalentNodalGeneralValue(Element element, ElementValue value) {
    this.element = element;
    this.elmValue = value;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state variable shape
   * function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IVector getGFemEquivalentNodalValuesFromElement() {

    IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    feq.zero();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      nrowns = 1;
      ncol = iO;
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
        && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      nrowns = 3;
      ncol = iO;
    }

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      // if (boundaryInfo.size()==4){
      IntegrationPoint ip = new GaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
      // }
      // if (boundaryInfo.size()==3){
      // IntegrationPoint ip = new AreaGaussPoint();
      // for (int m = 0; m < (iO); m++) {
      // ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      // }
      //
      // for (int m = 0; m < (iO); m++) {
      // weight.setElement(m, ip.getWeight(iO - 1, m));
      // }
      // }
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
          ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
          cont++;
        }
      }
      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
          cont++;
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      IntegrationPoint ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 3 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 3 * m + 1));
      }
      ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
            ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
            ipMatrix.setElement(2, cont, ip.getCoord(iO - 1, r));
            cont++;
          }
        }
      }

      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q) * ip.getWeight(iO - 1, r));
            cont++;
          }
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      IntegrationPoint ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 4 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 4 * m + 1));
        ipMatrix.setElement(2, m, ip.getCoord(iO - 1, 4 * m + 2));
      }

      ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    IMatrix integrationPointsNaturalCoords = ipMatrix;
    IVector integrationPointsWeights = weight;

    ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>) ((GFemElement) this.element)
        .getElementValues("BOUNDARY_INFORMATION"));

    // if quadrilateral (boundaryInfo with 4 values)
    if (boundaryInfo.size() == 4) {
      if (boundaryInfo.get(0) == 3) {
        // first edge
        IVector feq1 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        
        
        feq1.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = -1;

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-pega coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);

          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), cN);
          // double j = this.getTransformationFactor(naturalCoords);
          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq1.add(feqi);
        }
        // System.out.println("face1");
        // System.out.println(feq1);
      }

      if (boundaryInfo.get(1) == 3) {
        // second edge
        IVector feq2 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq2.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = 1;
          rst[1] = naturalCoords[0];

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // IMatrix localCartesianNodalCoordsMatrix =
          // this.element.getLocalCartesianNodalCoordsMatrix();
          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), localCartesianNodalCoordsMatrix);
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq2.add(feqi);
        }
        // System.out.println("face2");
        // System.out.println(feq2);
      }

      if (boundaryInfo.get(2) == 3) {
        // third edge
        IVector feq3 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq3.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = 1;

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // IMatrix localCartesianNodalCoordsMatrix =
          // this.element.getLocalCartesianNodalCoordsMatrix();
          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), localCartesianNodalCoordsMatrix);
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq3.add(feqi);
        }
        // System.out.println("face3");
        // System.out.println(feq3);
      }

      if (boundaryInfo.get(3) == 3) {
        // forth edge
        IVector feq4 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq4.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = -1;
          rst[1] = naturalCoords[0];

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando vari�vel no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // IMatrix localCartesianNodalCoordsMatrix =
          // this.element.getLocalCartesianNodalCoordsMatrix();
          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), localCartesianNodalCoordsMatrix);
          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          double j = Math.abs(p3.distance(p0) / 2);

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq4.add(feqi);
        }
        // System.out.println("face4");
        // System.out.println(feq4);
      }
    }
    // end if quadrilateral (boundaryInfo with 4 values)

    // if triangular (boundaryInfo with 3 values)
    if (boundaryInfo.size() == 3) {
      if (boundaryInfo.get(0) == 3) {
        // first edge
        IVector feq1 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq1.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(0).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(1).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em
          // coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);

          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), cN);
          // double j = this.getTransformationFactor(naturalCoords);
          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq1.add(feqi);
        }
        // System.out.println("face1");
        // System.out.println(feq1);
      }

      if (boundaryInfo.get(1) == 3) {
        // second edge
        IVector feq2 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq2.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(1).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(2).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // IMatrix localCartesianNodalCoordsMatrix =
          // this.element.getLocalCartesianNodalCoordsMatrix();
          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), localCartesianNodalCoordsMatrix);
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq2.add(feqi);
        }
        // System.out.println("face2");
        // System.out.println(feq2);
      }

      if (boundaryInfo.get(2) == 3) {
        // third edge
        IVector feq3 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq3.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(2).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(0).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          // A-transforma coordenadas locais do elemento local em
          // coordenadas globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // IMatrix localCartesianNodalCoordsMatrix =
          // this.element.getLocalCartesianNodalCoordsMatrix();
          // double j =
          // this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst,
          // cN), localCartesianNodalCoordsMatrix);
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(0).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(displacementOnPoint);
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this edge
          feq3.add(feqi);
        }
        // System.out.println("face3");
        // System.out.println(feq3);
      }

    }
    // end if triangular (boundaryInfo with 4 values)

    return feq;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state variable shape
   * function matrix times the prescribed dual value vector.
   * 
   * @return A matrix with the Equivalent Nodal value of:
   * RPM - Equivalent nodal forces - position 0 of matrix
   * MT - Matrix referring to traction to estimate kappa - x and y (1 and 2 positions)
   * MT - Matrix referring to global solution to estimate kappa - x and y (3 and 4 positions)
   * 
   */
  @SuppressWarnings("unchecked")
  public IMatrix getCauchyIntegral() {

    IMatrix feq_mt_md = new IMatrix(5, this.element.getNumberOfDegreesOfFreedom());
    feq_mt_md.setZero();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      nrowns = 1;
      ncol = iO;
    }

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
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

    ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>) ((GFemElement) this.element)
        .getElementValues("BOUNDARY_INFORMATION"));
    
    //double kappa = 1E4;

    IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
    IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
    IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
    IPoint3d p3 = this.element.getIncidence().get(3).getPoint();

    if (boundaryInfo.size() == 4) {
      if (boundaryInfo.get(0) == 5) {

        // first edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = -1;

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          // Atencao nessa parte para malha nao aninhada
          // pegar o método getGlobalElementsOfPoint3D(IPoint3d point) do GlobalGocalDataManager
          // para encontrar o elemento global
          GFemElement masterElement = ((GFemElement) this.element.getElementValues(GFemElement.GLOBAL_ELEMENT));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
          
          //displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p1.getX() - p0.getX());
          // directionVector.setElement(1, p1.getY() - p0.getY());
          // //normalizing the vector
          // directionVector.normalize();
          // double ctrlC = directionVector.getElement(0);
          // directionVector.setElement(0, directionVector.getElement(1));
          // directionVector.setElement(1, -ctrlC);

          IVector directionVector = new IVector(2);
          directionVector.setElement(0, 0);
          directionVector.setElement(1, -1);

          IVector traction = masterElement.getPointTraction2(natCoordFromMasterElem, directionVector, this.element);

          double j = p0.distance(p1) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq_mt_md.setRowSum(0,feqi); // store the contribution of each Gauss point for this edge to line 0 in the matrix or sums with the 
          //existing values at each node
          
          //Calculating MT
          IVector mti = shapeFunction.mul(traction);
          mti.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(1,i,mti.getElement(0)); //adds the value of mtx to the row 1, column i of the matrix
          feq_mt_md.addElement(2,i,mti.getElement(1)); //adds the value of mty to the row 2, column i of the matrix
          
        //Calculating MD
          IVector mdi = shapeFunction.mul(displacementOnPoint);
          mdi.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(3,i,mdi.getElement(0)); //adds the value of mdx to the row 3, column i of the matrix
          feq_mt_md.addElement(4,i,mdi.getElement(1)); //adds the value of mdy to the row 4, column i of the matrix
        }
      }

      if (boundaryInfo.get(1) == 5) {

        // second edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = 1;
          rst[1] = naturalCoords[0];

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
          
          //displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p1.getX() - p2.getX());
          // directionVector.setElement(1, p1.getY() - p2.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, 1);
          directionVector.setElement(1, 0);
          IVector traction = masterElement.getPointTraction2(natCoordFromMasterElem, directionVector, this.element);

          double j = p1.distance(p2) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq_mt_md.setRowSum(0,feqi); // store the contribution of each Gauss point for this edge to line 0 in the matrix or sums with the 
          //existing values at each node
          
          //Calculating MT
          IVector mti = shapeFunction.mul(traction);
          mti.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(1,i,mti.getElement(0)); //adds the value of mtx to the row 1, column i of the matrix
          feq_mt_md.addElement(2,i,mti.getElement(1)); //adds the value of mty to the row 2, column i of the matrix
          
        //Calculating MD
          IVector mdi = shapeFunction.mul(displacementOnPoint);
          mdi.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(3,i,mdi.getElement(0)); //adds the value of mdx to the row 3, column i of the matrix
          feq_mt_md.addElement(4,i,mdi.getElement(1)); //adds the value of mdy to the row 4, column i of the matrix
          
          
        }
      }

      if (boundaryInfo.get(2) == 5) {

        // first edge
        IVector feq1 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq1.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = 1;

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
          
          //displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p2.getX() - p3.getX());
          // directionVector.setElement(1, p2.getY() - p3.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, 0);
          directionVector.setElement(1, 1);
          IVector traction = masterElement.getPointTraction2(natCoordFromMasterElem, directionVector, this.element);

          double j = p2.distance(p3) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq_mt_md.setRowSum(0,feqi); // store the contribution of each Gauss point for this edge to line 0 in the matrix or sums with the 
          //existing values at each node
          
          //Calculating MT
          IVector mti = shapeFunction.mul(traction);
          mti.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(1,i,mti.getElement(0)); //adds the value of mtx to the row 1, column i of the matrix
          feq_mt_md.addElement(2,i,mti.getElement(1)); //adds the value of mty to the row 2, column i of the matrix
          
        //Calculating MD
          IVector mdi = shapeFunction.mul(displacementOnPoint);
          mdi.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(3,i,mdi.getElement(0)); //adds the value of mdx to the row 3, column i of the matrix
          feq_mt_md.addElement(4,i,mdi.getElement(1)); //adds the value of mdy to the row 4, column i of the matrix
        }
      }

      if (boundaryInfo.get(3) == 5) {

        // first edge
        IVector feq1 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq1.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = -1;
          rst[1] = naturalCoords[0];

          // A-transforma coordenadas locais do elemento local em coordenadas globais

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
          //displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p0.getX() - p3.getX());
          // directionVector.setElement(1, p0.getY() - p3.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, -1);
          directionVector.setElement(1, 0);
          IVector traction = masterElement.getPointTraction2(natCoordFromMasterElem, directionVector, this.element);

          double j = p3.distance(p0) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq_mt_md.setRowSum(0,feqi); // store the contribution of each Gauss point for this edge to line 0 in the matrix or sums with the 
          //existing values at each node
          
          //Calculating MT
          IVector mti = shapeFunction.mul(traction);
          mti.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(1,i,mti.getElement(0)); //adds the value of mtx to the row 1, column i of the matrix
          feq_mt_md.addElement(2,i,mti.getElement(1)); //adds the value of mty to the row 2, column i of the matrix
          
        //Calculating MD
          IVector mdi = shapeFunction.mul(displacementOnPoint);
          mdi.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(3,i,mdi.getElement(0)); //adds the value of mdx to the row 3, column i of the matrix
          feq_mt_md.addElement(4,i,mdi.getElement(1)); //adds the value of mdy to the row 4, column i of the matrix
        }
      }
    }

    if (boundaryInfo.size() == 3) {
      if (boundaryInfo.get(0) == 5) {

        // first edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(0).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(1).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
          //displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p1.getX() - p0.getX());
          // directionVector.setElement(1, p1.getY() - p0.getY());
          // //normalizing the vector
          // directionVector.normalize();
          // double ctrlC = directionVector.getElement(0);
          // directionVector.setElement(0, directionVector.getElement(1));
          // directionVector.setElement(1, -ctrlC);

          IVector directionVector = new IVector(2);
          directionVector.setElement(0, 0);
          directionVector.setElement(1, -1);

          IVector traction = masterElement.getPointTraction2(natCoordFromMasterElem, directionVector, this.element);

          double j = p0.distance(p1) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq_mt_md.setRowSum(0,feqi); // store the contribution of each Gauss point for this edge to line 0 in the matrix or sums with the 
          //existing values at each node
          
          //Calculating MT
          IVector mti = shapeFunction.mul(traction);
          mti.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(1,i,mti.getElement(0)); //adds the value of mtx to the row 1, column i of the matrix
          feq_mt_md.addElement(2,i,mti.getElement(1)); //adds the value of mty to the row 2, column i of the matrix
          
        //Calculating MD
          IVector mdi = shapeFunction.mul(displacementOnPoint);
          mdi.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(3,i,mdi.getElement(0)); //adds the value of mdx to the row 3, column i of the matrix
          feq_mt_md.addElement(4,i,mdi.getElement(1)); //adds the value of mdy to the row 4, column i of the matrix
        }
      }

      if (boundaryInfo.get(1) == 5) {

        // second edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(1).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(2).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
          //displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p1.getX() - p2.getX());
          // directionVector.setElement(1, p1.getY() - p2.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, 1);
          directionVector.setElement(1, 0);
          IVector traction = masterElement.getPointTraction2(natCoordFromMasterElem, directionVector, this.element);

          double j = p1.distance(p2) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq_mt_md.setRowSum(0,feqi); // store the contribution of each Gauss point for this edge to line 0 in the matrix or sums with the 
          //existing values at each node
          
          //Calculating MT
          IVector mti = shapeFunction.mul(traction);
          mti.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(1,i,mti.getElement(0)); //adds the value of mtx to the row 1, column i of the matrix
          feq_mt_md.addElement(2,i,mti.getElement(1)); //adds the value of mty to the row 2, column i of the matrix
          
        //Calculating MD
          IVector mdi = shapeFunction.mul(displacementOnPoint);
          mdi.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(3,i,mdi.getElement(0)); //adds the value of mdx to the row 3, column i of the matrix
          feq_mt_md.addElement(4,i,mdi.getElement(1)); //adds the value of mdy to the row 4, column i of the matrix
        }
      }

      if (boundaryInfo.get(2) == 5) {

        // first edge
        IVector feq1 = new IVector(this.element.getNumberOfDegreesOfFreedom());
        feq1.zero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(2).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(0).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();

          // 1-pega o shape original(vai ser util para o calculo da transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
          IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));
          GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
          double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();

          // pega deslocamentos nodais do elemento mestre
          double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
          IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
          for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
            nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
            nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
          }

          // multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((NewEnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem,
              masterElement, this.element);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
          //displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p2.getX() - p3.getX());
          // directionVector.setElement(1, p2.getY() - p3.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, 0);
          directionVector.setElement(1, 1);
          IVector traction = masterElement.getPointTraction2(natCoordFromMasterElem, directionVector, this.element);

          double j = p2.distance(p3) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq_mt_md.setRowSum(0,feqi); // store the contribution of each Gauss point for this edge to line 0 in the matrix or sums with the 
          //existing values at each node
          
          //Calculating MT
          IVector mti = shapeFunction.mul(traction);
          mti.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(1,i,mti.getElement(0)); //adds the value of mtx to the row 1, column i of the matrix
          feq_mt_md.addElement(2,i,mti.getElement(1)); //adds the value of mty to the row 2, column i of the matrix
          
        //Calculating MD
          IVector mdi = shapeFunction.mul(displacementOnPoint);
          mdi.scale(integrationPointsWeights.getElement(i) * (j)); //scale?
          feq_mt_md.addElement(3,i,mdi.getElement(0)); //adds the value of mdx to the row 3, column i of the matrix
          feq_mt_md.addElement(4,i,mdi.getElement(1)); //adds the value of mdy to the row 4, column i of the matrix
        }
      }
    }

    return feq_mt_md;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state variable shape
   * function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IMatrix getStiffnessMatrixPmFromElement() {
    IMatrix finalStiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
        this.element.getNumberOfDegreesOfFreedom());
    // int problemDimension = element.getNode(0).getDofLables().getSize();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      nrowns = 1;
      ncol = iO;
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      nrowns = 3;
      ncol = iO;
    }

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      IntegrationPoint ip = new GaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
            && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
          ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
          cont++;
        }
      }
      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
          cont++;
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      IntegrationPoint ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 3 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 3 * m + 1));
      }
      ip = new AreaGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      IntegrationPoint ip = new GaussPoint();
      int cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
            ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
            ipMatrix.setElement(2, cont, ip.getCoord(iO - 1, r));
            cont++;
          }
        }
      }

      ip = new GaussPoint();
      cont = 0;
      for (int m = 0; m < (iO); m++) {
        for (int q = 0; q < (iO); q++) {
          for (int r = 0; r < (iO); r++) {
            weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q) * ip.getWeight(iO - 1, r));
            cont++;
          }
        }
      }
    }

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)
        && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      IntegrationPoint ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 4 * m));
        ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 4 * m + 1));
        ipMatrix.setElement(2, m, ip.getCoord(iO - 1, 4 * m + 2));
      }

      ip = new VolumeGaussPoint();
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    IMatrix integrationPointsNaturalCoords = ipMatrix;
    IVector integrationPointsWeights = weight;

    ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>) ((GFemElement) this.element)
        .getElementValues("BOUNDARY_INFORMATION"));

    if (boundaryInfo.size() == 4) {
      if (boundaryInfo.get(0) == 3) {
        // first edge
        IMatrix stf1 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf1.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = -1;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf1.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a primeira face pm");
        // System.out.println(stf1);
      }

      if (boundaryInfo.get(1) == 3) {
        // second edge
        IMatrix stf2 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf2.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = 1;
          rst[1] = naturalCoords[0];

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf2.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a segudna face pm");
        // System.out.println(stf2);
      }

      if (boundaryInfo.get(2) == 3) {
        // third edge
        IMatrix stf3 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf3.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = 1;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf3.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a tesrceira face pm");
        // System.out.println(stf3);
      }

      if (boundaryInfo.get(3) == 3) {
        // forth edge
        IMatrix stf4 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf4.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = -1;
          rst[1] = naturalCoords[0];

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          double j = Math.abs(p3.distance(p0) / 2);

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf4.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a quarta face pm");
        // System.out.println(stf4);
      }
    }

    // if triangular
    if (boundaryInfo.size() == 3) {
      if (boundaryInfo.get(0) == 3) {
        // first edge
        IMatrix stf1 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf1.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(0).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(1).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf1.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a primeira face pm");
        // System.out.println(stf1);
      }

      if (boundaryInfo.get(1) == 3) {
        // second edge
        IMatrix stf2 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf2.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(1).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(2).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf2.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a segudna face pm");
        // System.out.println(stf2);
      }

      if (boundaryInfo.get(2) == 3) {
        // third edge
        IMatrix stf3 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
            this.element.getNumberOfDegreesOfFreedom());
        stf3.setZero();
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(2).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(0).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(0).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
          stf3.add(stiffnessMatrixPm);
        }
      }
    }

    // System.out.println("Ai vai o do elemento");
    // System.out.println(finalStiffnessMatrixPM);

    return finalStiffnessMatrixPm;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state variable shape
   * function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IMatrix getStiffnessMatrixCauchy() {
    IMatrix finalStiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
        this.element.getNumberOfDegreesOfFreedom());
    finalStiffnessMatrixPm.setZero();
    // int problemDimension = element.getNode(0).getDofLables().getSize();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      nrowns = 1;
      ncol = iO;
    }

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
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

    ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>) ((GFemElement) this.element)
        .getElementValues("BOUNDARY_INFORMATION"));

    if (boundaryInfo.size() == 4) {
      if (boundaryInfo.get(0) == 5) {
        // first edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = -1;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
        }
      }

      if (boundaryInfo.get(1) == 5) {
        // second edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = 1;
          rst[1] = naturalCoords[0];

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
        }
      }

      if (boundaryInfo.get(2) == 5) {
        // third edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = 1;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
        }
      }

      if (boundaryInfo.get(3) == 5) {
        // forth edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = -1;
          rst[1] = naturalCoords[0];

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          double j = Math.abs(p3.distance(p0) / 2);

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
        }
      }
    }

    if (boundaryInfo.size() == 3) {
      if (boundaryInfo.get(0) == 5) {
        // first edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(0).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(1).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
        }
      }

      if (boundaryInfo.get(1) == 5) {
        // second edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(1).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(2).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
        }
      }

      if (boundaryInfo.get(2) == 5) {
        // third edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          // point in
          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(2).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(2).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(0).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0))
              .getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(),
              this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of each Gauss
                                                         // point
        }
      }
    }

    return finalStiffnessMatrixPm;
  }

  /**
   * getStateVariableFunctionMatrix.
   * 
   * @param naturalCoords natural coords
   * @param incidence incidence.
   * @return state variables.
   */
  public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords, ArrayList<ElementNode> incidence) {
    int numberOfNodes = incidence.size();
    int problemDimension = element.getNode(0).getDofLables().getSize();
    // Attention!! Taking problem dimension from number of dof labels in the first node from
    // element!!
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

    // IVector naturalCoordsInGlobalCoords = this.element.getCartesianPointCoords(naturalCoords);
    IMatrix localDerivates = ((NewEnrichedShape) this.element.getShape()).getDerivedShapeFunction(naturalCoords,
        this.element, this.element);
    IMatrix shape = ((NewEnrichedShape) this.element.getShape()).getShapeFunction(naturalCoords, this.element,
        this.element);
    IMatrix n = this.element.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
    return n;
  }

  /**
   * Returns the transformation factor to the natural system and cartesian system.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the transformation factor to the natural system and cartesian system.
   */
  public double getTransformationFactor(double[] naturalCoords) {
    return 1.0;
  }

  /**
   * Returns the element.
   * 
   * @return the element
   */
  public Element getElement() {
    return element;
  }

  /**
   * Sets the element.
   * 
   * @param element the element to set
   */
  public void setElement(Element element) {
    this.element = element;
  }

  /**
   * Returns the elmValue.
   * 
   * @return the elmValue
   */
  public ElementValue getElmValue() {
    return elmValue;
  }

  /**
   * Sets the elmValue.
   * 
   * @param elmValue the elmValue to set
   */
  public void setElmValue(ElementValue elmValue) {
    this.elmValue = elmValue;
  }

}
