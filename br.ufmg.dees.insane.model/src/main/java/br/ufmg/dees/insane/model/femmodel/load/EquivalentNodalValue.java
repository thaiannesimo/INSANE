/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.model.femmodel.load;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.ContactPointPlane;
import br.ufmg.dees.insane.analysismodel.HeatTransferAxisymmetric;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Hexahedral;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.VolumeGaussPoint;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Locale;

/**
 * A class to obtain the equivalent nodal values associated with a dual value
 * prescribed in an element.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since October 2007, last modified October 2007
 * @see Element
 * @see ElementLoad
 */
public abstract class EquivalentNodalValue {

  private Element element;
  private ElementLoad elmLoad;

  /**
   * The Constructor.
   * 
   * @param element The element that contains the prescribed dual value
   * @param load The dual value prescribed in the element
   */
  public EquivalentNodalValue(Element element, ElementLoad load) {
    this.element = element;
    this.elmLoad = load;
  }

  /**
   * Obtains the equivalente nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalente Nodal value
   */
  public IVector getEquivalentNodalValues() {

    IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    feq.zero();

    IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) this.elmLoad.getShape()).getIntegrationPointsNaturalCoords();
    IVector integrationPointsWeights = ((NaturalCoordsShape) this.elmLoad.getShape()).getIntegrationPointsWeights();

    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = getParentElementNaturalCoords(naturalCoords); // natural
                                                                   // coordinates
                                                                   // in the
                                                                   // parent
                                                                   // element
                                                                   // system

      IMatrix n = this.getStateVariableFunctionMatrix(rst);

      double j = this.getTransformationFactor(naturalCoords); // The
                                                              // transformation
                                                              // factor between
                                                              // global and load
                                                              // natural system

      if (element.getAnalysisModel() instanceof Axisymmetric || element.getAnalysisModel() instanceof HeatTransferAxisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }

      if (this.element instanceof Tetrahedral) {
        j = j / 6.0;
      }

      n.transpose();

      IVector load = this.getLoadVector(naturalCoords); // Load vector as an
                                                        // interpolation of the
                                                        // load function

      IVector feqi = n.mul(load);
      feqi.scale(integrationPointsWeights.getElement(i) * (j));

      if (this.element instanceof XfemElement && feq.getSize() > feqi.getSize()) {
        IVector v = new IVector(feq.getSize() - feqi.getSize());
        v.zero();
        feqi.expands(v);
      }

      feq.add(feqi); // adds the contribution of each Gauss point
    }
    return feq;
  }

  /**
   * Obtains the equivalente nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalente Nodal value
   */
  public IVector getGFemEquivalentNodalValuesOld() {

    IVector feq;
    if (((GFemElement) this.element).isStep3()) {
      feq = new IVector(((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT")).getNumberOfDegreesOfFreedom());
    } else {
      feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    }

    feq.zero();
    // int problemDimension = element.getNode(0).getDofLables().getSize();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
      nrowns = 1;
      ncol = iO;
    }

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && ((((GFemElement) this.element).getElm()) instanceof Quadrilateral))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Hexahedral)))) {
      nrowns = 2;
      ncol = iO * iO;
    }
    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && ((((GFemElement) this.element).getElm()) instanceof Triangular))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)))) {
      if ((iO == 45) || (iO == 17) || (iO == 15) || (iO == 5) || (iO == 29) || (iO == 11)) {
        // if ((iO==11)) {
        iO = 13;
      }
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

    if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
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

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && ((((GFemElement) this.element).getElm()) instanceof Triangular))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)))) {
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

    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = getParentElementNaturalCoords(naturalCoords); // natural
                                                                   // coordinates
                                                                   // in the
                                                                   // parent
                                                                   // element
                                                                   // system

      IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

      IVector load = this.getLoadVector(naturalCoords); // Load vector as an
                                                        // interpolation of the
                                                        // load function

      double j = this.getTransformationFactor(naturalCoords); // The
                                                              // transformation
                                                              // factor between
                                                              // global and load
                                                              // natural system

      if (element.getAnalysisModel() instanceof Axisymmetric || element.getAnalysisModel() instanceof HeatTransferAxisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }

      n.transpose();
      IVector feqi = n.mul(load);
      feqi.scale(integrationPointsWeights.getElement(i) * (j));
      feq.add(feqi); // adds the contribution of each Gauss point
    }
    return feq;
  }

  /**
   * Obtains the equivalente nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalente Nodal value
   */
  public IVector getGFemEquivalentNodalValues() {

    IVector feq;
    if (((GFemElement) this.element).isStep3()) {
      feq = new IVector(((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT")).getNumberOfDegreesOfFreedom());
    } else {
      feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    }

    feq.zero();

    // using same integration order from element to integrate elementLoad
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && ((((GFemElement) this.element).getElm()) instanceof Triangular))
        || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElm() instanceof Tetrahedral)))) {
      if ((iO == 45) || (iO == 17) || (iO == 15) || (iO == 5) || (iO == 29) || (iO == 11)) {
        // if ((iO==11)) {
        iO = 13;
      }
    }

    IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) this.elmLoad.getShape()).getIntegrationPointsNaturalCoords(iO);
    IVector integrationPointsWeights = ((NaturalCoordsShape) this.elmLoad.getShape()).getIntegrationPointsWeights(iO);

    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = getParentElementNaturalCoords(naturalCoords);
      // natural
      // coordinates
      // in the
      // parent
      // element
      // system
      IVector cartesianCoords = element.getCartesianPointCoords(rst);

      IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

      // GMF BEGIN

      IVector load = new IVector(n.getNumRow());

      if (((GFemElement) element).isAsymptoticProblemBoundaryConditions()) {

        int mode = ((GFemElement) element).getMode();

        if (mode == 1) {
          load = this.getAsymptoticSolutionMode1(cartesianCoords);
        }

        else if (mode == 2) {
          load = this.getAsymptoticSolutionMode2(cartesianCoords);
        }

        else if (mode == 3) {
          load = this.getAsymptoticSolutionMixedMode(cartesianCoords);
        }

      }

      else {

        // GMF END

        load = this.getLoadVector(naturalCoords); // Load vector as an
                                                  // interpolation of the load
                                                  // function
      }
      // cHECAR! GMF
      double j = this.getTransformationFactor(naturalCoords); // The
                                                              // transformation
                                                              // factor between
                                                              // global and load
                                                              // natural system

      if (element.getAnalysisModel() instanceof Axisymmetric || element.getAnalysisModel() instanceof HeatTransferAxisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }

      n.transpose();
      IVector feqi = n.mul(load);
      feqi.scale(integrationPointsWeights.getElement(i) * (j));
      feq.add(feqi); // adds the contribution of each Gauss point
    }
    return feq;
  }

  public IVector getGFemEquivalentNodalValues2() {

    IVector feqV = new IVector(1);
    double feq = 0.0;

    // using same integration order from element to integrate elementLoad
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) this.elmLoad.getShape()).getIntegrationPointsNaturalCoords(iO);
    IVector integrationPointsWeights = ((NaturalCoordsShape) this.elmLoad.getShape()).getIntegrationPointsWeights(iO);

    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = getParentElementNaturalCoords(naturalCoords);

      IVector cartesianCoords = element.getCartesianPointCoords(rst);
      // 8x2:
      IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

      // 8x1
      IVector nodalDisplacementsGlobalElm = new IVector(((GFemElement) element).getDualElementStateVariables());

      // The global displacements in the integration point: [u,v]: 2x1
      IVector dualU = n.mul(nodalDisplacementsGlobalElm);

      // 2x1:

      IVector load = new IVector(n.getNumRow());

      if (((GFemElement) element).isAsymptoticProblemBoundaryConditions()) {

        int mode = ((GFemElement) element).getMode();

        if (mode == 1) {
          load = this.getAsymptoticSolutionMode1(cartesianCoords);
        }

        else if (mode == 2) {
          load = this.getAsymptoticSolutionMode2(cartesianCoords);
        }

        else if (mode == 3) {
          load = this.getAsymptoticSolutionMixedMode(cartesianCoords);
        }

      }

      else {

        // GMF END

        load = this.getLoadVector(naturalCoords); // Load vector as an
                                                  // interpolation of the load
                                                  // function
      }

      // cHECAR! GMF
      double j = this.getTransformationFactor(naturalCoords);

      double feqi = dualU.dot(load);
      // IVector feqi = n.mul(load);
      feqi = feqi * integrationPointsWeights.getElement(i) * (j);
      feq += feqi; // adds the contribution of each Gauss point
    }

    feqV.addElement(0, feq);
    return feqV;
  }

  public IVector getGFemEquivalentNodalValues2DualEnriched() {

    IVector feqV = new IVector(1);
    double feq = 0.0;

    // using same integration order from element to integrate elementLoad
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) this.elmLoad.getShape()).getIntegrationPointsNaturalCoords(iO);
    IVector integrationPointsWeights = ((NaturalCoordsShape) this.elmLoad.getShape()).getIntegrationPointsWeights(iO);

    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = getParentElementNaturalCoords(naturalCoords);

      IVector cartesianCoords = element.getCartesianPointCoords(rst);
      // 8x2:
      IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());
      
      Element dualGlobalElement = this.element;
      if(((GFemElement)this.element).isStep3()) {
        dualGlobalElement = (Element) ((GFemElement)this.element).getElementValues("GLOBAL_ELEMENT");

      }
      // 8x1
      IVector nodalDisplacementsGlobalElm = new IVector(((GFemElement) dualGlobalElement).getDualElementStateVariables());

      // The global displacements in the integration point: [u,v]: 2x1
      IVector dualU = n.mul(nodalDisplacementsGlobalElm);

      // 2x1:

      IVector load = new IVector(n.getNumRow());

      if (((GFemElement) element).isAsymptoticProblemBoundaryConditions()) {

        int mode = ((GFemElement) element).getMode();

        if (mode == 1) {
          load = this.getAsymptoticSolutionMode1(cartesianCoords);
        }

        else if (mode == 2) {
          load = this.getAsymptoticSolutionMode2(cartesianCoords);
        }

        else if (mode == 3) {
          load = this.getAsymptoticSolutionMixedMode(cartesianCoords);
        }

      }

      else {

        // GMF END

        load = this.getLoadVector(naturalCoords); // Load vector as an
                                                  // interpolation of the load
                                                  // function
      }

      // cHECAR! GMF
      double j = this.getTransformationFactor(naturalCoords);

      double feqi = dualU.dot(load);
      // IVector feqi = n.mul(load);
      feqi = feqi * integrationPointsWeights.getElement(i) * (j);
      feq += feqi; // adds the contribution of each Gauss point
    }

    feqV.addElement(0, feq);
    return feqV;
  }

  /**
   * Obtains the equivalente nodal values based on the integration of the state
   * variable shape function matrix times the prescribed dual value vector.
   * 
   * @return A vector with the Equivalente Nodal value
   */
  public IVector getGFemEquivalentNodalValuesFromElement() {

    IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
    feq.zero();
    // int problemDimension = element.getNode(0).getDofLables().getSize();
    int nrowns = 0;
    int ncol = 0;
    int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
    int iO = integrationOrder[0];

    if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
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

    if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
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

    // first edge
    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = new double[2];
      rst[0] = naturalCoords[i];
      rst[1] = -1;

      // vai no elemento e pega o load no ponto de gauss

      // A-transforma coordenadas locais do elemento local em coordenadas
      // globais

      // 1-pega o shape original
      Shape localShape = this.element.getShape().getOriginalShape();

      // 2-paga coordenadas nodais
      IMatrix cN = this.element.getCartesianNodalCoordsMatrix();

      // 3-calcula o valor em coordenadas globais as coordenadas do ponto de
      // gauss
      IVector glCoordFromLocalElem = new IVector(cN.getNumCol());
      glCoordFromLocalElem.mult(localShape.getShapeFunction(rst, cN), cN);

      // B-pega essas coordenadas globais e transforma em coordenadas locais do
      // elemento global
      // IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0),
      // glCoordFromLocalElem.getElement(1));
      GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
      // double[] glCoordFromGlobalElem =
      // masterElement.getNaturalCoords(point).getCoords();

      // pega deslocamentos nodais do elemento mestre
      double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
      IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
      for (int b = 0; b < nodalDisplacement.getNumRow(); b++) {
        nodalDisplacement.setElement(b, 0, nodalDisplacementOnDouble[2 * b]);
        nodalDisplacement.setElement(b, 1, nodalDisplacementOnDouble[2 * b + 1]);
      }

      // multiplica o N do elemento pelo deslocamento nodal, utilizando
      // variável
      // no N o ponto encontrado acima
      Shape masterShape = masterElement.getShape();
      IVector natCoordsInGlobCoords = masterElement.getCartesianPointCoords(naturalCoords);
      ArrayList<ElementNode> incidence = masterElement.getIncidence();
      IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
      IVector shapeFunction = masterShape.getShapeFunction(naturalCoords, natCoordsInGlobCoords, cartesianNodalCoordsMatrix, incidence);
      IVector displacementOnPoint = new IVector(shapeFunction.getSize());
      displacementOnPoint.mult(shapeFunction, nodalDisplacement);

      // this.element.getNaturalCoords(new IPoint3d(x, y, z)).getCoords();

      IVector load = this.getLoadVector(naturalCoords);

      // pegando o valor da carga no ponto de gauss

      double j = this.getTransformationFactor(naturalCoords); // The
                                                              // transformation
                                                              // factor between
                                                              // global and load
                                                              // natural system

      if (element.getAnalysisModel() instanceof Axisymmetric || element.getAnalysisModel() instanceof HeatTransferAxisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }

      // if (((GFemElement) this.element).getElm() instanceof Tetrahedral)
      // {
      // j = j / 6;
      // }

      IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

      n.transpose();
      IVector feqi = n.mul(load);
      feqi.scale(integrationPointsWeights.getElement(i) * (j));
      feq.add(feqi); // adds the contribution of each Gauss point
    }
    // second edge
    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = new double[2];
      rst[0] = 1;
      rst[1] = naturalCoords[i];

      IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());
      double j = this.getTransformationFactor(naturalCoords); // The
                                                              // transformation
                                                              // factor between
                                                              // global and load
                                                              // natural system

      if (element.getAnalysisModel() instanceof Axisymmetric || element.getAnalysisModel() instanceof HeatTransferAxisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }

      if (((GFemElement) this.element).getElm() instanceof Tetrahedral) {
        j = j / 6;
      }

      IVector load = this.getLoadVector(naturalCoords); // Load vector as an
                                                        // interpolation of the
                                                        // load function

      n.transpose();
      IVector feqi = n.mul(load);
      feqi.scale(integrationPointsWeights.getElement(i) * (j));
      feq.add(feqi); // adds the contribution of each Gauss point
    }
    // third edge
    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = new double[2];
      rst[0] = naturalCoords[i];
      rst[1] = 1;

      IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());
      double j = this.getTransformationFactor(naturalCoords); // The
                                                              // transformation
                                                              // factor between
                                                              // global and load
                                                              // natural system

      if (element.getAnalysisModel() instanceof Axisymmetric || element.getAnalysisModel() instanceof HeatTransferAxisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }

      if (((GFemElement) this.element).getElm() instanceof Tetrahedral) {
        j = j / 6;
      }

      IVector load = this.getLoadVector(naturalCoords); // Load vector as an
                                                        // interpolation of the
                                                        // load function

      n.transpose();
      IVector feqi = n.mul(load);
      feqi.scale(integrationPointsWeights.getElement(i) * (j));
      feq.add(feqi); // adds the contribution of each Gauss point
    }
    // fourth edge
    for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
      double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

      double[] rst = new double[2];
      rst[0] = -1;
      rst[1] = naturalCoords[i];

      IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());

      double j = this.getTransformationFactor(naturalCoords); // The
                                                              // transformation
                                                              // factor between
                                                              // global and load
                                                              // natural system

      if (element.getAnalysisModel() instanceof Axisymmetric || element.getAnalysisModel() instanceof HeatTransferAxisymmetric) {
        j *= this.getAxisymmetricFactor(naturalCoords);
      }

      if (((GFemElement) this.element).getElm() instanceof Tetrahedral) {
        j = j / 6;
      }

      IVector load = this.getLoadVector(naturalCoords); // Load vector as an
                                                        // interpolation of the
                                                        // load function

      n.transpose();
      IVector feqi = n.mul(load);
      feqi.scale(integrationPointsWeights.getElement(i) * (j));
      feq.add(feqi); // adds the contribution of each Gauss point
    }
    return feq;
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
   * Mounts the state variable function matrix.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @param incidence The incidence
   * @return the state variable function matrix
   */
  public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords, ArrayList<ElementNode> incidence) {
    int numberOfNodes = incidence.size();
    int problemDimension = element.getNode(0).getDofLables().getSize(); // Attention!!
    // Taking problem dimension from
    // number of dof lables in the
    // first node from element!!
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

    IVector naturalCoordsInGlobalCoords = this.element.getCartesianPointCoords(naturalCoords);
    IMatrix localDerivates = this.element.getShape().getDerivedShapeFunction(naturalCoords, naturalCoordsInGlobalCoords, cN, incidence);
    // IVector shape = this.element.getShape().getShapeFunction(naturalCoords,
    // naturalCoordsInGlobalCoords, cN, incidence);
    IMatrix shape = ((EnrichedShape) this.element.getShape()).getShapeFunction(naturalCoords, this.element);
    // Aqui cN n�o � usada. Posso mandar qualquer uma:
    IMatrix n = this.element.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
    return n;
  }

  /**
   * Mounts the state variable function matrix.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @param incidence The incidence
   * @return the state variable function matrix
   */
  public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords, ArrayList<ElementNode> incidence, Element localElement) {
    int numberOfNodes = incidence.size();
    int problemDimension = element.getNode(0).getDofLables().getSize(); // Attention!!
    // Taking problem dimension from
    // number of dof lables in the
    // first node from element!!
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

    IVector naturalCoordsInGlobalCoords = localElement.getCartesianPointCoords(naturalCoords);
    IMatrix localDerivates = localElement.getShape().getDerivedShapeFunction(naturalCoords, naturalCoordsInGlobalCoords, cN, incidence);
    // IVector shape = this.element.getShape().getShapeFunction(naturalCoords,
    // naturalCoordsInGlobalCoords, cN, incidence);
    IMatrix shape = ((EnrichedShape) localElement.getShape()).getShapeFunction(naturalCoords, localElement);
    // Aqui cN n�o � usada. Posso mandar qualquer uma:
    IMatrix n = localElement.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
    return n;
  }

  /**
   * Mounts the internal varibles operator function matrix.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the state variable function matrix
   */
  public IMatrix getInternalVariableOperatorFunctionMatrix(double[] naturalCoords) {
    AnalysisModel analysisModel = this.element.getAnalysisModel();
    Shape shape = this.element.getShape();
    IMatrix cN = this.element.getLocalCartesianNodalCoordsMatrix();
    IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cN);
    IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cN);
    IVector shapeFunction = shape.getShapeFunction(naturalCoords, cN);
    IMatrix matrixT;
    if (analysisModel instanceof ContactPointPlane) {
      double angle = ((Bar) this.element).getOrientation();
      matrixT = ((ContactPointPlane) analysisModel).getTransformationMatrix(angle, cN);
    } else {
      matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cN);
    }
    IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cN);
    matrixB = this.element.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
    matrixB.mul(matrixT);
    return matrixB;
  }

  /**
   * Returns axisymetric factor.
   * 
   * @param naturalCoords natural coords
   * @return axisymetric factor
   */
  protected double getAxisymmetricFactor(double[] naturalCoords) {
    int nLoads = this.elmLoad.getPointLoadsList().size();
    IVector vectorX = new IVector(nLoads);
    PointLoad pf;
    ListIterator<PointLoad> pointforces = this.elmLoad.getPointLoadsList().listIterator();
    int a = 0;
    while (pointforces.hasNext()) {
      pf = pointforces.next();
      vectorX.setElement(a, pf.getCoord().getX());
      a++;
    }

    IVector n = this.elmLoad.getShape().getShapeFunction(naturalCoords, null);
    double x = n.dot(vectorX);
    return x;
  }

  /**
   * Mounts the dual variable vector using an interpolation function.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the dual variable vector using an interpolation function
   */
  public IVector getLoadVector(double[] naturalCoords) {
    IVector loadFunction = (this.elmLoad.getShape()).getShapeFunction(naturalCoords, null);
    int nloads = loadFunction.getSize();

    int ngdl = this.element.getIncidence().get(0).getDofLables().getSize();
    IVector t = new IVector(ngdl);
    for (int i = 0; i < ngdl; i++) { // for all degrees of freedom (DOF)
      IVector tnodal = new IVector(nloads); // for each DOF, stores the values
                                            // of all point loads
      ListIterator<PointLoad> pfs = this.elmLoad.getPointLoadsList().listIterator();
      int k = 0;
      while (pfs.hasNext()) {
        PointLoad pf;
        pf = pfs.next();
        tnodal.setElement(k, ((pf.getLoads()).getDoublePointValue(i)));
        // for all point loads, puts in k position of tNi the values associated
        // with DOF i
        k++;
      }
      double ti = loadFunction.dot(tnodal);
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
    PointLoad pf;
    IVector n = new IVector(this.elmLoad.getPointLoadsList().size());
    IVector xp = new IVector(this.elmLoad.getPointLoadsList().size());
    IVector yp = new IVector(this.elmLoad.getPointLoadsList().size());
    IVector zp = new IVector(this.elmLoad.getPointLoadsList().size());

    n.zero();
    n = (this.elmLoad.getShape()).getShapeFunction(naturalCoords, null);
    ListIterator<PointLoad> pfs = this.elmLoad.getPointLoadsList().listIterator();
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

  /**
   * Obtains the natural coordinates of a point in the parent element system.
   * 
   * @param naturalCoords The natural coordinates of the a point
   * @return the natural coordinates of a point in the parent element system
   */
  public double[] getParentElementNaturalCoords(double[] naturalCoords, Element localElement) {
    PointLoad pf;
    IVector n = new IVector(this.elmLoad.getPointLoadsList().size());
    IVector xp = new IVector(this.elmLoad.getPointLoadsList().size());
    IVector yp = new IVector(this.elmLoad.getPointLoadsList().size());
    IVector zp = new IVector(this.elmLoad.getPointLoadsList().size());

    n.zero();
    n = (this.elmLoad.getShape()).getShapeFunction(naturalCoords, null);
    ListIterator<PointLoad> pfs = this.elmLoad.getPointLoadsList().listIterator();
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

    return localElement.getNaturalCoords(new IPoint3d(x, y, z)).getCoords();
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
   * Returns the elmLoad.
   * 
   * @return the elmLoad
   */
  public ElementLoad getElmLoad() {
    return elmLoad;
  }

  /**
   * Sets the elmLoad.
   * 
   * @param elmLoad the elmLoad to set
   */
  public void setElmLoad(ElementLoad elmLoad) {
    this.elmLoad = elmLoad;
  }

  /**
   * Returns the given point in natural coordinates.
   * 
   * @param aPoint The XYZ coordinates of the point.
   * @return natCoord The natural coordinates of the point.
   */
  public double[] getNaturalCoords(double[] aPoint) {
    Shape shape = this.elmLoad.getShape();
    IMatrix cn = this.getCartesianPointLoadsCoordsMatrix(); // Point Load
                                                            // Coordinates
    IMatrix dl = shape.getDerivedShapeFunction(new double[3], cn); // Local
                                                                   // derivatives
    int numberOfComponents = dl.getNumRow();
    IVector stepXyz = new IVector(aPoint.length); // Cartesian coordinates
    for (int i = 0; i < aPoint.length; i++) {
      stepXyz.setElement(i, aPoint[i]);
    }
    stepXyz.setSize(numberOfComponents);
    IVector stepRst = new IVector(numberOfComponents); // Natural coordinates
    IVector rstInc = new IVector(numberOfComponents); // Natural coordinates
                                                      // increment

    double tol = 1.0e-8; // Tolerance for convergence
    int numberOfIterations = 100;
    for (int j = 0; j < numberOfIterations; j++) {
      IMatrix tangent = shape.getDerivedShapeFunction(stepRst.toDoubleArray(), cn);
      tangent.mul(cn);
      double detOfTangent = tangent.determinantLu();
      if (Math.abs(detOfTangent) < 1.0e-8) {
        System.out.println("*** Warning @ getNaturalCoords(@Element # " + this.getElement().getLabel() + "): determinant of this matrix (" + tangent.getNumRow() + "x" + tangent.getNumCol() + ") = "
            + detOfTangent + " < 10^-8 at (" + aPoint[0] + "," + aPoint[1] + ")");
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
    double[] naturalCoords = new double[] { stepRst.getElement(0), stepRst.getElement(1), stepRst.getElement(2) };
    return naturalCoords;
  }

  /**
   * Returns the cartesian point load coordinates matrix of this Element Load.
   * 
   * @return The cartesian point load coordinates matrix.
   */
  public IMatrix getCartesianPointLoadsCoordsMatrix() {
    IMatrix cN = new IMatrix(elmLoad.getPointLoadsList().size(), element.getAnalysisModel().getDominion());
    ListIterator<PointLoad> pls = elmLoad.getPointLoadsList().listIterator();
    int position = 0;
    while (pls.hasNext()) {
      PointLoad pointLoad = pls.next();
      for (int i = 0; i < element.getAnalysisModel().getDominion(); i++) {
        cN.setElement((position), i, pointLoad.getCoord().getCoords()[i]);
      }
      position++;
    }
    return (cN);
  }

  /**
   * convergence.
   * 
   * @param dV dv
   * @param v v
   * @param tol tol
   * @return convergence
   */
  private boolean convergence(IVector dV, IVector v, double tol) {
    return dV.norm() / v.norm() < tol;
  }

  /**
   * getCartesianPointCoords.
   * 
   * @param point point
   * @return IVector
   */
  public IVector getCartesianPointCoords(double[] point) {

    int pointLoadListSize = this.elmLoad.getPointLoadsList().size();

    PointLoad pf;
    IVector n = new IVector(pointLoadListSize);
    IVector xp = new IVector(pointLoadListSize);
    IVector yp = new IVector(pointLoadListSize);
    IVector zp = new IVector(pointLoadListSize);

    n.zero();
    n = (this.elmLoad.getShape()).getShapeFunction(point, null);
    ListIterator<PointLoad> pfs = this.elmLoad.getPointLoadsList().listIterator();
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

    return new IPoint3d(x, y, z).toVector();
  }

  /**
   * getElementCartesianPointCoords.
   * 
   * @param elementNaturalCoordinate elementNaturalCoordinate
   * @return double[]
   */
  public double[] getElementCartesianPointCoords(double[] elementNaturalCoordinate) {
    ArrayList<ElementNode> incidence = this.getElement().getIncidence();
    Shape shape = this.getElement().getShape();
    int incidenceSize = incidence.size();

    ElementNode en;
    IVector n = new IVector(incidenceSize);
    IVector xp = new IVector(incidenceSize);
    IVector yp = new IVector(incidenceSize);
    IVector zp = new IVector(incidenceSize);

    n.zero();
    n = (shape.getShapeFunction(elementNaturalCoordinate, null));
    ListIterator<ElementNode> elns = incidence.listIterator();
    int i = 0;
    while (elns.hasNext()) {
      en = elns.next();
      xp.setElement(i, (en.getX()));
      yp.setElement(i, (en.getY()));
      zp.setElement(i, (en.getZ()));
      i++;
    }
    double x = n.dot(xp);
    double y = n.dot(yp);
    double z = n.dot(zp);

    double[] result = new double[] { x, y, z };
    return result;
  }

  /**
   * Returns the Asymptotic Solution for mode I in the gauss point. See Section
   * 6.2 of "Efficient and Accurate Stress Recovery Procedure and A-Posteriori
   * Error Estimator for the Stable Generalized/Extended Finite Element Method"
   * by Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMode1(IVector cartesianCoordinates) {

    double theta0 = ((GFemElement) this.element).getCurrentModelCrackTheta();
    double XcrackTip = 0.5;
    double YcrackTip = 0.5;

    // Polar coordinates:
    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoordinates, theta0, XcrackTip, YcrackTip);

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

    // Assembling the Cauchy tensor
    IMatrix stressTensor = new IMatrix(2, 2);
    stressTensor.setElement(0, 0, sigma_xx_1);
    stressTensor.setElement(1, 1, sigma_yy_1);
    stressTensor.setElement(0, 1, sigma_xy_1);
    stressTensor.setElement(1, 0, sigma_xy_1);

    // Axes rotation: back to the global coordinate system: sig(global) =
    // R^T*sig(local)*R
    double c = Math.cos(theta0);
    double s = Math.sin(theta0);

    IMatrix rotationMatrix = new IMatrix(2, 2);
    rotationMatrix.setElement(0, 0, c);
    rotationMatrix.setElement(0, 1, s);
    rotationMatrix.setElement(1, 0, -s);
    rotationMatrix.setElement(1, 1, c);

    IMatrix rotationMatrixT = rotationMatrix.transpose3();

    IMatrix aux = new IMatrix(2, 2);
    aux.mul(rotationMatrixT, stressTensor);
    IMatrix stressTensorGlobal = new IMatrix(2, 2);
    stressTensorGlobal.mul(aux, rotationMatrix);

    // Calculating the traction vector:
    IVector normal = this.getNormal(new IPoint3d(cartesianCoordinates.getElement(0), cartesianCoordinates.getElement(1), cartesianCoordinates.getElement(2)), this.element);
    IVector t = stressTensorGlobal.mul(normal);

    return t;
  }

  /**
   * Returns the Asymptotic Solution for mode II in the gauss point. See Section
   * 6.2 of "Efficient and Accurate Stress Recovery Procedure and A-Posteriori
   * Error Estimator for the Stable Generalized/Extended Finite Element Method"
   * by Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMode2(IVector cartesianCoordinates) {

    double theta0 = ((GFemElement) this.element).getCurrentModelCrackTheta();
    double XcrackTip = 0.5;
    double YcrackTip = 0.5;

    // Polar coordinates:
    ArrayList<Double> polarCoordinates = this.getPolarCoordinates(cartesianCoordinates, theta0, XcrackTip, YcrackTip);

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

 // Assembling the Cauchy tensor
    IMatrix stressTensor = new IMatrix(2, 2);
    stressTensor.setElement(0, 0, sigma_xx_2);
    stressTensor.setElement(1, 1, sigma_yy_2);
    stressTensor.setElement(0, 1, sigma_xy_2);
    stressTensor.setElement(1, 0, sigma_xy_2);

    // Axes rotation: back to the global coordinate system: sig(global) =
    // R^T*sig(local)*R
    double c = Math.cos(theta0);
    double s = Math.sin(theta0);

    IMatrix rotationMatrix = new IMatrix(2, 2);
    rotationMatrix.setElement(0, 0, c);
    rotationMatrix.setElement(0, 1, s);
    rotationMatrix.setElement(1, 0, -s);
    rotationMatrix.setElement(1, 1, c);

    IMatrix rotationMatrixT = rotationMatrix.transpose3();

    IMatrix aux = new IMatrix(2, 2);
    aux.mul(rotationMatrixT, stressTensor);
    IMatrix stressTensorGlobal = new IMatrix(2, 2);
    stressTensorGlobal.mul(aux, rotationMatrix);

    // Calculating the traction vector:
    IVector normal = this.getNormal(new IPoint3d(cartesianCoordinates.getElement(0), cartesianCoordinates.getElement(1), cartesianCoordinates.getElement(2)), this.element);
    IVector t = stressTensorGlobal.mul(normal);

    return t;
  }

  /**
   * Returns the Asymptotic Solution for mixed mode in the gauss point. See
   * Section 6.2 of "Efficient and Accurate Stress Recovery Procedure and
   * A-Posteriori Error Estimator for the Stable Generalized/Extended Finite
   * Element Method" by Lins et al. (2019).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getAsymptoticSolutionMixedMode(IVector cartesianCoordinates) {

    IVector modeI = this.getAsymptoticSolutionMode1(cartesianCoordinates);
    IVector modeII = this.getAsymptoticSolutionMode2(cartesianCoordinates);

    IVector mixedMode = new IVector(2);
    mixedMode.add(modeI, modeII);

    return mixedMode;
  }

  /**
   * Returns the polar coordinates of the point. See Appendix A of the phd
   * thesis of Rafael Marques Lins.
   * 
   * @author Gabriela Fonseca
   * @param cartesianCoordinates vector in global cartesian coordinates
   */
  public ArrayList<Double> getPolarCoordinates(IVector cartesianCoordinates, double theta0, double XcrackTip, double YcrackTip) {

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
}