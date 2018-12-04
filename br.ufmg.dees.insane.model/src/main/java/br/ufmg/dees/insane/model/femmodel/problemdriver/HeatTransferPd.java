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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.HeatTransfer;
import br.ufmg.dees.insane.analysismodel.HeatTransferAxisymmetric;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.AreaEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.EquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.PointConvectiveEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.PointEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.VolumeEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

/**
 * A class representing a Heat Transfer ProblemDriver.
 * @author Guilherme Botelho, Roque Pitangueira
 * @since December 2010, last modified August 2017
 */
public class HeatTransferPd extends Parametric {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "HeatTransferPd";
  }
  
  public IMatrix getB(Element e) {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalCapacitanceMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    NaturalCoordsShape shape = (NaturalCoordsShape) e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();  
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);      
      IMatrix matrixN = analysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      // calculating the {N.transpose() * N} product
      IMatrix capacitanceMatrix = new IMatrix(matrixN.getNumCol(), matrixN.getNumCol());
      capacitanceMatrix.mulTransposeLeft(matrixN, matrixN);
      // rotating from local axis to global axis
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      capacitanceMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(capacitanceMatrix);
      // scaling by integration factor, jacobian, rho and weight
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, e.getDegenerations().get(0).getGeometricProperties());
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double rho = degeneration.getMaterial().getMaterialValues(Material.DENSITY);
      double cp = degeneration.getMaterial().getMaterialValues(Material.SPECIFIC_HEAT);
      double weight = degeneration.getRepresentation().getWeight();
      matrixT.scale(intFactor * jac * rho * cp * weight);
      // adding to element's matrix
      finalCapacitanceMatrix.add(matrixT);
    }
    return (finalCapacitanceMatrix);
  }  

  @Override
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
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, null, null, cartesianNodalCoordsMatrix);
      IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
      IMatrix matrixC = degeneration.mountC();
      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff); 
      finalStiffnessMatrix.add(stiffnessMatrix);
    }
    
    EquivalentNodalValue equivalenteNodalValues = null;

    if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
      
      ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE);
      Iterator<PointLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        PointLoad pl = it.next();
        if (pl.getLoads().getSize() > 1) {
          IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
          // point load natural coordinates in the parent element system
          double[] rst = e.getNaturalCoords(pl.getCoord()).getCoords();    
          IMatrix loadDerivedShapeFunc = shape.getDerivedShapeFunction(rst, cartesianNodalCoordsMatrix);
          IVector loadShapeFunction = shape.getShapeFunction(rst, cartesianNodalCoordsMatrix);
          IMatrix matrixN = analysisModel.getStateVariablesOperator(loadDerivedShapeFunc, loadShapeFunction, cartesianNodalCoordsMatrix);
          IMatrix Ntransp = new IMatrix (matrixN);
          Ntransp.transpose(matrixN);
          convStiff.mul(Ntransp, matrixN);
          convStiff.scale(pl.getLoad(1));
          finalStiffnessMatrix.add(convStiff);
        }
      }
    }
    
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        equivalenteNodalValues = new LineEquivalentNodalValue(e, el);

        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords();
        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights();

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural coordinates in the parent element system
          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
          IVector shapeFunctionAxisymmetric = shape.getShapeFunction(rst, cartesianNodalCoordsMatrix);
          double h = this.getConvectionCoef(naturalCoords, el); // Load vector as an interpolation of the load function

          IMatrix convStiffI = new IMatrix(n);
          convStiffI.transpose();
          convStiffI.mul(n);
          convStiffI.scale(h);
          double axisymmetricIntegrationFactor;
          if (analysisModel instanceof HeatTransferAxisymmetric) {
            axisymmetricIntegrationFactor = analysisModel.getIntegrationFactor(shapeFunctionAxisymmetric, cartesianNodalCoordsMatrix, null);
          } else {
            axisymmetricIntegrationFactor = 1.0;
          }
          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The transformation factor between global and load naturalsystem
          convStiffI.scale(integrationPointsWeights.getElement(i) * (j) * axisymmetricIntegrationFactor);

          convStiff.add(convStiffI); // adds the contribution of each Gauss point
        }
      }
      finalStiffnessMatrix.add(convStiff);
    }

    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();

        equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);

        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords();
        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights();

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural coordinates in the parent element system
          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
          double h = this.getConvectionCoef(naturalCoords, el); // Load vector as an interpolation of the load function
          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The transformation factor between global and load natural system

          IMatrix convStiffI = new IMatrix(n);
          convStiffI.transpose();
          convStiffI.mul(n);
          convStiffI.scale(h);
          convStiffI.scale(integrationPointsWeights.getElement(i) * (j));
          convStiff.add(convStiffI); // adds the contribution of each Gauss point
        }
      }
      finalStiffnessMatrix.add(convStiff);
    }

    return (finalStiffnessMatrix);
  }
  
  @SuppressWarnings("unchecked")
  @Override
  public IVector getE(Element e) {
    IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
    // add Point Equivalent Node Values
    if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
      ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE);
      Iterator<PointLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        PointLoad el = it.next();
        if (el.getLoads().getSize() > 1) {
          EquivalentNodalValue equivalenteNodalValues = new PointConvectiveEquivalentNodalValue(e, el);
          e1.add(equivalenteNodalValues.getEquivalentNodalValues());
        } else {        
          EquivalentNodalValue equivalenteNodalValues = new PointEquivalentNodalValue(e, el);
          e1.add(equivalenteNodalValues.getEquivalentNodalValues());          
        }

      }
    }
    // add Line Equivalent Node Values
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        EquivalentNodalValue equivalenteNodalValues = new LineEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Area Equivalent Node Values
    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        EquivalentNodalValue equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }


    // add Volume Equivalent Node Values
    if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)) {
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        EquivalentNodalValue equivalenteNodalValues = new VolumeEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }



    return e1;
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
  public String getMpInternalDualVariableLabel() {
    return "ThermalFluxPerUnitArea";
  }

  @Override
  public String getMpInternalVariableLabel() {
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

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof HeatTransfer) {
      return true;
    }
    return false;
  }

  /**
   * Mounts the dual variable vector using an interpolation function.
   * @param el element node.
   * @param naturalCoords The natural coordinates of the a point
   * @return the dual variable vector using an interpolation function
   */
  protected double getConvectionCoef(double[] naturalCoords, ElementLoad el) {
    IVector loadFunction = (el.getShape()).getShapeFunction(naturalCoords, null);
    int nloads = loadFunction.getSize();
    IVector tnodal = new IVector(nloads); // for each DOF, stores the values of all point loads
    ListIterator<PointLoad> pfs = el.getPointLoadsList().listIterator();
    int k = 0;
    while (pfs.hasNext()) {
      PointLoad pf;
      pf = pfs.next();
      tnodal.setElement(k, ((pf.getLoads()).getDoublePointValue(1))); // for all point loads, puts in k position of tNi the values associated with DOF i
      k++;
    }
    double ti = loadFunction.dot(tnodal);
    return ti;
  }

}