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

package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.HeatTransferAM;
import br.ufmg.dees.insane.analysismodel.HeatTransfer_Axisymmetric;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.AreaEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.EquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * A class representing a Heat Transfer ProblemDriver
 * 
 * @author Guilherme Botelho, Roque Pitangueira
 * @since December 2010, last modified October 2015
 */
public class HeatTransferPd extends Parametric {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "HeatTransferPD";
  }

  /** {@inheritDoc} */
  @SuppressWarnings("unchecked")
  public IMatrix getC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, null, null,
          cartesianNodalCoordsMatrix);
      IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
      IMatrix matrixC = degeneration.mountC();
      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,
          cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction,
          cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);

      finalStiffnessMatrix.add(stiffnessMatrix);
    }

    EquivalentNodalValue equivalenteNodalValues = null;
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues()
          .get(Element.LINE_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        equivalenteNodalValues = new LineEquivalentNodalValue(e, el);

        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape())
            .getIntegrationPointsNaturalCoords();
        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape())
            .getIntegrationPointsWeights();

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural
                                                                                              // coordinates
                                                                                              // in
                                                                                              // the
                                                                                              // parent
                                                                                              // element
                                                                                              // system
          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
          IVector shapeFunctionAxisymmetric = shape.getShapeFunction(rst,
              cartesianNodalCoordsMatrix);
          double h = this.getConvectionCoef(naturalCoords, el); // Load
                                                                // vector
                                                                // as
                                                                // an
                                                                // interpolation
                                                                // of
                                                                // the
                                                                // load
                                                                // function
          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The
                                                                                    // transformation
                                                                                    // factor
                                                                                    // between
                                                                                    // global
                                                                                    // and
                                                                                    // load
                                                                                    // natural
                                                                                    // system

          IMatrix convStiffI = new IMatrix(n);
          convStiffI.transpose();
          convStiffI.mul(n);
          convStiffI.scale(h);
          double axisymmetricIntegrationFactor;
          if (analysisModel instanceof HeatTransfer_Axisymmetric) {
            axisymmetricIntegrationFactor = analysisModel
                .getIntegrationFactor(shapeFunctionAxisymmetric, cartesianNodalCoordsMatrix, null);
          } else
            axisymmetricIntegrationFactor = 1.0;
          convStiffI
              .scale(integrationPointsWeights.getElement(i) * (j) * axisymmetricIntegrationFactor);

          convStiff.add(convStiffI); // adds the contribution of each
                                     // Gauss point
        }
      }
      finalStiffnessMatrix.add(convStiff);
    }

    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues()
          .get(Element.AREA_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();

        equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);

        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape())
            .getIntegrationPointsNaturalCoords();
        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape())
            .getIntegrationPointsWeights();

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural
                                                                                              // coordinates
                                                                                              // in
                                                                                              // the
                                                                                              // parent
                                                                                              // element
                                                                                              // system
          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
          double h = this.getConvectionCoef(naturalCoords, el); // Load
                                                                // vector
                                                                // as
                                                                // an
                                                                // interpolation
                                                                // of
                                                                // the
                                                                // load
                                                                // function
          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The
                                                                                    // transformation
                                                                                    // factor
                                                                                    // between
                                                                                    // global
                                                                                    // and
                                                                                    // load
                                                                                    // natural
                                                                                    // system

          IMatrix convStiffI = new IMatrix(n);
          convStiffI.transpose();
          convStiffI.mul(n);
          convStiffI.scale(h);
          convStiffI.scale(integrationPointsWeights.getElement(i) * (j));
          convStiff.add(convStiffI); // adds the contribution of each
                                     // Gauss point
        }
      }
      finalStiffnessMatrix.add(convStiff);
    }

    return (finalStiffnessMatrix);
  }

  @Override
  public String getCoefficientCLabel() {
    return "ThermalStiffness";
  }

  @Override
  public String getDerivedStateVariableLabel() {

    return "TemperatureFirstTimeDerivate";
  }

  @Override
  public String getDualVariableLabel() {
    return "ThermalPotential";
  }

  @Override
  public String getInternalDualVariableLabel() {
    return "ThermalFlux";
  }

  @Override
  public String getInternalVariableLabel() {
    return "TemperatureGradient";
  }

  @Override
  public String getMPInternalDualVariableLabel() {
    return "ThermalFluxPerUnitArea";
  }

  @Override
  public String getMPInternalVariableLabel() {
    return "TemperatureGradient";
  }

  @Override
  public String getSecondDerivedStateVariableLabel() {
    return "TemperatureSecondTimeDerivate";
  }

  @Override
  public String getStateVariableLabel() {
    return "Temperature";
  }

  @Override
  public String getUnknownDualVariableLabel() {
    return "ThermalFlux";
  }

  /** {@inheritDoc} */
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof HeatTransferAM) {
      return true;
    }
    return false;
  }

  /**
   * Mounts the dual variable vector using an interpolation function.
   * 
   * @param el element node.
   * @param naturalCoords The natural coordinates of the a point
   * @return the dual variable vector using an interpolation function
   */
  private double getConvectionCoef(double[] naturalCoords, ElementLoad el) {
    IVector loadFunction = (el.getShape()).getShapeFunction(naturalCoords, null);
    int nloads = loadFunction.getSize();
    IVector tnodal = new IVector(nloads); // for each DOF, stores the values
                                          // of all point loads
    ListIterator<PointLoad> pfs = el.getPointLoadsList().listIterator();
    int k = 0;
    while (pfs.hasNext()) {
      PointLoad pf;
      pf = pfs.next();
      tnodal.setElement(k, ((pf.getLoads()).getDoublePointValue(1))); // for
                                                                      // all
                                                                      // point
                                                                      // loads,
                                                                      // puts
                                                                      // in
                                                                      // k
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
    double ti = loadFunction.dot(tnodal);
    return ti;
  }
}
