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
import br.ufmg.dees.insane.analysismodel.ContactPointPlane;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.KirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Line;
import br.ufmg.dees.insane.analysismodel.MicromorphicMedia;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.PolarPlane;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.load.AreaEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.AreaInitialStrainEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.AreaTemperatureVariationEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.EquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineInitialStrainEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineTemperatureVariationEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.PointEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.VolumeEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.VolumeInitialStrainEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.VolumeTemperatureVariationEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * A class defining a parametric solid mech problem driver.
 * @author Flavio Fonseca, Roque Pitangueira, Marcos Fonseca
 * @since September 2007
 */
public class Parametric extends SolidMech {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "Parametric";
  }

  @Override
  public IMatrix getC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    if (!(analysisModel instanceof MicromorphicMedia)) {
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix matrixT;
        if (analysisModel instanceof ContactPointPlane) {
          double angle = ((Bar) e).getOrientation();
          matrixT = ((ContactPointPlane) analysisModel).getTransformationMatrix(angle, cartesianNodalCoordsMatrix);
        } else {
          matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
        }
        IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
        matrixB = degeneration.internalVariableOperatorModifier(matrixB);
        matrixB.mul(matrixT);
        IMatrix matrixC = degeneration.mountC();
        IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
        k1.mulTransposeLeft(matrixB, matrixC);
        stiffnessMatrix.mul(k1, matrixB);
        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        stiffnessMatrix.setScale(weight * jac * intFactor * coeff);
        finalStiffnessMatrix.add(stiffnessMatrix);
      }      
    } else { // Considering the same discretization for macro and micromotion
      Degeneration degeneration;
      double[] naturalCoords;
      IVector shapeFunction;
      IMatrix derivedShapeFunction;
      
      IMatrix matrixNtbar;
      IMatrix matrixNsbar;
      IMatrix matrixBu;
      IMatrix matrixBphi;
      
      IMatrix matrixNtbarT;
      IMatrix matrixNsbarT;
      IMatrix matrixBuT;
      IMatrix matrixBphiT;
      
      IMatrix constitutiveModule;
      
      int nMacroDof = ((MicromorphicMedia) analysisModel).getNumberOfMacroDof(e.getIncidence().size());
      int nMicroDof = ((MicromorphicMedia) analysisModel).getNumberOfMicroDof(e.getIncidence().size());
      IMatrix kuu = new IMatrix(nMacroDof, nMacroDof);
      IMatrix kuphi = new IMatrix(nMacroDof, nMicroDof);
      IMatrix kphiu = new IMatrix(nMicroDof, nMacroDof);
      IMatrix kphiphi = new IMatrix(nMicroDof, nMicroDof);
    
      int nt = ((MicromorphicMedia) analysisModel).getNumberOfStressComponents();
      int ns = ((MicromorphicMedia) analysisModel).getNumberOfMicrostressAverageComponents();
      int nm = ((MicromorphicMedia) analysisModel).getNumberOfStressMomentComponents(); 
      int nEpsilon = ((MicromorphicMedia) analysisModel).getNumberOfRelativeDeformationComponents();
      int ne = ((MicromorphicMedia) analysisModel).getNumberOfMicrodeformationComponents();
      int nGamma = ((MicromorphicMedia) analysisModel).getNumberOfMicrodeformationGradientComponents();
      IMatrix matrixA = new IMatrix(nt, nEpsilon);
      IMatrix matrixE = new IMatrix(nt, ne);
      IMatrix matrixEt = new IMatrix(ns, nEpsilon);
      IMatrix matrixB = new IMatrix(ns, ne);
      IMatrix matrixC = new IMatrix(nm, nGamma);
      
      double intFactor;      
      double weight;
      double jac;
      double coeff;      

      while (gns.hasNext()) {
        degeneration = gns.next();
        naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        
        matrixNtbar = ((MicromorphicMedia) analysisModel).getTransposedMicromotionStateVariablesOperator(shapeFunction);
        matrixNsbar = ((MicromorphicMedia) analysisModel).getSymmetricMicromotionStateVariablesOperator(shapeFunction);
        matrixBu = ((MicromorphicMedia) analysisModel).getMacromotionInternalVariablesOperator(derivedShapeFunction, cartesianNodalCoordsMatrix);
        matrixBphi = ((MicromorphicMedia) analysisModel).getMicromotionInternalVariablesOperator(derivedShapeFunction, cartesianNodalCoordsMatrix);
        
        matrixNtbarT = matrixNtbar.transpose3();
        matrixNsbarT = matrixNsbar.transpose3();
        matrixBuT = matrixBu.transpose3();
        matrixBphiT = matrixBphi.transpose3();
        
        constitutiveModule = degeneration.mountC();
        
        constitutiveModule.copySubMatrix(0, 0, nt, nEpsilon, 0, 0, matrixA);
        constitutiveModule.copySubMatrix(0, nEpsilon, nt, ne, 0, 0, matrixE);
        constitutiveModule.copySubMatrix(nt, 0, ns, nEpsilon, 0, 0, matrixEt);
        constitutiveModule.copySubMatrix(nt, nEpsilon, ns, ne, 0, 0, matrixB);
        constitutiveModule.copySubMatrix((nt + ns), (nEpsilon + ne), nm, nGamma, 0, 0, matrixC);
        
        kuu.mul(matrixBuT.mul2(matrixA), matrixBu);
        
        kuphi.mul(matrixBuT.mul2(matrixE), matrixNsbar);
        kuphi.sub(matrixBuT.mul2(matrixA).mul2(matrixNtbar));
        
        kphiu.mul(matrixNsbarT.mul2(matrixEt), matrixBu);
        kphiu.sub(matrixNtbarT.mul2(matrixA).mul2(matrixBu));
        
        kphiphi.mul(matrixNtbarT.mul2(matrixA), matrixNtbar);
        kphiphi.sub(matrixNtbarT.mul2(matrixE).mul2(matrixNsbar));
        kphiphi.sub(matrixNsbarT.mul2(matrixEt).mul2(matrixNtbar));
        kphiphi.add(matrixNsbarT.mul2(matrixB).mul2(matrixNsbar));
        kphiphi.add(matrixBphiT.mul2(matrixC).mul2(matrixBphi));
                
        intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        weight = degeneration.getRepresentation().getWeight();
        jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        coeff = e.getElmCoefficient();
                
        kuu.setScale(weight * jac * intFactor * coeff);
        kuphi.setScale(weight * jac * intFactor * coeff);
        kphiu.setScale(weight * jac * intFactor * coeff);
        kphiphi.setScale(weight * jac * intFactor * coeff);
        
        stiffnessMatrix.add(kuu, 0, 0);
        stiffnessMatrix.add(kuphi, 0, nMacroDof);
        stiffnessMatrix.add(kphiu, nMacroDof, 0);
        stiffnessMatrix.add(kphiphi, nMacroDof, nMacroDof);               
      }
      
      int[] reorganizer = new int[numberOfDegreesOfFreedom];
      
      int nDofByNode = analysisModel.getNumberOfDof(1);
      int nMacroDofByNode = ((MicromorphicMedia) analysisModel).getNumberOfMacroDof(1);
      int nMicroDofByNode = ((MicromorphicMedia) analysisModel).getNumberOfMicroDof(1);
      
      int k = 0;
      for (int i = 0; i < e.getIncidence().size(); i++) {
        for (int j = 0; j < nMacroDofByNode; j++) {
          reorganizer[k] = i * nDofByNode + j;
          k++;
        }
      }
      for (int i = 0; i < e.getIncidence().size(); i++) {
        for (int j = 0; j < nMicroDofByNode; j++) {
          reorganizer[k] = nMacroDofByNode + i * nDofByNode + j;
          k++;
        }
      }
      
      for (int i = 0; i < numberOfDegreesOfFreedom; i++) {
        for (int j = 0; j < numberOfDegreesOfFreedom; j++) {
          finalStiffnessMatrix.setElement(reorganizer[i], reorganizer[j], stiffnessMatrix.getElement(i, j));          
        }
      }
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
        EquivalentNodalValue equivalenteNodalValues = new PointEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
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

    // add Line Initial Strain Equivalent Node Values
    if (e.elementValuesContainsKey(Element.LINE_INITIAL_INTERNAL_VARIABLE)) {
      ArrayList<ElementLineInitialStrainLoad> initialVariables = (ArrayList<ElementLineInitialStrainLoad>) e.getElementValues().get(Element.LINE_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementLineInitialStrainLoad> it = initialVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        LineInitialStrainEquivalentNodalValue equivalenteNodalValues = new LineInitialStrainEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Temperature Variation Equivalent Node Values
    if (e.elementValuesContainsKey(Element.LINE_TEMPERATURE_VARIATION)) {
      ArrayList<ElementLineTemperatureVariationLoad> dualVariables = (ArrayList<ElementLineTemperatureVariationLoad>) e.getElementValues().get(Element.LINE_TEMPERATURE_VARIATION);
      Iterator<ElementLineTemperatureVariationLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        LineTemperatureVariationEquivalentNodalValue equivalenteNodalValues = new LineTemperatureVariationEquivalentNodalValue(e, el);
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

    // add Area Initial Strain Equivalent Node Values
    if (e.elementValuesContainsKey(Element.AREA_INITIAL_INTERNAL_VARIABLE)) {
      ArrayList<ElementAreaInitialStrainLoad> initialVariables = (ArrayList<ElementAreaInitialStrainLoad>) e.getElementValues().get(Element.AREA_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementAreaInitialStrainLoad> it = initialVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        AreaInitialStrainEquivalentNodalValue equivalenteNodalValues = new AreaInitialStrainEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Area Temperature Variation Equivalent Node Values
    if (e.elementValuesContainsKey(Element.AREA_TEMPERATURE_VARIATION)) {
      ArrayList<ElementAreaTemperatureVariationLoad> dualVariables = (ArrayList<ElementAreaTemperatureVariationLoad>) e.getElementValues().get(Element.AREA_TEMPERATURE_VARIATION);
      Iterator<ElementAreaTemperatureVariationLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        AreaTemperatureVariationEquivalentNodalValue equivalenteNodalValues = new AreaTemperatureVariationEquivalentNodalValue(e, el);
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

    // add Volume Initial Strain Equivalent Node Values
    if (e.elementValuesContainsKey(Element.VOLUME_INITIAL_INTERNAL_VARIABLE)) {
      ArrayList<ElementVolumeInitialStrainLoad> initialVariables = (ArrayList<ElementVolumeInitialStrainLoad>) e.getElementValues().get(Element.VOLUME_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementVolumeInitialStrainLoad> it = initialVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        VolumeInitialStrainEquivalentNodalValue equivalenteNodalValues = new VolumeInitialStrainEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Volume Temperature Variation Equivalent Node Values
    if (e.elementValuesContainsKey(Element.VOLUME_TEMPERATURE_VARIATION)) {
      ArrayList<ElementVolumeTemperatureVariationLoad> dualVariables = (ArrayList<ElementVolumeTemperatureVariationLoad>) e.getElementValues().get(Element.VOLUME_TEMPERATURE_VARIATION);
      Iterator<ElementVolumeTemperatureVariationLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        VolumeTemperatureVariationEquivalentNodalValue equivalenteNodalValues = new VolumeTemperatureVariationEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    return e1;
  }

  @Override
  public IVector getF(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
    internalForce.zero();
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      IMatrix matrixT;
      if (analysisModel instanceof ContactPointPlane) {
        double angle = ((Bar) e).getOrientation();
        matrixT = ((ContactPointPlane) analysisModel).getTransformationMatrix(angle, cartesianNodalCoordsMatrix);
      } else {
        matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      }

      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.mul(matrixT);
      matrixB.transpose();
      IVector f = new IVector(numberOfDegreesOfFreedom);
      f.mul(matrixB, ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration));
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double weight = degeneration.getRepresentation().getWeight();
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
      f.scale(integrationCoef);
      internalForce.add(f);
    }
    return internalForce;
  }

  @Override
  public IMatrix getA(Element e) {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalMassMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    AnalysisModel analysisModel = e.getAnalysisModel();
    NaturalCoordsShape shape = (NaturalCoordsShape) e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    IMatrix points = shape.getIntegrationPointsNaturalCoords();
    IVector weights = shape.getIntegrationPointsWeights();

    for (int i = 0; i < weights.getSize(); i++) {
      double[] naturalCoords = new double[points.getNumRow()];
      points.getColumn(i, naturalCoords);
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixN = analysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      // calculating the {N.transpose() * N} product
      IMatrix massMatrix = new IMatrix(matrixN.getNumCol(), matrixN.getNumCol());
      massMatrix.mulTransposeLeft(matrixN, matrixN);
      // rotating from local axis to global axis
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      massMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(massMatrix);
      // scaling by integration factor, jacobian, rho and weight
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, e.getDegenerations().get(0).getGeometricProperties());
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double rho = e.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DENSITY);
      double weight = weights.getElement(i);
      matrixT.scale(intFactor * jac * rho * weight);
      // adding to element's matrix
      finalMassMatrix.add(matrixT);
    }
    return (finalMassMatrix);
  }

  @Override
  public IMatrix getB(Element e) {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalDampMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    AnalysisModel analysisModel = e.getAnalysisModel();
    NaturalCoordsShape shape = (NaturalCoordsShape) e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    IMatrix points = shape.getIntegrationPointsNaturalCoords();
    IVector weights = shape.getIntegrationPointsWeights();

    for (int i = 0; i < weights.getSize(); i++) {
      double[] naturalCoords = new double[points.getNumRow()];
      points.getColumn(i, naturalCoords);
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixN = analysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      // calculating the {N.transpose() * N} product
      IMatrix dampMatrix = new IMatrix(matrixN.getNumCol(), matrixN.getNumCol());
      dampMatrix.mulTransposeLeft(matrixN, matrixN);
      // rotating from local axis to global axis
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      dampMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(dampMatrix);
      // scaling by integration factor, jacobian, damping factor and weight
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, e.getDegenerations().get(0).getGeometricProperties());
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double dampFactor = e.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DAMPING_FACTOR);
      double weight = weights.getElement(i);
      matrixT.scale(intFactor * jac * dampFactor * weight);
      // adding to element's matrix
      finalDampMatrix.add(matrixT);
    }
    return finalDampMatrix;
  }

  @Override
  public IMatrix getIncrementalA(Element e) {
    return null;
  }

  @Override
  public IMatrix getIncrementalB(Element e) {
    return null;
  }

  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    return null;
  }

  @Override
  public IMatrix getTotalA(Element e) {
    return null;
  }

  @Override
  public IMatrix getTotalB(Element e) {
    return null;
  }

  @Override
  public IMatrix getTotalC(Element e) throws Exception {
    return null;
  }

  @Override
  public IVector getRpm(Element e) {
    return null;
  }

  @Override
  public IVector getRpmCauchy(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpm(Element e) throws Exception {
    return null;
  }

  @Override
  public IMatrix getCpmCauchy(Element e) throws Exception {
    return null;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Line || am instanceof Plane || am instanceof PolarPlane || am instanceof KirchhoffPlate || am instanceof ReissnerMindlinPlate || am instanceof TimoshenkoSpaceFrame
        || am instanceof EulerSpaceFrame || am instanceof Solid) {
      return true;
    }
    return false;
  }

  @Override
  public IMatrix getGlm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getQlm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpn(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRNm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRNmComplementary(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getIncrementalRNmComplementary(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getTotalRNmComplementary(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

}