/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website : http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 */

package br.ufmg.dees.insane.model.femmodel.generalvalue;

import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Hexahedral;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackErrorEstimation;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.VolumeGaussPoint;
import br.ufmg.dees.insane.util.values.PointValue;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * A class to obtain the equivalent nodal values associated with a dual value
 * prescribed in an element.
 * 
 * @author Felício Barros, Phillipe Alves, Roque Pitangueira
 * @since May 2011
 * @see Element
 * @see ElementValue
 */
public abstract class EquivalentNodalGeneralValue {

  private Element element;
  private ElementValue elmValue;

  /**
   * The Constructor.
   * 
   * @param element The element that contains the prescribed dual value
   * @param value The dual value prescribed in the element
   */
  public EquivalentNodalGeneralValue(Element element, ElementValue value) {
    this.element = element;
    this.elmValue = value;
  }

  /**
   * Obtains the equivalent nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  public IVector getEquivalentNodalValues() {

    IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    feq.zero();

    IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) this.elmValue.getShape()).getIntegrationPointsNaturalCoords();
    IVector integrationPointsWeights = ((NaturalCoordsShape) this.elmValue.getShape()).getIntegrationPointsWeights();

    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = getParentElementNaturalCoords(naturalCoords); // natural
                                                                   // coordinates
                                                                   // in the
                                                                   // parent
                                                                   // element
                                                                   // system

      IMatrix n = this.getStateVariableFunctionMatrix(rst);

      IVector value = this.getValueVector(naturalCoords); // Value vector as an
                                                          // interpolation of
                                                          // the
                                                          // value function

      double j = this.getTransformationFactor(naturalCoords); // The
                                                              // transformation
                                                              // factor between
                                                              // global and
                                                              // value natural
                                                              // system

      if (element.getAnalysisModel() instanceof Axisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }
      n.transpose();
      IVector feqi = n.mul(value);
      feqi.scale(integrationPointsWeights.getElement(i) * (j));
      feq.add(feqi); // adds the contribution of each Gauss point
    }
    return feq;
  }

  /**
   * Obtains the equivalent nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  public IVector getGFemEquivalentNodalValues() {

    IVector feq;
    if (((GFemElement) this.element).isStep3()) {
      feq = new IVector(((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT")).getNumberOfDegreesOfFreedom());
    } else {
      feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    }

    // IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    feq.zero();
    // int problemDimension = element.getNode(0).getDofLables().getSize();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      nrowns = 1;
      ncol = iO;
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      nrowns = 3;
      ncol = iO;
    }

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      IntegrationPoint ip = new GaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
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

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Triangular)) {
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

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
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

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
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

    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = getParentElementNaturalCoords(naturalCoords); // natural
                                                                   // coordinates
                                                                   // in the
                                                                   // parent
                                                                   // element
                                                                   // system

      IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

      double j = this.getTransformationFactor(naturalCoords); // The
                                                              // transformation
                                                              // factor between
                                                              // global and
                                                              // value natural
                                                              // system

      if (element.getAnalysisModel() instanceof Axisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }
      if (this.element instanceof Tetrahedral) {
        j = j / 6;
      }

      IVector value = this.getValueVector(naturalCoords); // Value vector as an
                                                          // interpolation of
                                                          // the
                                                          // value function

      n.transpose();
      IVector feqi = n.mul(value);
      feqi.scale(integrationPointsWeights.getElement(i) * (j));
      feq.add(feqi); // adds the contribution of each Gauss point
    }
    return feq;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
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

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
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

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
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

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Triangular)) {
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

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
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

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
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

    ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>) ((GFemElement) this.element).getElementValues("BOUNDARY_INFORMATION"));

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

          // A-transforma coordenadas locais do elemento local em coordenadas
          // globais

          // 1-pega o shape original(vai ser util para o calculo da
          // transferencia de informacoes
          // entre coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais
          // do elemento global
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);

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
          feq.add(feqi); // adds the contribution of each Gauss point for this
                         // edge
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

          // A-transforma coordenadas locais do elemento local em coordenadas
          // globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais
          // do elemento global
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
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
          feq.add(feqi); // adds the contribution of each Gauss point for this
                         // edge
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

          // A-transforma coordenadas locais do elemento local em coordenadas
          // globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais
          // do elemento global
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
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
          feq.add(feqi); // adds the contribution of each Gauss point for this
                         // edge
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

          // A-transforma coordenadas locais do elemento local em coordenadas
          // globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais
          // do elemento global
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // vari�vel no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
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
          feq.add(feqi); // adds the contribution of each Gauss point for this
                         // edge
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
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
          // finish point

          // A-transforma coordenadas locais do elemento local em coordenadas
          // globais

          // 1-pega o shape original(vai ser util para o calculo da
          // transferencia de informacoes
          // entre coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);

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
          feq.add(feqi); // adds the contribution of each Gauss point for this
                         // edge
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
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
          // finish point

          // A-transforma coordenadas locais do elemento local em coordenadas
          // globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais
          // do elemento global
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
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
          feq.add(feqi); // adds the contribution of each Gauss point for this
                         // edge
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
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
          // finish point

          // A-transforma coordenadas locais do elemento local em
          // coordenadas globais

          // 1-pega o shape original
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais
          // do elemento global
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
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
          feq.add(feqi); // adds the contribution of each Gauss point for this
                         // edge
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
   * Obtains the Equivalent nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IVector getGFemEquivalentNodalValuesFromElement3() {

    GFemElement fatherElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));

    IVector feq = new IVector(fatherElement.getNumberOfDegreesOfFreedom());
    feq.zero();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      nrowns = 1;
      ncol = iO;
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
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

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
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

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Triangular)) {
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

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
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

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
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

    // ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>)
    // ((GFemElement)this.element).getElementValues("BOUNDARY_INFORMATION"));

    ArrayList<Integer> boundaryInfo3 = new ArrayList<Integer>();
    if (this.element.getLabel().equalsIgnoreCase("E5")) {
      boundaryInfo3.add(3);
      boundaryInfo3.add(3);
      boundaryInfo3.add(3);
      boundaryInfo3.add(3);
    } else {
      boundaryInfo3 = ((ArrayList<Integer>) ((GFemElement) this.element).getElementValues("BOUNDARY_INFORMATION"));
    }

    if (boundaryInfo3.get(0) == 3) {
      // first edge
      IVector feq1 = new IVector(fatherElement.getNumberOfDegreesOfFreedom());
      feq1.zero();
      for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
        double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

        double[] rst = new double[2];
        rst[0] = naturalCoords[0];
        rst[1] = -1;

        // deslocamentos nodais do elemento filho
        double[] nodalDisplacementOnDouble = this.element.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        // multiplica o N do elemento filho pelo deslocamento nodal, utilizando
        // variável no N o
        // ponto encontrado acima
        // Shape sonShape = this.element.getShape();
        // IMatrix shapeFunction = ((EnrichedShape)
        // sonShape).getShapeFunction(rst, this.element);

        // dissimulation for take shape with localElementPU
        fatherElement.setElementValues(GFemElement.STEP_GL, 2);
        IMatrix shapeFunction = ((EnrichedShape) this.element.getShape()).getShapeFunction(rst, this.element);
        fatherElement.setElementValues(GFemElement.STEP_GL, 3);
        // end dissimulation

        // encontra o deslocamento no ponto de gauss
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

        IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
        IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
        double j = p0.distance(p1) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        n.transpose();
        IVector feqi = n.mul(displacementOnPoint);
        feqi.scale(integrationPointsWeights.getElement(i) * (j));
        feq.add(feqi); // adds the contribution of each Gauss point for this
                       // edge
        feq1.add(feqi);
      }
    }
    if (boundaryInfo3.get(1) == 3) {
      // first edge
      IVector feq1 = new IVector(fatherElement.getNumberOfDegreesOfFreedom());
      feq1.zero();
      for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
        double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

        double[] rst = new double[2];
        rst[0] = 1;
        rst[1] = naturalCoords[0];

        // deslocamentos nodais do elemento filho
        double[] nodalDisplacementOnDouble = this.element.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        // multiplica o N do elemento filho pelo deslocamento nodal, utilizando
        // variável no N o
        // ponto encontrado acima
        // Shape sonShape = this.element.getShape();
        // IMatrix shapeFunction = ((EnrichedShape)
        // sonShape).getShapeFunction(rst, this.element);

        // dissimulation for take shape with localElementPU
        fatherElement.setElementValues(GFemElement.STEP_GL, 2);
        IMatrix shapeFunction = ((EnrichedShape) this.element.getShape()).getShapeFunction(rst, this.element);
        fatherElement.setElementValues(GFemElement.STEP_GL, 3);
        // end dissimulation

        // encontra o deslocamento no ponto de gauss
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

        IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
        IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
        double j = p1.distance(p2) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        n.transpose();
        IVector feqi = n.mul(displacementOnPoint);
        feqi.scale(integrationPointsWeights.getElement(i) * (j));
        feq.add(feqi); // adds the contribution of each Gauss point for this
                       // edge
        feq1.add(feqi);
      }
    }
    if (boundaryInfo3.get(2) == 3) {
      // first edge
      IVector feq1 = new IVector(fatherElement.getNumberOfDegreesOfFreedom());
      feq1.zero();
      for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
        double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

        double[] rst = new double[2];
        rst[0] = naturalCoords[0];
        rst[1] = 1;

        // deslocamentos nodais do elemento filho
        double[] nodalDisplacementOnDouble = this.element.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        // multiplica o N do elemento filho pelo deslocamento nodal, utilizando
        // variável no N o
        // ponto encontrado acima
        // Shape sonShape = this.element.getShape();
        // IMatrix shapeFunction = ((EnrichedShape)
        // sonShape).getShapeFunction(rst, this.element);

        // dissimulation for take shape with localElementPU
        fatherElement.setElementValues(GFemElement.STEP_GL, 2);
        IMatrix shapeFunction = ((EnrichedShape) this.element.getShape()).getShapeFunction(rst, this.element);
        fatherElement.setElementValues(GFemElement.STEP_GL, 3);
        // end dissimulation

        // encontra o deslocamento no ponto de gauss
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

        IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
        IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
        double j = p2.distance(p3) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        n.transpose();
        IVector feqi = n.mul(displacementOnPoint);
        feqi.scale(integrationPointsWeights.getElement(i) * (j));
        feq.add(feqi); // adds the contribution of each Gauss point for
        // this edge
        feq1.add(feqi);
      }
    }
    if (boundaryInfo3.get(3) == 3) {
      // first edge
      IVector feq1 = new IVector(fatherElement.getNumberOfDegreesOfFreedom());
      feq1.zero();
      for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
        double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

        double[] rst = new double[2];
        rst[0] = -1;
        rst[1] = naturalCoords[0];

        // deslocamentos nodais do elemento filho
        double[] nodalDisplacementOnDouble = this.element.getStateVariables();
        IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
        for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
          nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
          nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
        }

        // multiplica o N do elemento filho pelo deslocamento nodal, utilizando
        // variável no N o
        // ponto encontrado acima
        // Shape sonShape = this.element.getShape();
        // IMatrix shapeFunction = ((EnrichedShape)
        // sonShape).getShapeFunction(rst, this.element);

        // dissimulation for take shape with localElementPU
        fatherElement.setElementValues(GFemElement.STEP_GL, 2);
        IMatrix shapeFunction = ((EnrichedShape) this.element.getShape()).getShapeFunction(rst, this.element);
        fatherElement.setElementValues(GFemElement.STEP_GL, 3);
        // end dissimulation

        // encontra o deslocamento no ponto de gauss
        IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

        IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
        IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
        double j = p3.distance(p0) / 2;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

        n.transpose();
        IVector feqi = n.mul(displacementOnPoint);
        feqi.scale(integrationPointsWeights.getElement(i) * (j));
        feq.add(feqi); // adds the contribution of each Gauss point for
        // this edge
        feq1.add(feqi);
      }
    }

    return feq;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IMatrix getCauchyIntegralKappaCalculation() {

    int nrow_matrix = 4;
    int ncolum_matrix = 0;

    int sizelocal = ((GFemElement) this.element).getNumberOfDegreesOfFreedom();
    GFemElement masterElement_1 = ((GFemElement) element.getElementValues("GLOBAL_ELEMENT"));
    int sizeglobal = masterElement_1.getNumberOfDegreesOfFreedom();

    if (sizeglobal > sizelocal) {
      ncolum_matrix = sizeglobal;
    } else {
      ncolum_matrix = sizelocal;
    }
    IMatrix feq_mt_md = new IMatrix(nrow_matrix, ncolum_matrix);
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

    ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>) ((GFemElement) this.element).getElementValues("BOUNDARY_INFORMATION"));

    // If Quadrilateral
    if (boundaryInfo.size() == 4) {
      if (boundaryInfo.get(0) == 5) {

        // first edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = naturalCoords[0];
          rst[1] = -1;

          // A-transforma coordenadas locais do elemento local em coordenadas
          // globais

          // 1-pega o shape original(vai ser util para o calculo da
          // transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais
          // do elemento global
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
          // displacementOnPoint.scale(kappa);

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

          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi_t = n.mul(traction);
          IVector feqi_d = n.mul(displacementOnPoint);
          feqi_t.scale(integrationPointsWeights.getElement(i) * (j));
          feqi_d.scale(integrationPointsWeights.getElement(i) * (j));
          for (int c = 0; c < feqi_t.getSize(); c++) {
            feq_mt_md.addElement(0, c, feqi_t.getElement(c));
            feq_mt_md.addElement(1, c, feqi_d.getElement(c));
          }

          // Calculating MT
          IVector mti = new IVector(masterElement.getNumberOfDegreesOfFreedom());
          double tx = traction.getElement(0);
          double ty = traction.getElement(1);

          IVector nx = shapeFunction.getRowInVectorForm(0);
          nx.scale(tx);

          IVector ny = shapeFunction.getRowInVectorForm(1);
          ny.scale(ty);

          int bx = 0;
          int by = 1;

          for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

            if (a % 2 == 0) {
              if (a == 0) {
                mti.addElement(a, nx.getElement(a));
              } else {
                bx++;
                mti.addElement(a, nx.getElement(a - bx));
              }
            } else {
              if (a == 1) {
                mti.addElement(a, ny.getElement(a - 1));
              } else {
                by++;
                mti.addElement(a, ny.getElement(a - by));
              }
            }
          }

          mti.scale(integrationPointsWeights.getElement(i) * (j));
          for (int c = 0; c < mti.getSize(); c++) {
            feq_mt_md.addElement(2, c, mti.getElement(c));
          }

          // Calculating MD
          IVector mdi = new IVector(masterElement.getNumberOfDegreesOfFreedom());
          double ux = displacementOnPoint.getElement(0);
          double uy = displacementOnPoint.getElement(1);

          IVector nx_ = shapeFunction.getRowInVectorForm(0);
          nx_.scale(ux);

          IVector ny_ = shapeFunction.getRowInVectorForm(1);
          ny_.scale(uy);

          int cx = 0;
          int cy = 1;

          for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

            if (a % 2 == 0) {
              if (a == 0) {
                mdi.addElement(a, nx_.getElement(a));
              } else {
                cx++;
                mdi.addElement(a, nx_.getElement(a - cx));
              }
            } else {
              if (a == 1) {
                mdi.addElement(a, ny_.getElement(a - 1));
              } else {
                cy++;
                mdi.addElement(a, ny_.getElement(a - cy));
              }
            }
          }

          mdi.scale(integrationPointsWeights.getElement(i) * (j));
          for (int c = 0; c < mdi.getSize(); c++) {
            feq_mt_md.addElement(3, c, mdi.getElement(c));
          }

        }
      }

      if (boundaryInfo.get(1) == 5) {

        // second edge
        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          double[] rst = new double[2];
          rst[0] = 1;
          rst[1] = naturalCoords[0];

          // A-transforma coordenadas locais do elemento local em coordenadas
          // globais

          // 1-pega o shape original(vai ser util para o calculo da
          // transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais
          // do elemento global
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p1.getX() - p2.getX());
          // directionVector.setElement(1, p1.getY() - p2.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, 1);
          directionVector.setElement(1, 0);
          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi_t = n.mul(traction);
          IVector feqi_d = n.mul(displacementOnPoint);
          feqi_t.scale(integrationPointsWeights.getElement(i) * (j));
          feqi_d.scale(integrationPointsWeights.getElement(i) * (j));
          for (int c = 0; c < feqi_t.getSize(); c++) {
            feq_mt_md.addElement(0, c, feqi_t.getElement(c));
            feq_mt_md.addElement(1, c, feqi_d.getElement(c));
          }

          // Calculating MT
          IVector mti = new IVector(masterElement.getNumberOfDegreesOfFreedom());
          double tx = traction.getElement(0);
          double ty = traction.getElement(1);

          IVector nx = shapeFunction.getRowInVectorForm(0);
          nx.scale(tx);

          IVector ny = shapeFunction.getRowInVectorForm(1);
          ny.scale(ty);

          int bx = 0;
          int by = 1;

          for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

            if (a % 2 == 0) {
              if (a == 0) {
                mti.addElement(a, nx.getElement(a));
              } else {
                bx++;
                mti.addElement(a, nx.getElement(a - bx));
              }
            } else {
              if (a == 1) {
                mti.addElement(a, ny.getElement(a - 1));
              } else {
                by++;
                mti.addElement(a, ny.getElement(a - by));
              }
            }
          }

          mti.scale(integrationPointsWeights.getElement(i) * (j));
          for (int c = 0; c < mti.getSize(); c++) {
            feq_mt_md.addElement(2, c, mti.getElement(c));
          }

          // Calculating MD
          IVector mdi = new IVector(masterElement.getNumberOfDegreesOfFreedom());
          double ux = displacementOnPoint.getElement(0);
          double uy = displacementOnPoint.getElement(1);

          IVector nx_ = shapeFunction.getRowInVectorForm(0);
          nx_.scale(ux);

          IVector ny_ = shapeFunction.getRowInVectorForm(1);
          ny_.scale(uy);

          int cx = 0;
          int cy = 1;

          for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

            if (a % 2 == 0) {
              if (a == 0) {
                mdi.addElement(a, nx_.getElement(a));
              } else {
                cx++;
                mdi.addElement(a, nx_.getElement(a - cx));
              }
            } else {
              if (a == 1) {
                mdi.addElement(a, ny_.getElement(a - 1));
              } else {
                cy++;
                mdi.addElement(a, ny_.getElement(a - cy));
              }
            }
          }

          mdi.scale(integrationPointsWeights.getElement(i) * (j));
          for (int c = 0; c < mdi.getSize(); c++) {
            feq_mt_md.addElement(3, c, mdi.getElement(c));
          }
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

          // A-transforma coordenadas locais do elemento local em coordenadas
          // globais

          // 1-pega o shape original(vai ser util para o calculo da
          // transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais
          // do elemento global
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p2.getX() - p3.getX());
          // directionVector.setElement(1, p2.getY() - p3.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, 0);
          directionVector.setElement(1, 1);
          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi_t = n.mul(traction);
          IVector feqi_d = n.mul(displacementOnPoint);
          feqi_t.scale(integrationPointsWeights.getElement(i) * (j));
          feqi_d.scale(integrationPointsWeights.getElement(i) * (j));
          for (int c = 0; c < feqi_t.getSize(); c++) {
            feq_mt_md.addElement(0, c, feqi_t.getElement(c));
            feq_mt_md.addElement(1, c, feqi_d.getElement(c));
          }

          // Calculating MT
          IVector mti = new IVector(masterElement.getNumberOfDegreesOfFreedom());
          double tx = traction.getElement(0);
          double ty = traction.getElement(1);

          IVector nx = shapeFunction.getRowInVectorForm(0);
          nx.scale(tx);

          IVector ny = shapeFunction.getRowInVectorForm(1);
          ny.scale(ty);

          int bx = 0;
          int by = 1;

          for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

            if (a % 2 == 0) {
              if (a == 0) {
                mti.addElement(a, nx.getElement(a));
              } else {
                bx++;
                mti.addElement(a, nx.getElement(a - bx));
              }
            } else {
              if (a == 1) {
                mti.addElement(a, ny.getElement(a - 1));
              } else {
                by++;
                mti.addElement(a, ny.getElement(a - by));
              }
            }
          }

          mti.scale(integrationPointsWeights.getElement(i) * (j));
          for (int c = 0; c < mti.getSize(); c++) {
            feq_mt_md.addElement(2, c, mti.getElement(c));
          }

          // Calculating MD
          IVector mdi = new IVector(masterElement.getNumberOfDegreesOfFreedom());
          double ux = displacementOnPoint.getElement(0);
          double uy = displacementOnPoint.getElement(1);

          IVector nx_ = shapeFunction.getRowInVectorForm(0);
          nx_.scale(ux);

          IVector ny_ = shapeFunction.getRowInVectorForm(1);
          ny_.scale(uy);

          int cx = 0;
          int cy = 1;

          for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

            if (a % 2 == 0) {
              if (a == 0) {
                mdi.addElement(a, nx_.getElement(a));
              } else {
                cx++;
                mdi.addElement(a, nx_.getElement(a - cx));
              }
            } else {
              if (a == 1) {
                mdi.addElement(a, ny_.getElement(a - 1));
              } else {
                cy++;
                mdi.addElement(a, ny_.getElement(a - cy));
              }
            }
          }

          mdi.scale(integrationPointsWeights.getElement(i) * (j));
          for (int c = 0; c < mdi.getSize(); c++) {
            feq_mt_md.addElement(3, c, mdi.getElement(c));
          }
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

          // A-transforma coordenadas locais do elemento local em coordenadas
          // globais

          // 1-pega o shape original(vai ser util para o calculo da
          // transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais
          // do elemento global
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

          // displacementOnPoint.scale(kappa);

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p0.getX() - p3.getX());
          // directionVector.setElement(1, p0.getY() - p3.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, -1);
          directionVector.setElement(1, 0);
          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(3).getPoint();
          double j = p3.distance(p0) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi_t = n.mul(traction);
          IVector feqi_d = n.mul(displacementOnPoint);
          feqi_t.scale(integrationPointsWeights.getElement(i) * (j));
          feqi_d.scale(integrationPointsWeights.getElement(i) * (j));
          for (int c = 0; c < feqi_t.getSize(); c++) {
            feq_mt_md.addElement(0, c, feqi_t.getElement(c));
            feq_mt_md.addElement(1, c, feqi_d.getElement(c));
          }
          // store the contribution of each Gauss point for this edge to line 0
          // in the matrix or sums with the
          // existing values at each node

          // Calculating MT
          IVector mti = new IVector(masterElement.getNumberOfDegreesOfFreedom());
          double tx = traction.getElement(0);
          double ty = traction.getElement(1);

          IVector nx = shapeFunction.getRowInVectorForm(0);
          nx.scale(tx);

          IVector ny = shapeFunction.getRowInVectorForm(1);
          ny.scale(ty);

          int bx = 0;
          int by = 1;

          for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

            if (a % 2 == 0) {
              if (a == 0) {
                mti.addElement(a, nx.getElement(a));
              } else {
                bx++;
                mti.addElement(a, nx.getElement(a - bx));
              }
            } else {
              if (a == 1) {
                mti.addElement(a, ny.getElement(a - 1));
              } else {
                by++;
                mti.addElement(a, ny.getElement(a - by));
              }
            }
          }

          mti.scale(integrationPointsWeights.getElement(i) * (j));
          for (int c = 0; c < mti.getSize(); c++) {
            feq_mt_md.addElement(2, c, mti.getElement(c));
          }

          // Calculating MD
          IVector mdi = new IVector(masterElement.getNumberOfDegreesOfFreedom());
          double ux = displacementOnPoint.getElement(0);
          double uy = displacementOnPoint.getElement(1);

          IVector nx_ = shapeFunction.getRowInVectorForm(0);
          nx_.scale(ux);

          IVector ny_ = shapeFunction.getRowInVectorForm(1);
          ny_.scale(uy);

          int cx = 0;
          int cy = 1;

          for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

            if (a % 2 == 0) {
              if (a == 0) {
                mdi.addElement(a, nx_.getElement(a));
              } else {
                cx++;
                mdi.addElement(a, nx_.getElement(a - cx));
              }
            } else {
              if (a == 1) {
                mdi.addElement(a, ny_.getElement(a - 1));
              } else {
                cy++;
                mdi.addElement(a, ny_.getElement(a - cy));
              }
            }
          }

          mdi.scale(integrationPointsWeights.getElement(i) * (j));
          for (int c = 0; c < mdi.getSize(); c++) {
            feq_mt_md.addElement(3, c, mdi.getElement(c));
          }
        }

      }
      // If Triangular
      else if (boundaryInfo.size() == 3) {
        if (boundaryInfo.get(0) == 5) {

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
            double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
            // 1-pega o shape original(vai ser util para o calculo da
            // transferencia de informacoes
            // entre
            // coordenadas globais e locais)
            Shape localShape = this.element.getShape().getOriginalShape();

            // 2-paga coordenadas nodais
            IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

            // 3-calcula o valor em coordenadas globais as coordenadas do ponto
            // de gauss
            IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
            IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
            glCoordFromLocalElemOld.mult(femShapeFunction, cN);

            IVector glCoordFromLocalElem = new IVector(3);
            for (int a = 0; a < 2; a++) {
              glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
            }
            glCoordFromLocalElem.setElement(2, 0);

            // B-pega essas coordenadas globais e transforma em coordenadas
            // locais do elemento global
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

            // multiplica o N do elemento pelo deslocamento nodal, utilizando
            // variável no N o ponto
            // encontrado acima
            Shape masterShape = masterElement.getShape();
            // IMatrix cartesianNodalCoordsMatrix =
            // masterElement.getLocalCartesianNodalCoordsMatrix();
            IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
            IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

            // displacementOnPoint.scale(kappa);

            // C-calculing traction
            // IVector directionVector = new IVector(2);
            // directionVector.setElement(0, p0.getX() - p3.getX());
            // directionVector.setElement(1, p0.getY() - p3.getY());
            IVector directionVector = new IVector(2);
            directionVector.setElement(0, -1);
            directionVector.setElement(1, 0);
            IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

            IPoint3d p0T = this.element.getIncidence().get(0).getPoint();
            IPoint3d p1T = this.element.getIncidence().get(1).getPoint();
            double j = p0T.distance(p1T) / 2;

            IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

            n.transpose();
            IVector feqi_t = n.mul(traction);
            IVector feqi_d = n.mul(displacementOnPoint);
            feqi_t.scale(integrationPointsWeights.getElement(i) * (j));
            feqi_d.scale(integrationPointsWeights.getElement(i) * (j));
            for (int c = 0; c < feqi_t.getSize(); c++) {
              feq_mt_md.addElement(0, c, feqi_t.getElement(c));
              feq_mt_md.addElement(1, c, feqi_d.getElement(c));
            }

            // Calculating MT
            IVector mti = new IVector(masterElement.getNumberOfDegreesOfFreedom());
            double tx = traction.getElement(0);
            double ty = traction.getElement(1);

            IVector nx = shapeFunction.getRowInVectorForm(0);
            nx.scale(tx);

            IVector ny = shapeFunction.getRowInVectorForm(1);
            ny.scale(ty);

            int bx = 0;
            int by = 1;

            for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

              if (a % 2 == 0) {
                if (a == 0) {
                  mti.addElement(a, nx.getElement(a));
                } else {
                  bx++;
                  mti.addElement(a, nx.getElement(a - bx));
                }
              } else {
                if (a == 1) {
                  mti.addElement(a, ny.getElement(a - 1));
                } else {
                  by++;
                  mti.addElement(a, ny.getElement(a - by));
                }
              }
            }

            mti.scale(integrationPointsWeights.getElement(i) * (j));
            for (int c = 0; c < mti.getSize(); c++) {
              feq_mt_md.addElement(2, c, mti.getElement(c));
            }

            // Calculating MD
            IVector mdi = new IVector(masterElement.getNumberOfDegreesOfFreedom());
            double ux = displacementOnPoint.getElement(0);
            double uy = displacementOnPoint.getElement(1);

            IVector nx_ = shapeFunction.getRowInVectorForm(0);
            nx_.scale(ux);

            IVector ny_ = shapeFunction.getRowInVectorForm(1);
            ny_.scale(uy);

            int cx = 0;
            int cy = 1;

            for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

              if (a % 2 == 0) {
                if (a == 0) {
                  mdi.addElement(a, nx_.getElement(a));
                } else {
                  cx++;
                  mdi.addElement(a, nx_.getElement(a - cx));
                }
              } else {
                if (a == 1) {
                  mdi.addElement(a, ny_.getElement(a - 1));
                } else {
                  cy++;
                  mdi.addElement(a, ny_.getElement(a - cy));
                }
              }
            }

            mdi.scale(integrationPointsWeights.getElement(i) * (j));
            for (int c = 0; c < mdi.getSize(); c++) {
              feq_mt_md.addElement(3, c, mdi.getElement(c));
            }
          }
        }

        if (boundaryInfo.get(1) == 5) {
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
            double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();

            // coordenadas globais e locais)
            Shape localShape = this.element.getShape().getOriginalShape();

            // 2-paga coordenadas nodais
            IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

            // 3-calcula o valor em coordenadas globais as coordenadas do ponto
            // de gauss
            IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
            IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
            glCoordFromLocalElemOld.mult(femShapeFunction, cN);

            IVector glCoordFromLocalElem = new IVector(3);
            for (int a = 0; a < 2; a++) {
              glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
            }
            glCoordFromLocalElem.setElement(2, 0);

            // B-pega essas coordenadas globais e transforma em coordenadas
            // locais do elemento global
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

            // multiplica o N do elemento pelo deslocamento nodal, utilizando
            // variável no N o ponto
            // encontrado acima
            Shape masterShape = masterElement.getShape();
            // IMatrix cartesianNodalCoordsMatrix =
            // masterElement.getLocalCartesianNodalCoordsMatrix();
            IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
            IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

            // displacementOnPoint.scale(kappa);

            // C-calculing traction
            // IVector directionVector = new IVector(2);
            // directionVector.setElement(0, p0.getX() - p3.getX());
            // directionVector.setElement(1, p0.getY() - p3.getY());
            IVector directionVector = new IVector(2);
            directionVector.setElement(0, -1);
            directionVector.setElement(1, 0);
            IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

            IPoint3d p1T = this.element.getIncidence().get(1).getPoint();
            IPoint3d p2T = this.element.getIncidence().get(2).getPoint();
            double j = p1T.distance(p2T) / 2;

            IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

            n.transpose();
            IVector feqi_t = n.mul(traction);
            IVector feqi_d = n.mul(displacementOnPoint);
            feqi_t.scale(integrationPointsWeights.getElement(i) * (j));
            feqi_d.scale(integrationPointsWeights.getElement(i) * (j));
            for (int c = 0; c < feqi_t.getSize(); c++) {
              feq_mt_md.addElement(0, c, feqi_t.getElement(c));
              feq_mt_md.addElement(1, c, feqi_d.getElement(c));
            }
            // Calculating MT
            IVector mti = new IVector(masterElement.getNumberOfDegreesOfFreedom());
            double tx = traction.getElement(0);
            double ty = traction.getElement(1);

            IVector nx = shapeFunction.getRowInVectorForm(0);
            nx.scale(tx);

            IVector ny = shapeFunction.getRowInVectorForm(1);
            ny.scale(ty);

            int bx = 0;
            int by = 1;

            for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

              if (a % 2 == 0) {
                if (a == 0) {
                  mti.addElement(a, nx.getElement(a));
                } else {
                  bx++;
                  mti.addElement(a, nx.getElement(a - bx));
                }
              } else {
                if (a == 1) {
                  mti.addElement(a, ny.getElement(a - 1));
                } else {
                  by++;
                  mti.addElement(a, ny.getElement(a - by));
                }
              }
            }

            mti.scale(integrationPointsWeights.getElement(i) * (j));
            for (int c = 0; c < mti.getSize(); c++) {
              feq_mt_md.addElement(2, c, mti.getElement(c));
            }

            // Calculating MD
            IVector mdi = new IVector(masterElement.getNumberOfDegreesOfFreedom());
            double ux = displacementOnPoint.getElement(0);
            double uy = displacementOnPoint.getElement(1);

            IVector nx_ = shapeFunction.getRowInVectorForm(0);
            nx_.scale(ux);

            IVector ny_ = shapeFunction.getRowInVectorForm(1);
            ny_.scale(uy);

            int cx = 0;
            int cy = 1;

            for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

              if (a % 2 == 0) {
                if (a == 0) {
                  mdi.addElement(a, nx_.getElement(a));
                } else {
                  cx++;
                  mdi.addElement(a, nx_.getElement(a - cx));
                }
              } else {
                if (a == 1) {
                  mdi.addElement(a, ny_.getElement(a - 1));
                } else {
                  cy++;
                  mdi.addElement(a, ny_.getElement(a - cy));
                }
              }
            }

            mdi.scale(integrationPointsWeights.getElement(i) * (j));
            for (int c = 0; c < mdi.getSize(); c++) {
              feq_mt_md.addElement(3, c, mdi.getElement(c));
            }
          }
        }

        if (boundaryInfo.get(2) == 5) {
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
            double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
            // finish point
            Shape localShape = this.element.getShape().getOriginalShape();

            // 2-paga coordenadas nodais
            IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

            // 3-calcula o valor em coordenadas globais as coordenadas do ponto
            // de gauss
            IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
            IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
            glCoordFromLocalElemOld.mult(femShapeFunction, cN);

            IVector glCoordFromLocalElem = new IVector(3);
            for (int a = 0; a < 2; a++) {
              glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
            }
            glCoordFromLocalElem.setElement(2, 0);

            // B-pega essas coordenadas globais e transforma em coordenadas
            // locais do elemento global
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

            // multiplica o N do elemento pelo deslocamento nodal, utilizando
            // variável no N o ponto
            // encontrado acima
            Shape masterShape = masterElement.getShape();
            // IMatrix cartesianNodalCoordsMatrix =
            // masterElement.getLocalCartesianNodalCoordsMatrix();
            IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
            IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);

            // displacementOnPoint.scale(kappa);

            // C-calculing traction
            // IVector directionVector = new IVector(2);
            // directionVector.setElement(0, p0.getX() - p3.getX());
            // directionVector.setElement(1, p0.getY() - p3.getY());
            IVector directionVector = new IVector(2);
            directionVector.setElement(0, -1);
            directionVector.setElement(1, 0);
            IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

            IPoint3d p0T = this.element.getIncidence().get(0).getPoint();
            IPoint3d p2T = this.element.getIncidence().get(2).getPoint();
            double j = p2T.distance(p0T) / 2;

            IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

            n.transpose();
            IVector feqi_t = n.mul(traction);
            IVector feqi_d = n.mul(displacementOnPoint);
            feqi_t.scale(integrationPointsWeights.getElement(i) * (j));
            feqi_d.scale(integrationPointsWeights.getElement(i) * (j));
            for (int c = 0; c < feqi_t.getSize(); c++) {
              feq_mt_md.addElement(0, c, feqi_t.getElement(c));
              feq_mt_md.addElement(1, c, feqi_d.getElement(c));
            }

            // Calculating MT
            IVector mti = new IVector(masterElement.getNumberOfDegreesOfFreedom());
            double tx = traction.getElement(0);
            double ty = traction.getElement(1);

            IVector nx = shapeFunction.getRowInVectorForm(0);
            nx.scale(tx);

            IVector ny = shapeFunction.getRowInVectorForm(1);
            ny.scale(ty);

            int bx = 0;
            int by = 1;

            for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

              if (a % 2 == 0) {
                if (a == 0) {
                  mti.addElement(a, nx.getElement(a));
                } else {
                  bx++;
                  mti.addElement(a, nx.getElement(a - bx));
                }
              } else {
                if (a == 1) {
                  mti.addElement(a, ny.getElement(a - 1));
                } else {
                  by++;
                  mti.addElement(a, ny.getElement(a - by));
                }
              }
            }

            mti.scale(integrationPointsWeights.getElement(i) * (j));
            for (int c = 0; c < mti.getSize(); c++) {
              feq_mt_md.addElement(2, c, mti.getElement(c));
            }

            // Calculating MD
            IVector mdi = new IVector(masterElement.getNumberOfDegreesOfFreedom());
            double ux = displacementOnPoint.getElement(0);
            double uy = displacementOnPoint.getElement(1);

            IVector nx_ = shapeFunction.getRowInVectorForm(0);
            nx_.scale(ux);

            IVector ny_ = shapeFunction.getRowInVectorForm(1);
            ny_.scale(uy);

            int cx = 0;
            int cy = 1;

            for (int a = 0; a < masterElement.getNumberOfDegreesOfFreedom(); a++) {

              if (a % 2 == 0) {
                if (a == 0) {
                  mdi.addElement(a, nx_.getElement(a));
                } else {
                  cx++;
                  mdi.addElement(a, nx_.getElement(a - cx));
                }
              } else {
                if (a == 1) {
                  mdi.addElement(a, ny_.getElement(a - 1));
                } else {
                  cy++;
                  mdi.addElement(a, ny_.getElement(a - cy));
                }
              }
            }

            mdi.scale(integrationPointsWeights.getElement(i) * (j));
            for (int c = 0; c < mdi.getSize(); c++) {
              feq_mt_md.addElement(3, c, mdi.getElement(c));
            }

          }
        }
      }
    }
    return feq_mt_md;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  public IMatrix getStiffnessMatrixPm() {

    IMatrix finalStiffnessMatrixPm;
    if (((GFemElement) this.element).isStep3()) {
      finalStiffnessMatrixPm = new IMatrix(((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT")).getNumberOfDegreesOfFreedom(),
          ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT")).getNumberOfDegreesOfFreedom());
    } else {
      finalStiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
    }

    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      nrowns = 1;
      ncol = iO;
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
      nrowns = 3;
      ncol = iO;
    }

    IMatrix ipMatrix = new IMatrix(nrowns, ncol);
    IVector weight = new IVector(ncol);

    if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      IntegrationPoint ip = new GaussPoint();
      for (int m = 0; m < (iO); m++) {
        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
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

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Triangular)) {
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

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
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

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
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

    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double j = this.getTransformationFactor(naturalCoords); // The
                                                              // transformation
                                                              // factor between
                                                              // global and
                                                              // value natural
                                                              // system

      if (element.getAnalysisModel() instanceof Axisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }

      if (this.element instanceof Tetrahedral) {
        j = j / 6;
      }

      // IMatrix stiffnessMatrixPM = new
      // IMatrix(this.element.getNumberOfDegreesOfFreedom(),
      // this.element.getNumberOfDegreesOfFreedom());

      IMatrix stiffnessMatrixPm;
      if (((GFemElement) this.element).isStep3()) {
        stiffnessMatrixPm = new IMatrix(((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT")).getNumberOfDegreesOfFreedom(),
            ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT")).getNumberOfDegreesOfFreedom());
      } else {
        stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
      }

      double[] rst = getParentElementNaturalCoords(naturalCoords); // natural
                                                                   // coordinates
                                                                   // in the
                                                                   // parent
                                                                   // element
                                                                   // system
      IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

      stiffnessMatrixPm.mulTransposeLeft(n, n);
      stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
      finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution of
                                                     // each Gauss point
    }
    return finalStiffnessMatrixPm;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IMatrix getStiffnessMatrixPmFromElement() {
    IMatrix finalStiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
    // int problemDimension = element.getNode(0).getDofLables().getSize();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
      nrowns = 1;
      ncol = iO;
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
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

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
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

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Triangular)) {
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

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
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

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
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

    ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>) ((GFemElement) this.element).getElementValues("BOUNDARY_INFORMATION"));

    if (boundaryInfo.size() == 4) {
      if (boundaryInfo.get(0) == 3) {
        // first edge
        IMatrix stf1 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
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

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the
                                                         // contribution of each
                                                         // Gauss
                                                         // point
          stf1.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a primeira face pm");
        // System.out.println(stf1);
      }

      if (boundaryInfo.get(1) == 3) {
        // second edge
        IMatrix stf2 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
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

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the
                                                         // contribution of each
                                                         // Gauss
                                                         // point
          stf2.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a segudna face pm");
        // System.out.println(stf2);
      }

      if (boundaryInfo.get(2) == 3) {
        // third edge
        IMatrix stf3 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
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

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the
                                                         // contribution of each
                                                         // Gauss
                                                         // point
          stf3.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a tesrceira face pm");
        // System.out.println(stf3);
      }

      if (boundaryInfo.get(3) == 3) {
        // forth edge
        IMatrix stf4 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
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

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the
                                                         // contribution of each
                                                         // Gauss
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
        IMatrix stf1 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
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
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the
                                                         // contribution of each
                                                         // Gauss
                                                         // point
          stf1.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a primeira face pm");
        // System.out.println(stf1);
      }

      if (boundaryInfo.get(1) == 3) {
        // second edge
        IMatrix stf2 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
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
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the
                                                         // contribution of each
                                                         // Gauss
                                                         // point
          stf2.add(stiffnessMatrixPm);
        }
        // System.out.println("Ai vai a segudna face pm");
        // System.out.println(stf2);
      }

      if (boundaryInfo.get(2) == 3) {
        // third edge
        IMatrix stf3 = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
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
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(0).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the
                                                         // contribution of each
                                                         // Gauss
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
   * Obtains the Equivalent nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IMatrix getStiffnessMatrixPmFromElementStep3() {

    Element fatherElement = (Element) this.element.getElementValues("GLOBAL_ELEMENT");

    IMatrix finalStiffnessMatrixPm = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(), fatherElement.getNumberOfDegreesOfFreedom());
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

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Triangular)) {
      nrowns = 2;
      ncol = iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
      nrowns = 3;
      ncol = iO * iO * iO;
    }
    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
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

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Quadrilateral))
        || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral))) {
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

    if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Triangular)) {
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

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Hexahedral)) {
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

    if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)) {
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

    // ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>)
    // ((GFemElement)this.element).getElementValues("BOUNDARY_INFORMATION"));

    ArrayList<Integer> boundaryInfo3 = new ArrayList<Integer>();
    if (this.element.getLabel().equalsIgnoreCase("E5")) {
      boundaryInfo3.add(3);
      boundaryInfo3.add(3);
      boundaryInfo3.add(3);
      boundaryInfo3.add(3);
    } else {
      boundaryInfo3 = ((ArrayList<Integer>) ((GFemElement) this.element).getElementValues("BOUNDARY_INFORMATION"));
    }

    if (boundaryInfo3.get(0) == 3) {
      // first edge
      IMatrix stf1 = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(), fatherElement.getNumberOfDegreesOfFreedom());
      stf1.setZero();
      for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
        double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

        double[] rst = new double[2];
        rst[0] = naturalCoords[0];
        rst[1] = -1;

        IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence()); // espero
                                                                                      // q
                                                                                      // identifique
                                                                                      // q
                                                                                      // esta
                                                                                      // na
                                                                                      // fase
                                                                                      // 3

        IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
        IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
        double j = p0.distance(p1) / 2;

        IMatrix stiffnessMatrixPm = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(), fatherElement.getNumberOfDegreesOfFreedom());
        stiffnessMatrixPm.mulTransposeLeft(n, n);
        stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
        finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution
                                                       // of each Gauss point
        stf1.add(stiffnessMatrixPm);
      }
      // System.out.println("Ai vai a primeira face pm");
      // System.out.println(stf1);
    }

    if (boundaryInfo3.get(1) == 3) {
      // second edge
      IMatrix stf2 = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(), fatherElement.getNumberOfDegreesOfFreedom());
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

        IMatrix stiffnessMatrixPm = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(), fatherElement.getNumberOfDegreesOfFreedom());
        stiffnessMatrixPm.mulTransposeLeft(n, n);
        stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
        finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution
                                                       // of each Gauss point
        stf2.add(stiffnessMatrixPm);
      }
      // System.out.println("Ai vai a segudna face pm");
      // System.out.println(stf2);
    }

    if (boundaryInfo3.get(2) == 3) {
      // third edge
      IMatrix stf3 = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(), fatherElement.getNumberOfDegreesOfFreedom());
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

        IMatrix stiffnessMatrixPm = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(), fatherElement.getNumberOfDegreesOfFreedom());
        stiffnessMatrixPm.mulTransposeLeft(n, n);
        stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
        finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution
                                                       // of each Gauss point
        stf3.add(stiffnessMatrixPm);
      }
      // System.out.println("Ai vai a tesrceira face pm");
      // System.out.println(stf3);
    }

    if (boundaryInfo3.get(3) == 3) {
      // forth edge
      IMatrix stf4 = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(), fatherElement.getNumberOfDegreesOfFreedom());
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

        IMatrix stiffnessMatrixPm = new IMatrix(fatherElement.getNumberOfDegreesOfFreedom(), fatherElement.getNumberOfDegreesOfFreedom());
        stiffnessMatrixPm.mulTransposeLeft(n, n);
        stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
        finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the contribution
                                                       // of each Gauss point
        stf4.add(stiffnessMatrixPm);
      }
      // System.out.println("Ai vai a quarta face pm");
      // System.out.println(stf4);
    }

    // System.out.println("Ai vai o do elemento");
    // System.out.println(finalStiffnessMatrixPM);

    return finalStiffnessMatrixPm;
  }

  /**
   * Obtains the Equivalent nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalent Nodal value
   */
  @SuppressWarnings("unchecked")
  public IMatrix getStiffnessMatrixCauchy() {
    IMatrix finalStiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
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

    ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>) ((GFemElement) this.element).getElementValues("BOUNDARY_INFORMATION"));

    // If Quadrilateral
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

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the
                                                         // contribution of each
                                                         // Gauss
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

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the
                                                         // contribution of each
                                                         // Gauss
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

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the
                                                         // contribution of each
                                                         // Gauss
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

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm); // adds the
                                                         // contribution of each
                                                         // Gauss
                                                         // point
        }
      }
    }
    // If Triangular
    else if (boundaryInfo.size() == 3) {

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
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p0 = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          double j = p0.distance(p1) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm);

        }
      } else if (boundaryInfo.get(1) == 5) {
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
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p1 = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          double j = p1.distance(p2) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm);

        }
      } else if (boundaryInfo.get(2) == 5) {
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
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
          // finish point

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          IPoint3d p2 = this.element.getIncidence().get(2).getPoint();
          IPoint3d p3 = this.element.getIncidence().get(0).getPoint();
          double j = p2.distance(p3) / 2;

          IMatrix stiffnessMatrixPm = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
          stiffnessMatrixPm.mulTransposeLeft(n, n);
          stiffnessMatrixPm.scale(integrationPointsWeights.getElement(i) * (j));
          finalStiffnessMatrixPm.add(stiffnessMatrixPm);

        }
      }
    }
    return finalStiffnessMatrixPm;
  }

  /**
   * Returns the transformation factor to the natural system and cartesian
   * system.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the transformation factor to the natural system and cartesian
   *         system.
   */
  public double getTransformationFactor(double[] naturalCoords) {
    return 1.0;
  }

  /**
   * Mounts the state variable function matrix.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the state variable function matrix
   */
  public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords) {
    IMatrix cN = null;
    IMatrix localDerivates = this.element.getShape().getDerivedShapeFunction(naturalCoords, cN);
    IVector shape = this.element.getShape().getShapeFunction(naturalCoords, cN);
    IMatrix n = this.element.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
    return n;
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
    // Attention!! Taking problem dimension from number of dof labels in the
    // first node from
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

    // IVector naturalCoordsInGlobalCoords =
    // this.element.getCartesianPointCoords(naturalCoords);
    IMatrix localDerivates = ((EnrichedShape) this.element.getShape()).getDerivedShapeFunction(naturalCoords, this.element);
    IMatrix shape = ((EnrichedShape) this.element.getShape()).getShapeFunction(naturalCoords, this.element);
    IMatrix n = this.element.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
    return n;
  }

  /**
   * Returns axisymetric factor.
   * 
   * @param naturalCoords natural coords
   * @return axisymetric factor
   */
  private double getAxisymmetricFactor(double[] naturalCoords) {
    int nValues = this.elmValue.getPointValuesList().size();
    IVector vectorX = new IVector(nValues);
    PointValue pf;
    ListIterator<PointValue> pointValues = this.elmValue.getPointValuesList().listIterator();
    int a = 0;
    while (pointValues.hasNext()) {
      pf = pointValues.next();
      vectorX.setElement(a, pf.getCoord().getX());
      a++;
    }

    IVector n = this.elmValue.getShape().getShapeFunction(naturalCoords, null);
    double x = n.dot(vectorX);
    return x;
  }

  /**
   * Mounts the dual variable vector using an interpolation function.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the dual variable vector using an interpolation function
   */
  private IVector getValueVector(double[] naturalCoords) {
    IVector valueFunction = (this.elmValue.getShape()).getShapeFunction(naturalCoords, null);
    int nvalues = valueFunction.getSize();

    // if ((Boolean)
    // this.element.getElementValues("VALUES_INTERPOLATION_FROM_ELEMENT")) {
    // IMatrix cartesianNodalCoordsMatrix =
    // this.element.getLocalCartesianNodalCoordsMatrix();
    // IVector natCoordsInGlobCoords =
    // this.element.getCartesianPointCoords(naturalCoords);
    // ArrayList<ElementNode> incidence = new ArrayList<ElementNode>();
    // incidence = this.element.getIncidence();
    // loadFunction = ((GFemElement)
    // this.element).getShape().getShapeFunction(naturalCoords,
    // natCoordsInGlobCoords, cartesianNodalCoordsMatrix, incidence);
    // nloads = loadFunction.getSize();
    // }

    int ngdl = this.element.getIncidence().get(0).getDofLables().getSize();
    IVector t = new IVector(ngdl);
    for (int i = 0; i < ngdl; i++) { // for all degrees of freedom (DOF)
      IVector tnodal = new IVector(nvalues); // for each DOF, stores the
      // values of all point
      // values
      ListIterator<PointValue> pfs = this.elmValue.getPointValuesList().listIterator();
      int k = 0;
      while (pfs.hasNext()) {
        PointValue pf;
        pf = pfs.next();
        tnodal.setElement(k, ((pf.getValues()).getDoublePointValue(i))); // for
                                                                         // all
                                                                         // point
                                                                         // values,
                                                                         // puts
                                                                         // in k
                                                                         // position
                                                                         // of
                                                                         // tNi
                                                                         // the
                                                                         // values
                                                                         // associated
                                                                         // with
                                                                         // DOF
                                                                         // i
        k++;
      }
      double ti = valueFunction.dot(tnodal);
      t.setElement(i, ti);
    }
    return t;
  }

  /**
   * Obtains the natural coordinates of a point in the parent element system.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the natural coordinates of a point in the parent element system
   */
  public double[] getParentElementNaturalCoords(double[] naturalCoords) {
    PointValue pf;
    IVector n = new IVector(this.elmValue.getPointValuesList().size());
    IVector xp = new IVector(this.elmValue.getPointValuesList().size());
    IVector yp = new IVector(this.elmValue.getPointValuesList().size());
    IVector zp = new IVector(this.elmValue.getPointValuesList().size());

    n.zero();
    n = (this.elmValue.getShape()).getShapeFunction(naturalCoords, null);
    ListIterator<PointValue> pfs = this.elmValue.getPointValuesList().listIterator();
    int i = 0;
    while (pfs.hasNext()) {
      pf = pfs.next();
      xp.setElement(i, ((pf.getCoord()).getX()));
      yp.setElement(i, ((pf.getCoord()).getY()));
      zp.setElement(i, ((pf.getCoord()).getZ()));
      i++;
    }
    double x = n.dot(xp);
    double y = n.dot(yp);
    double z = n.dot(zp);

    return this.element.getNaturalCoords(new IPoint3d(x, y, z)).getCoords();
  }

  @SuppressWarnings("unchecked")
  public IVector getCauchyIntegral() {

    IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    feq.zero();

    int nrowns = 0;
    int ncol = 0;

    // The integration order of the local element:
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

        // Getting the unidimensional coordinates that are equivalent to the
        // integration order of the local element:

        ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
      }

      // Getting the weights:
      for (int m = 0; m < (iO); m++) {
        weight.setElement(m, ip.getWeight(iO - 1, m));
      }
    }

    IMatrix integrationPointsNaturalCoords = ipMatrix;
    IVector integrationPointsWeights = weight;

    // The integers related with the boundary conditions transferring (see
    // setGlobalElementAndBoundaryInfo() in the class "LocalSetuperGfem")
    ArrayList<Integer> boundaryInfo = ((ArrayList<Integer>) ((GFemElement) this.element).getElementValues("BOUNDARY_INFORMATION"));

    // QUADRILATERAL ELEMENT
    if (boundaryInfo.size() == 4) {

      // Loop over the edges of the local element
      for (int countEdge = 0; countEdge < boundaryInfo.size(); countEdge++) {

        // Check whether the the boundary conditions are to be calculated:
        if (boundaryInfo.get(countEdge) == 5) {

          // Loop over the integration points of the local element
          for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {

            // The current integration point
            double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

            // Integration point of the line integral (to be defined)
            double[] edgeIntegrationPoint = new double[2];

            // Points to be used in the jacobian of the line integral
            IPoint3d p0 = new IPoint3d();
            IPoint3d p1 = new IPoint3d();

            if (countEdge == 0) {
              // The first edge
              edgeIntegrationPoint[0] = naturalCoords[0];
              edgeIntegrationPoint[1] = -1;

              p0 = this.element.getIncidence().get(0).getPoint();
              p1 = this.element.getIncidence().get(1).getPoint();

            } else if (countEdge == 1) {
              // The second edge
              edgeIntegrationPoint[0] = 1;
              edgeIntegrationPoint[1] = naturalCoords[0];

              p0 = this.element.getIncidence().get(1).getPoint();
              p1 = this.element.getIncidence().get(2).getPoint();

            } else if (countEdge == 2) {
              // The third edge
              edgeIntegrationPoint[0] = naturalCoords[0];
              edgeIntegrationPoint[1] = 1;

              p0 = this.element.getIncidence().get(2).getPoint();
              p1 = this.element.getIncidence().get(3).getPoint();

            } else if (countEdge == 3) {
              // The fourth edge
              edgeIntegrationPoint[0] = -1;
              edgeIntegrationPoint[1] = naturalCoords[0];

              p0 = this.element.getIncidence().get(3).getPoint();
              p1 = this.element.getIncidence().get(0).getPoint();

            }

            // The cartesian coordinates of the integration point:
            IVector cartesianCoords = this.element.getCartesianPointCoords(edgeIntegrationPoint);

            // The global element (father) of the local element:

            GFemElement globalElement = ((GFemElement) this.element.getElementValues(GFemElement.GLOBAL_ELEMENT));

            // The coordinates of the integration point in the global element's
            // parametric system:

            double[] naturalCoordsInGlobalElement = globalElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), 0.0)).getCoords();

            // 1) Calculating the displacements from the global element

            // The shape functions of the global element
            IMatrix globalElmShapeFunction = ((EnrichedShape) globalElement.getShape()).getShapeFunction(naturalCoordsInGlobalElement, globalElement);

            // An auxiliary matrix:
            IMatrix identity_Aux = new IMatrix(IMatrix.identity(3));

            // Nodal coordinates matrix of the global element:
            IMatrix cN = globalElement.getCartesianNodalCoordsMatrix();

            // Rearranging the shape functions:

            IMatrix shapeFunc = globalElement.getAnalysisModel().getStateVariablesOperator(identity_Aux, globalElmShapeFunction, cN);

            // The nodal displacements of the global element:
            IVector nodalDisplacementsGlobalElm = new IVector(globalElement.getStateVariables());

            // The global displacements in the integration point:
            IVector globalDisplacementOnPoint = shapeFunc.mul(nodalDisplacementsGlobalElm);

            // Multiplying the global displacements by the spring stiffness
            // Kappa:
            globalDisplacementOnPoint.scale((Double) this.element.getElementValues(GFemElement.KAPPA_PARAMETER));

            // 2) Calculating the traction vector from the global element

            // The outward normal vector:
            IVector normal = this.getNormal(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), 0.0), globalElement);

            // The traction vector (calculated with the global element
            // stresses):
            IVector stresses = new IVector(3);

            // Transferring the recovered stresses:
            if (((GFemElement) globalElement).isTransferRecovSolution()) {

              stresses = ((GFemElement) globalElement).getRecoveredStressesAtGaussPoint(naturalCoordsInGlobalElement, cartesianCoords);
            } else {
              // Transferring the standard stresses:
              try {
                stresses = globalElement.getPointDualInternalVariables(naturalCoordsInGlobalElement);
              } catch (Exception e) {
                e.printStackTrace();
              }
            }
            // Assembling the stress tensor at the integration point:

            IMatrix stressTensor = new IMatrix(2, 2);
            stressTensor.setElement(0, 0, stresses.getElement(0)); // sigma_xx
            stressTensor.setElement(0, 1, stresses.getElement(2)); // sigma_xy
            stressTensor.setElement(1, 0, stresses.getElement(2)); // sigma_xy
            stressTensor.setElement(1, 1, stresses.getElement(1)); // sigma_yy

            // Calculating the traction vector:

            IVector traction = stressTensor.mul(normal);

            // 3) Computing the equivalent nodal forces:

            // Jacobian of the line integral: L/2
            double j = (p0.distance(p1)) / 2.0;

            // The shape functions of the local element:
            IMatrix n = this.getStateVariableFunctionMatrix(edgeIntegrationPoint, this.element.getIncidence());
            n.transpose();

            // F_eq = N(local) * (traction + u (global)*kappa):
            IVector feqi = n.mul(traction.add2(globalDisplacementOnPoint));

            feqi.scale(integrationPointsWeights.getElement(i) * (j));
            feq.add(feqi); // adds the contribution of each Gauss point and edge

          }
        }

      }
    }

    // TRIANGULAR ELEMENT :
    // Not revised! GMF 27-01-21
    else if (boundaryInfo.size() == 3) {
      if (boundaryInfo.get(0) == 5) {

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

          Shape l2 = new L2();
          IMatrix cNL2 = new IMatrix(2, 2);
          cNL2.setElement(0, 0, this.element.getIncidence().get(0).getX());
          cNL2.setElement(0, 1, this.element.getIncidence().get(0).getY());
          cNL2.setElement(1, 0, this.element.getIncidence().get(1).getX());
          cNL2.setElement(1, 1, this.element.getIncidence().get(1).getY());
          IVector pointL2 = new IVector(2);
          IVector nL2 = l2.getShapeFunction(naturalCoords, null);
          pointL2.mult(nL2, cNL2);

          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
          // 1-pega o shape original(vai ser util para o calculo da
          // transferencia de informacoes
          // entre
          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais
          // do elemento global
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
          displacementOnPoint.scale((Double) this.element.getElementValues(GFemElement.KAPPA_PARAMETER));

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p0.getX() - p3.getX());
          // directionVector.setElement(1, p0.getY() - p3.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, -1);
          directionVector.setElement(1, 0);
          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

          IPoint3d p0T = this.element.getIncidence().get(0).getPoint();
          IPoint3d p1T = this.element.getIncidence().get(1).getPoint();
          double j = p0T.distance(p1T) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this
                         // edge
        }
      }

      if (boundaryInfo.get(1) == 5) {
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
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();

          // coordenadas globais e locais)
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais
          // do elemento global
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
          displacementOnPoint.scale((Double) this.element.getElementValues(GFemElement.KAPPA_PARAMETER));

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p0.getX() - p3.getX());
          // directionVector.setElement(1, p0.getY() - p3.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, -1);
          directionVector.setElement(1, 0);
          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

          IPoint3d p1T = this.element.getIncidence().get(1).getPoint();
          IPoint3d p2T = this.element.getIncidence().get(2).getPoint();
          double j = p1T.distance(p2T) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this
                         // edge
        }
      }

      if (boundaryInfo.get(2) == 5) {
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
          double[] rst = this.element.getNaturalCoords(new IPoint3d(pointL2.getElement(0), pointL2.getElement(1), 0.0)).getCoords();
          // finish point
          Shape localShape = this.element.getShape().getOriginalShape();

          // 2-paga coordenadas nodais
          IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

          // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
          // gauss
          IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
          IVector femShapeFunction = localShape.getShapeFunction(rst, cN);
          glCoordFromLocalElemOld.mult(femShapeFunction, cN);

          IVector glCoordFromLocalElem = new IVector(3);
          for (int a = 0; a < 2; a++) {
            glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
          }
          glCoordFromLocalElem.setElement(2, 0);

          // B-pega essas coordenadas globais e transforma em coordenadas locais
          // do elemento global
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

          // multiplica o N do elemento pelo deslocamento nodal, utilizando
          // variável no N o ponto
          // encontrado acima
          Shape masterShape = masterElement.getShape();
          // IMatrix cartesianNodalCoordsMatrix =
          // masterElement.getLocalCartesianNodalCoordsMatrix();
          IMatrix shapeFunction = ((EnrichedShape) masterShape).getShapeFunction(natCoordFromMasterElem, masterElement);
          IVector displacementOnPoint = shapeFunction.mulDiagonal(nodalDisplacement);
          displacementOnPoint.scale((Double) this.element.getElementValues(GFemElement.KAPPA_PARAMETER));

          // C-calculing traction
          // IVector directionVector = new IVector(2);
          // directionVector.setElement(0, p0.getX() - p3.getX());
          // directionVector.setElement(1, p0.getY() - p3.getY());
          IVector directionVector = new IVector(2);
          directionVector.setElement(0, -1);
          directionVector.setElement(1, 0);
          IVector traction = masterElement.getPointTraction(natCoordFromMasterElem, directionVector);

          IPoint3d p0T = this.element.getIncidence().get(0).getPoint();
          IPoint3d p2T = this.element.getIncidence().get(2).getPoint();
          double j = p2T.distance(p0T) / 2;

          IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

          n.transpose();
          IVector feqi = n.mul(traction.add2(displacementOnPoint));
          feqi.scale(integrationPointsWeights.getElement(i) * (j));
          feq.add(feqi); // adds the contribution of each Gauss point for this
                         // edge
        }
      }

    }

    return feq;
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

  /**
   * Returns the value of the outward normal of the element in the desired
   * point. NOTE: Works only for regular meshes.
   * 
   * @author Gabriela Fonseca
   * @param point the desired point.
   * @param element the desired element
   * @return A IVector containing the values of the outward normal.
   */
  public IVector getNormal(IPoint3d currentPoint, Element globalElement) {

    IVector vNormal = new IVector(2);

    HalfEdgeDataStructure globalElementHeds = this.getElementHalfEdgeDataStructure(globalElement);

    LinkedList<Edge> edgesList = globalElementHeds.getEdgesList();

    for (Edge edge : edgesList) {
      Vertex v1 = edge.getVStart();
      Vertex v2 = edge.getVEnd();

      IPoint3d p1 = v1.getCoords();
      IPoint3d p2 = v2.getCoords();

      if (ComputationalGeometry.isPointOnStraightLine(currentPoint, p1, p2)) {

        // Check if the edge is horizontal:

        if (Math.abs(p1.getY() - p2.getY()) < 1e-6) {

          // Check if it is the bottom edge:

          HalfEdge leftHalfEdge = edge.getLeftHalfEdge();

          Vertex aux = leftHalfEdge.getVertex();

          if (aux.getCoords().getX() >= p1.getX() && aux.getCoords().getX() >= p2.getX()) {
            // Bottom edge
            vNormal.setElement(0, 0.0);
            vNormal.setElement(1, -1.0);
            break;
          } else {
            // Top edge
            vNormal.setElement(0, 0.0);
            vNormal.setElement(1, 1.0);
            break;

          }

        } else {
          // Vertical edge

          // Check if it is the left edge:

          HalfEdge leftHalfEdge = edge.getLeftHalfEdge();

          Vertex aux = leftHalfEdge.getVertex();

          if (aux.getCoords().getY() <= p1.getY() && aux.getCoords().getY() <= p2.getY()) {
            // Left edge
            vNormal.setElement(0, -1.0);
            vNormal.setElement(1, 0.0);
            break;
          } else {
            // Right edge
            vNormal.setElement(0, 1.0);
            vNormal.setElement(1, 0.0);
            break;

          }

        }
      }

    }

    vNormal.scale(1 / vNormal.norm());
    return vNormal;

  }

  /**
   * Returns a Half Edge Data Structure (HEDS) of an Elment. This HEDS can be
   * used to perform geometric operations more easily. For example: get the
   * boundary of the domain.
   * <p>
   * *NOTE*: Works for FEM based Insane models. The filling of the HEDS here
   * might fail for other models (not sure).
   * 
   * @author Humberto Monteiro and Gabriela Fonseca
   * @return A Half Edge Data Structure of the inputed Element.
   */
  public HalfEdgeDataStructure getElementHalfEdgeDataStructure(Element element) {
    HalfEdgeDataStructure heds = new HalfEdgeDataStructure();

    // Fill vertices list

    int numNodes = element.getIncidence().size();
    for (int i = 0; i < numNodes; i++) {
      String id = element.getIncidence().get(i).getLabel();
      double[] coordsVector = element.getIncidence().get(i).getCoords();
      IPoint3d coordsIpoint = new IPoint3d(coordsVector);
      Vertex vertex = new Vertex(id, coordsIpoint);
      heds.getVerticesList().add(i, vertex);
    }

    // Fill edge, loop and face lists

    LinkedList<Vertex> vertices = new LinkedList<Vertex>();
    ArrayList<ElementNode> incidence = element.getIncidence();
    for (int j = 0; j < incidence.size(); j++) {

      Vertex vertex = heds.getVerticesList().get(j);
      vertices.add(vertex);
    }
    heds.fillHalfEdgeDataStructureFromFace(vertices, element.getLabel());

    return heds;
  }

  /**
   * Returns the Asymptotic Solution for mode I in the gauss point. See Section
   * 6.2 of "Efficient and Accurate Stress Recovery Procedure and A-Posteriori
   * Error Estimator for the Stable Generalized/Extended Finite Element Method"
   * by Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMode1(double[] naturalCoords, GFemElement element) {

    // Cartesian coordinates:
    IVector cartesianCoordinates = element.getCartesianPointCoords(naturalCoords);

    // Polar coordinates:
    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoordinates);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    // Stress components for mode I:

    double sigma_xx_1 = (1.0 / (4.0 * Math.sqrt(r))) * (3.0 * Math.cos(0.5 * theta) + Math.cos(2.5 * theta));
    double sigma_yy_1 = (1.0 / (4.0 * Math.sqrt(r))) * (5.0 * Math.cos(0.5 * theta) - Math.cos(2.5 * theta));
    double sigma_xy_1 = (1.0 / (4.0 * Math.sqrt(r))) * (Math.sin(2.5 * theta) - Math.sin(0.5 * theta));

    IVector exactStresses = new IVector(3);

    exactStresses.setElement(0, sigma_xx_1);
    exactStresses.setElement(1, sigma_yy_1);
    exactStresses.setElement(2, sigma_xy_1);

    return exactStresses;
  }

  /**
   * Returns the Asymptotic Solution for mode II in the gauss point. See Section
   * 6.2 of "Efficient and Accurate Stress Recovery Procedure and A-Posteriori
   * Error Estimator for the Stable Generalized/Extended Finite Element Method"
   * by Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMode2(double[] naturalCoords, GFemElement element) {

    // Cartesian coordinates:
    IVector cartesianCoordinates = element.getCartesianPointCoords(naturalCoords);

    // Polar coordinates:
    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoordinates);

    double r = polarCoordinates.get(0);

    double theta = polarCoordinates.get(1);

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    // Stress components for mode II:

    double sigma_xx_2 = (-1.0 / (4.0 * Math.sqrt(r))) * (7.0 * Math.sin(0.5 * theta) + Math.sin(2.5 * theta));
    double sigma_yy_2 = (1.0 / (4.0 * Math.sqrt(r))) * (-1.0 * Math.sin(0.5 * theta) + Math.sin(2.5 * theta));
    double sigma_xy_2 = (1.0 / (4.0 * Math.sqrt(r))) * (Math.cos(2.5 * theta) + 3.0 * Math.cos(0.5 * theta));

    IVector exactStresses = new IVector(3);

    exactStresses.setElement(0, sigma_xx_2);
    exactStresses.setElement(1, sigma_yy_2);
    exactStresses.setElement(2, sigma_xy_2);

    return exactStresses;
  }

  /**
   * Returns the polar coordinates of the point. See Appendix A of the phd
   * thesis of Rafael Marques Lins.
   * 
   * @author Gabriela Fonseca
   * @param cartesianCoordinates vector in global cartesian coordinates
   */
  public ArrayList<Double> getPolarCoordinates(IVector cartesianCoordinates) {

    double theta0 = 0.0;
    double XcrackTip = 0.5;
    double YcrackTip = 0.5;

    double Xp = cartesianCoordinates.getElement(0);
    double Yp = cartesianCoordinates.getElement(1);

    double cosTheta0 = Math.cos(theta0);
    double sinTheta0 = Math.sin(theta0);

    // 1) Local coordinates x and y from global coordinates X and Y:

    double xp = (Xp - XcrackTip) * cosTheta0 + (Yp - YcrackTip) * sinTheta0;
    double yp = -(Xp - XcrackTip) * sinTheta0 + (Yp - YcrackTip) * cosTheta0;

    // 2) Polar coordinates r and theta from local coordinates x and y:

    double r = Math.sqrt(Math.pow(xp, 2) + Math.pow(yp, 2));

    double theta;

    if (Math.abs(xp) < 1E-6) {
      theta = 0.0;
    } else {

      theta = Math.acos(xp / r);

    }

    // Correcting theta in the 3rd and 4th quadrants:

    if (xp < 0 & yp < 0) { // 3rd quadrant

      theta = 2.0 * Math.PI - theta;

    } else if (xp > 0 & yp < 0) { // 4th quadrant

      theta = 2.0 * Math.PI - theta;

    } else if (Math.abs(xp) < 1E-9 & yp < 0) {

      theta = 3.0 * Math.PI / 2.0;
    }

    // Storing r and theta
    ArrayList<Double> polarCoords = new ArrayList<Double>();
    polarCoords.add(r);
    polarCoords.add(theta);

    return polarCoords;
  }

  /**
   * Returns the Asymptotic Solution in the gauss point. See Section 6.2 of
   * "Efficient and Accurate Stress Recovery Procedure and A-Posteriori Error
   * Estimator for the Stable Generalized/Extended Finite Element Method" by
   * Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMixedMode(double[] naturalCoords, GFemElement element) {

    IVector modeI = this.getAsymptoticSolutionMode1(naturalCoords, element);
    IVector modeII = this.getAsymptoticSolutionMode2(naturalCoords, element);

    IVector mixedMode = new IVector(3);
    mixedMode.add(modeI, modeII);

    return mixedMode;
  }

}